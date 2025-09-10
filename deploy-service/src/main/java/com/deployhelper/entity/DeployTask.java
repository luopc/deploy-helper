package com.deployhelper.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "deploy_tasks")
public class DeployTask {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_definition_id", nullable = false)
    @NotNull
    private TaskDefinition taskDefinition;
    
    @NotBlank
    @Column(name = "version", nullable = false)
    private String version;
    
    @Column(name = "parameters", length = 2000)
    private String parameters;
    
    @Column(name = "timeout_minutes")
    private Integer timeoutMinutes;
    
    @Column(name = "custom_timeout_hours")
    private Integer customTimeoutHours;
    
    @Column(name = "retry_count")
    private Integer retryCount = 0;
    
    @Column(name = "max_retries")
    private Integer maxRetries;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "failure_strategy")
    private TaskDefinition.FailureStrategy failureStrategy;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TaskStatus status = TaskStatus.PENDING;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "execution_log", length = 10000)
    private String executionLog;
    
    @Column(name = "error_message", length = 2000)
    private String errorMessage;
    
    @Column(name = "command_executed", length = 2000)
    private String commandExecuted;
    
    public enum TaskStatus {
        PENDING, RUNNING, COMPLETED, FAILED, CANCELLED
    }
    
    // Constructors
    public DeployTask() {}
    
    public DeployTask(TaskDefinition taskDefinition, String version, String parameters, Integer customTimeoutHours) {
        this.taskDefinition = taskDefinition;
        this.version = version;
        this.parameters = parameters;
        this.timeoutMinutes = taskDefinition.getDefaultTimeoutMinutes();
        this.maxRetries = taskDefinition.getDefaultRetryCount();
        this.failureStrategy = taskDefinition.getFailureStrategy();
        this.customTimeoutHours = customTimeoutHours;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public TaskDefinition getTaskDefinition() { return taskDefinition; }
    public void setTaskDefinition(TaskDefinition taskDefinition) { this.taskDefinition = taskDefinition; }
    
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    
    public String getParameters() { return parameters; }
    public void setParameters(String parameters) { this.parameters = parameters; }
    
    public Integer getTimeoutMinutes() { return timeoutMinutes; }
    public void setTimeoutMinutes(Integer timeoutMinutes) { this.timeoutMinutes = timeoutMinutes; }
    
    public Integer getCustomTimeoutHours() { return customTimeoutHours; }
    public void setCustomTimeoutHours(Integer customTimeoutHours) { this.customTimeoutHours = customTimeoutHours; }
    
    public Integer getRetryCount() { return retryCount; }
    public void setRetryCount(Integer retryCount) { this.retryCount = retryCount; }
    
    public Integer getMaxRetries() { return maxRetries; }
    public void setMaxRetries(Integer maxRetries) { this.maxRetries = maxRetries; }
    
    public TaskDefinition.FailureStrategy getFailureStrategy() { return failureStrategy; }
    public void setFailureStrategy(TaskDefinition.FailureStrategy failureStrategy) { this.failureStrategy = failureStrategy; }
    
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    
    public String getExecutionLog() { return executionLog; }
    public void setExecutionLog(String executionLog) { this.executionLog = executionLog; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    
    public String getCommandExecuted() { return commandExecuted; }
    public void setCommandExecuted(String commandExecuted) { this.commandExecuted = commandExecuted; }
    
    // Helper methods
    public boolean isCompleted() {
        return status == TaskStatus.COMPLETED || status == TaskStatus.FAILED || status == TaskStatus.CANCELLED;
    }
    
    public boolean canRetry() {
        return status == TaskStatus.FAILED && 
               failureStrategy == TaskDefinition.FailureStrategy.RETRY && 
               retryCount < maxRetries;
    }
    
    public void incrementRetryCount() {
        this.retryCount++;
    }
    
    // Helper method to get effective timeout in minutes
    public Integer getEffectiveTimeoutMinutes() {
        if (customTimeoutHours != null && customTimeoutHours > 0) {
            return customTimeoutHours * 60; // Convert hours to minutes
        }
        return timeoutMinutes; // Use default timeout
    }
}