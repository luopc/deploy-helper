package com.deployhelper.service;

import com.deployhelper.dto.TaskDefinitionResponse;
import com.deployhelper.dto.TaskResponse;
import com.deployhelper.dto.TaskSubmissionRequest;
import com.deployhelper.entity.DeployTask;
import com.deployhelper.entity.TaskDefinition;
import com.deployhelper.entity.DeployTask;
import com.deployhelper.repository.DeployTaskRepository;
import com.deployhelper.repository.TaskDefinitionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class TaskService {
    
    @Autowired
    private TaskDefinitionRepository taskDefinitionRepository;
    
    @Autowired
    private DeployTaskRepository deployTaskRepository;
    
    @Autowired
    private TaskExecutionService taskExecutionService;
    
    public List<TaskDefinitionResponse> getAllTaskDefinitions() {
        return taskDefinitionRepository.findAllByOrderByTaskNameAsc()
            .stream()
            .map(this::convertToTaskDefinitionResponse)
            .collect(Collectors.toList());
    }
    
    public TaskResponse submitTask(TaskSubmissionRequest request) {
        // Find task definition
        TaskDefinition taskDefinition = taskDefinitionRepository.findByTaskName(request.getTaskName())
            .orElseThrow(() -> new RuntimeException("Task definition not found: " + request.getTaskName()));
        
        // Validate timeout strategy
        TaskDefinition.FailureStrategy strategy;
        try {
            strategy = TaskDefinition.FailureStrategy.valueOf(request.getTimeoutStrategy().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid timeout strategy: " + request.getTimeoutStrategy());
        }
        
        // Create deploy task
        DeployTask deployTask = new DeployTask();
        deployTask.setTaskDefinition(taskDefinition);
        deployTask.setVersion(request.getVersion());
        deployTask.setParameters(request.getParameters());
        deployTask.setStatus(DeployTask.TaskStatus.PENDING);
        deployTask.setFailureStrategy(strategy);
        deployTask.setCreatedAt(LocalDateTime.now());
        deployTask.setRetryCount(0);
        deployTask.setCustomTimeoutHours(request.getTimeoutHours());
        
        DeployTask savedTask = deployTaskRepository.save(deployTask);
        
        // Try to start execution if no task is currently running
        taskExecutionService.tryStartNextTask();
        
        return convertToTaskResponse(savedTask);
    }
    
    public List<TaskResponse> getActiveTasks() {
        List<DeployTask.TaskStatus> activeStatuses = List.of(DeployTask.TaskStatus.PENDING, DeployTask.TaskStatus.RUNNING);
        return deployTaskRepository.findByStatusInOrderByCreatedAtDesc(activeStatuses)
            .stream()
            .map(this::convertToTaskResponse)
            .collect(Collectors.toList());
    }
    
    public List<TaskResponse> getAllTasks() {
        return deployTaskRepository.findAll()
            .stream()
            .map(this::convertToTaskResponse)
            .collect(Collectors.toList());
    }
    
    public Optional<TaskResponse> getTaskById(Long id) {
        return deployTaskRepository.findById(id)
            .map(this::convertToTaskResponse);
    }
    
    public boolean cancelTask(Long taskId) {
        Optional<DeployTask> taskOpt = deployTaskRepository.findById(taskId);
        if (taskOpt.isPresent()) {
            DeployTask task = taskOpt.get();
            if (task.getStatus() == DeployTask.TaskStatus.PENDING) {
                task.setStatus(DeployTask.TaskStatus.CANCELLED);
                task.setCompletedAt(LocalDateTime.now());
                deployTaskRepository.save(task);
                return true;
            }
        }
        return false;
    }
    
    private TaskDefinitionResponse convertToTaskDefinitionResponse(TaskDefinition taskDefinition) {
        return new TaskDefinitionResponse(
            taskDefinition.getId(),
            taskDefinition.getTaskName(),
            taskDefinition.getDescription(),
            taskDefinition.getCommandTemplate(),
            taskDefinition.getDefaultTimeoutMinutes(),
            taskDefinition.getFailureStrategy().name()
        );
    }
    
    private TaskResponse convertToTaskResponse(DeployTask deployTask) {
        return new TaskResponse(
            deployTask.getId(),
            deployTask.getTaskDefinition().getTaskName(),
            deployTask.getVersion(),
            deployTask.getParameters(),
            deployTask.getStatus(),
            deployTask.getFailureStrategy().name(),
            deployTask.getCreatedAt(),
            deployTask.getStartedAt(),
            deployTask.getCompletedAt(),
            deployTask.getExecutionLog(),
            deployTask.getErrorMessage(),
            deployTask.getRetryCount(),
            deployTask.getCustomTimeoutHours()
        );
    }
}