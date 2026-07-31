package com.sprintforge.backend.repository;

import com.sprintforge.backend.domain.entity.Task;
import com.sprintforge.backend.domain.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectId(Long projectId);

    List<Task> findByAssigneeUsername(String username);

    List<Task> findByProjectIdAndStatus(Long projectId, TaskStatus status);

    @Query("select t from Task t where t.project.id = :projectId and t.status not in ('DONE', 'CANCELLED')")
    List<Task> findActiveTasksByProject(@Param("projectId") Long projectId);
}
