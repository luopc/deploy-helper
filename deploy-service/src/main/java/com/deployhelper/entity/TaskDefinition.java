package com.deployhelper.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "task_definitions")
public class TaskDefinition {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Column(name = "task_name", unique = true, nullable = false)
    private String taskName;
    
    @Column(name = "description")
    private String description;
    
    @NotBlank
    @Column(name = "command_template", nullable = false, length = 1000)
    private String commandTemplate;
    
    @Column(name = "default_timeout_minutes")
    private Integer defaultTimeoutMinutes = 30;
    
    @Column(name = "default_retry_count")
    private Integer defaultRetryCount = 3;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "failure_strategy")
    private FailureStrategy failureStrategy = FailureStrategy.CANCEL;
    
    @Column(name = "enabled")
    private Boolean enabled = true;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @OneToMany(mappedBy = "taskDefinition", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DeployTask> deployTasks = new ArrayList<>();
    
    public enum FailureStrategy {
        CANCEL, RETRY
    }
    
    // Constructors
    public TaskDefinition() {}
    
    public TaskDefinition(String taskName, String description, String commandTemplate) {
        this.taskName = taskName;
        this.description = description;
        this.commandTemplate = commandTemplate;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getCommandTemplate() { return commandTemplate; }
    public void setCommandTemplate(String commandTemplate) { this.commandTemplate = commandTemplate; }
    
    public Integer getDefaultTimeoutMinutes() { return defaultTimeoutMinutes; }
    public void setDefaultTimeoutMinutes(Integer defaultTimeoutMinutes) { this.defaultTimeoutMinutes = defaultTimeoutMinutes; }
    
    public Integer getDefaultRetryCount() { return defaultRetryCount; }
    public void setDefaultRetryCount(Integer defaultRetryCount) { this.defaultRetryCount = defaultRetryCount; }
    
    public FailureStrategy getFailureStrategy() { return failureStrategy; }
    public void setFailureStrategy(FailureStrategy failureStrategy) { this.failureStrategy = failureStrategy; }
    
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public List<DeployTask> getDeployTasks() { return deployTasks; }
    public void setDeployTasks(List<DeployTask> deployTasks) { this.deployTasks = deployTasks; }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}