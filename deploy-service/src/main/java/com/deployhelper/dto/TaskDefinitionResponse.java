package com.deployhelper.dto;

public class TaskDefinitionResponse {
    
    private Long id;
    private String taskName;
    private String description;
    private String commandTemplate;
    private Integer timeoutMinutes;
    private String failureStrategy;
    
    public TaskDefinitionResponse() {}
    
    public TaskDefinitionResponse(Long id, String taskName, String description, 
                                 String commandTemplate, Integer timeoutMinutes, String failureStrategy) {
        this.id = id;
        this.taskName = taskName;
        this.description = description;
        this.commandTemplate = commandTemplate;
        this.timeoutMinutes = timeoutMinutes;
        this.failureStrategy = failureStrategy;
    }
    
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
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCommandTemplate() {
        return commandTemplate;
    }
    
    public void setCommandTemplate(String commandTemplate) {
        this.commandTemplate = commandTemplate;
    }
    
    public Integer getTimeoutMinutes() {
        return timeoutMinutes;
    }
    
    public void setTimeoutMinutes(Integer timeoutMinutes) {
        this.timeoutMinutes = timeoutMinutes;
    }
    
    public String getFailureStrategy() {
        return failureStrategy;
    }
    
    public void setFailureStrategy(String failureStrategy) {
        this.failureStrategy = failureStrategy;
    }
}