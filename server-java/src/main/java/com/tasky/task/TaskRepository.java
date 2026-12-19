package com.tasky.task;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, String> {

    Optional<Task> findFirstByColumnIdOrderByPositionDesc(String columnId);

    List<Task> findByAssigneeIdAndColumnProjectId(String assigneeId, String projectId);

    List<Task> findByAssigneeId(String assigneeId);
}
