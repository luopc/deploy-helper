package com.deployhelper.service;

import com.deployhelper.entity.DeployTask;
import com.deployhelper.entity.TaskDefinition;
import com.deployhelper.repository.DeployTaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class TaskExecutionService {
    
    private static final Logger logger = LoggerFactory.getLogger(TaskExecutionService.class);
    
    @Autowired
    private DeployTaskRepository deployTaskRepository;
    
    private volatile boolean isExecuting = false;
    
    @Transactional
    public synchronized void tryStartNextTask() {
        if (isExecuting) {
            logger.info("Task execution already in progress, skipping");
            return;
        }
        
        // Check if there's already a running task
        Optional<DeployTask> runningTask = deployTaskRepository.findRunningTask();
        if (runningTask.isPresent()) {
            logger.info("Task {} is already running", runningTask.get().getId());
            return;
        }
        
        // Get next pending task
        List<DeployTask> pendingTasks = deployTaskRepository.findPendingTasksOrdered();
        if (pendingTasks.isEmpty()) {
            logger.info("No pending tasks to execute");
            return;
        }
        
        DeployTask nextTask = pendingTasks.get(0);
        executeTaskAsync(nextTask);
    }
    
    @Async
    public void executeTaskAsync(DeployTask task) {
        executeTask(task);
    }
    
    @Transactional
    public void executeTask(DeployTask task) {
        isExecuting = true;
        
        try {
            logger.info("Starting execution of task {}: {}", task.getId(), task.getTaskDefinition().getTaskName());
            
            // Update task status to running
            task.setStatus(DeployTask.TaskStatus.RUNNING);
            task.setStartedAt(LocalDateTime.now());
            deployTaskRepository.save(task);
            
            // Build command from template
            String command = buildCommand(task);
            logger.info("Executing command: {}", command);
            
            // Execute the command
            boolean success = executeCommand(task, command);
            
            // Update task status based on result
            if (success) {
                task.setStatus(DeployTask.TaskStatus.COMPLETED);
                task.setCompletedAt(LocalDateTime.now());
                logger.info("Task {} completed successfully", task.getId());
            } else {
                handleTaskFailure(task);
            }
            
            deployTaskRepository.save(task);
            
        } catch (Exception e) {
            logger.error("Error executing task {}: {}", task.getId(), e.getMessage(), e);
            task.setStatus(DeployTask.TaskStatus.FAILED);
            task.setCompletedAt(LocalDateTime.now());
            task.setErrorMessage(e.getMessage());
            deployTaskRepository.save(task);
        } finally {
            isExecuting = false;
            // Try to start next task
            tryStartNextTask();
        }
    }
    
    private String buildCommand(DeployTask task) {
        String template = task.getTaskDefinition().getCommandTemplate();
        String command = template;
        
        // Replace version placeholder
        command = command.replace("{version}", task.getVersion());
        
        // Replace parameters placeholder
        if (task.getParameters() != null && !task.getParameters().trim().isEmpty()) {
            command = command.replace("{parameters}", task.getParameters());
        } else {
            command = command.replace("{parameters}", "");
        }
        
        return command;
    }
    
    private boolean executeCommand(DeployTask task, String command) {
        StringBuilder output = new StringBuilder();
        StringBuilder errorOutput = new StringBuilder();
        
        try {
            ProcessBuilder processBuilder = new ProcessBuilder();
            
            // Set command based on OS
            if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                processBuilder.command("cmd", "/c", command);
            } else {
                processBuilder.command("bash", "-c", command);
            }
            
            Process process = processBuilder.start();
            
            // Read output
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                 BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                    logger.info("Task {} output: {}", task.getId(), line);
                }
                
                while ((line = errorReader.readLine()) != null) {
                    errorOutput.append(line).append("\n");
                    logger.error("Task {} error: {}", task.getId(), line);
                }
            }
            
            // Wait for process to complete with timeout
            Integer effectiveTimeoutMinutes = task.getEffectiveTimeoutMinutes();
            boolean finished = process.waitFor(effectiveTimeoutMinutes, TimeUnit.MINUTES);
            
            if (!finished) {
                process.destroyForcibly();
                String timeoutMessage = "Task timed out after " + effectiveTimeoutMinutes + " minutes";
                if (task.getCustomTimeoutHours() != null) {
                    timeoutMessage += " (custom timeout: " + task.getCustomTimeoutHours() + " hours)";
                } else {
                    timeoutMessage += " (default timeout)";
                }
                task.setErrorMessage(timeoutMessage);
                return false;
            }
            
            int exitCode = process.exitValue();
            task.setExecutionLog(output.toString());
            
            if (exitCode != 0) {
                task.setErrorMessage("Command failed with exit code " + exitCode + ": " + errorOutput.toString());
                return false;
            }
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error executing command for task {}: {}", task.getId(), e.getMessage(), e);
            task.setErrorMessage("Execution error: " + e.getMessage());
            return false;
        }
    }
    
    private void handleTaskFailure(DeployTask task) {
        if (task.getFailureStrategy() == TaskDefinition.FailureStrategy.RETRY && task.getRetryCount() < 3) {
            // Retry the task
            task.setRetryCount(task.getRetryCount() + 1);
            task.setStatus(DeployTask.TaskStatus.PENDING);
            task.setStartedAt(null);
            logger.info("Retrying task {} (attempt {})", task.getId(), task.getRetryCount() + 1);
        } else {
            // Mark as failed
            task.setStatus(DeployTask.TaskStatus.FAILED);
            task.setCompletedAt(LocalDateTime.now());
            logger.info("Task {} failed permanently", task.getId());
        }
    }
}