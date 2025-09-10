package com.deployhelper.controller;

import com.deployhelper.dto.TaskDefinitionResponse;
import com.deployhelper.dto.TaskResponse;
import com.deployhelper.dto.TaskSubmissionRequest;
import com.deployhelper.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {
    
    @Autowired
    private TaskService taskService;
    
    @GetMapping("/definitions")
    public ResponseEntity<List<TaskDefinitionResponse>> getTaskDefinitions() {
        List<TaskDefinitionResponse> definitions = taskService.getAllTaskDefinitions();
        return ResponseEntity.ok(definitions);
    }
    
    @PostMapping("/submit")
    public ResponseEntity<TaskResponse> submitTask(@Valid @RequestBody TaskSubmissionRequest request) {
        try {
            TaskResponse response = taskService.submitTask(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<TaskResponse>> getActiveTasks() {
        List<TaskResponse> tasks = taskService.getActiveTasks();
        return ResponseEntity.ok(tasks);
    }
    
    @GetMapping("/all")
    public ResponseEntity<List<TaskResponse>> getAllTasks() {
        List<TaskResponse> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(tasks);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        Optional<TaskResponse> task = taskService.getTaskById(id);
        return task.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelTask(@PathVariable Long id) {
        boolean cancelled = taskService.cancelTask(id);
        if (cancelled) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }
}