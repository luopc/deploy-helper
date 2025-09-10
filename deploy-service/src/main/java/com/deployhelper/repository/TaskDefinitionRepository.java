package com.deployhelper.repository;

import com.deployhelper.entity.TaskDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskDefinitionRepository extends JpaRepository<TaskDefinition, Long> {
    
    Optional<TaskDefinition> findByTaskName(String taskName);
    
    List<TaskDefinition> findAllByOrderByTaskNameAsc();
    
    boolean existsByTaskName(String taskName);
}