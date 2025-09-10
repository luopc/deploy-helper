package com.deployhelper.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TaskSubmissionRequest {
    
    @NotBlank(message = "Task name is required")
    private String taskName;
    
    @NotBlank(message = "Version is required")
    private String version;
    
    private String parameters;
    
    @NotNull(message = "Timeout strategy is required")
    private String timeoutStrategy; // CANCEL or RETRY
    
    private Integer timeoutHours; // Custom timeout in hours
    
    public TaskSubmissionRequest() {}
    
    public TaskSubmissionRequest(String taskName, String version, String parameters, String timeoutStrategy, Integer timeoutHours) {
        this.taskName = taskName;
        this.version = version;
        this.parameters = parameters;
        this.timeoutStrategy = timeoutStrategy;
        this.timeoutHours = timeoutHours;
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
    
    public String getTimeoutStrategy() {
        return timeoutStrategy;
    }
    
    public void setTimeoutStrategy(String timeoutStrategy) {
        this.timeoutStrategy = timeoutStrategy;
    }
    
    public Integer getTimeoutHours() {
        return timeoutHours;
    }
    
    public void setTimeoutHours(Integer timeoutHours) {
        this.timeoutHours = timeoutHours;
    }
}