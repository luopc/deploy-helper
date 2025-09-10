package com.deployhelper.repository;

import com.deployhelper.entity.DeployTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeployTaskRepository extends JpaRepository<DeployTask, Long> {
    
    List<DeployTask> findByStatusInOrderByCreatedAtDesc(List<DeployTask.TaskStatus> statuses);
    
    List<DeployTask> findByStatusOrderByCreatedAtAsc(DeployTask.TaskStatus status);
    
    @Query("SELECT t FROM DeployTask t WHERE t.status IN ('PENDING', 'RUNNING') ORDER BY t.createdAt ASC")
    List<DeployTask> findActiveTasksOrdered();
    
    @Query("SELECT t FROM DeployTask t WHERE t.status = 'RUNNING'")
    Optional<DeployTask> findRunningTask();
    
    @Query("SELECT t FROM DeployTask t WHERE t.status = 'PENDING' ORDER BY t.createdAt ASC")
    List<DeployTask> findPendingTasksOrdered();
    
    List<DeployTask> findByTaskDefinition_TaskNameOrderByCreatedAtDesc(String taskName);
}