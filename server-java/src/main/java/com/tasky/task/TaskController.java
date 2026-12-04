package com.tasky.task;

import com.tasky.task.TaskService;
import com.tasky.task.dto.CreateTaskRequest;
import com.tasky.task.dto.TaskResponse;
import com.tasky.task.dto.DetailedTaskResponse;
import com.tasky.task.dto.UpdateTaskRequest;
import com.tasky.task.dto.MoveTaskRequest;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/projects/{projectId}/tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
        @PathVariable("projectId") String projectId,
        @Valid @RequestBody CreateTaskRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(projectId, request));
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<DetailedTaskResponse> getTask(
        @PathVariable("projectId") String projectId,
        @PathVariable("taskId") String taskId
    ) {
        return ResponseEntity.ok(taskService.getTask(projectId, taskId));
    }

    @PatchMapping("/{taskId}")
    public ResponseEntity<TaskResponse> updateTask(
        @PathVariable("projectId") String projectId,
        @PathVariable("taskId") String taskId,
        @Valid @RequestBody UpdateTaskRequest request
    ) {
        return ResponseEntity.ok(taskService.updateTask(projectId, taskId, request));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(
        @PathVariable("projectId") String projectId,
        @PathVariable("taskId") String taskId
    ) {
        taskService.deleteTask(projectId, taskId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{taskId}/move")
    public ResponseEntity<TaskResponse> moveTask(
        @PathVariable("projectId") String projectId,
        @PathVariable("taskId") String taskId,
        @Valid @RequestBody MoveTaskRequest request
    ) {
        return ResponseEntity.ok(taskService.moveTask(projectId, taskId, request));
    }
}
