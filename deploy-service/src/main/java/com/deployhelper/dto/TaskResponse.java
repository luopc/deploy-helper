package com.deployhelper.dto;

import com.deployhelper.entity.DeployTask;

import java.time.LocalDateTime;

public class TaskResponse {
    
    private Long id;
    private String taskName;
    private String version;
    private String parameters;
    private DeployTask.TaskStatus status;
    private String timeoutStrategy;
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String executionLog;
    private String errorMessage;
    private Integer retryCount;
    private Integer timeoutHours;
    
    public TaskResponse() {}
    
    public TaskResponse(Long id, String taskName, String version, String parameters, 
                       DeployTask.TaskStatus status, String timeoutStrategy, LocalDateTime createdAt,
                       LocalDateTime startedAt, LocalDateTime completedAt, 
                       String executionLog, String errorMessage, Integer retryCount, Integer timeoutHours) {
        this.id = id;
        this.taskName = taskName;
        this.version = version;
        this.parameters = parameters;
        this.status = status;
        this.timeoutStrategy = timeoutStrategy;
        this.createdAt = createdAt;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.executionLog = executionLog;
        this.errorMessage = errorMessage;
        this.retryCount = retryCount;
        this.timeoutHours = timeoutHours;
    }
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTaskName() {
        return taskName;
    }
    
    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }
    
    public String getVersion() {
        return version;
    }
    
    public void setVersion(String version) {
        this.version = version;
    }
    
    public String getParameters() {
        return parameters;
    }
    
    public void setParameters(String parameters) {
        this.parameters = parameters;
    }
    
    public DeployTask.TaskStatus getStatus() {
        return status;
    }
    
    public void setStatus(DeployTask.TaskStatus status) {
        this.status = status;
    }
    
    public String getTimeoutStrategy() {
        return timeoutStrategy;
    }
    
    public void setTimeoutStrategy(String timeoutStrategy) {
        this.timeoutStrategy = timeoutStrategy;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getStartedAt() {
        return startedAt;
    }
    
    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }
    
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
    
    public String getExecutionLog() {
        return executionLog;
    }
    
    public void setExecutionLog(String executionLog) {
        this.executionLog = executionLog;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public Integer getRetryCount() {
        return retryCount;
    }
    
    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }
    
    public Integer getTimeoutHours() {
        return timeoutHours;
    }
    
    public void setTimeoutHours(Integer timeoutHours) {
        this.timeoutHours = timeoutHours;
    }
}