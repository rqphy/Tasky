package com.tasky.task;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tasky.column.Column;
import com.tasky.column.ColumnRepository;
import com.tasky.project.ProjectAccess;
import com.tasky.task.dto.CreateTaskRequest;
import com.tasky.task.dto.TaskResponse;
import com.tasky.task.dto.DetailedTaskResponse;
import com.tasky.task.exception.InvalidColumnIdException;
import com.tasky.task.exception.TaskNotFoundException;
import com.tasky.user.UserRepository;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final ColumnRepository columnRepository;
    private final UserRepository users;
    private final ProjectAccess projectAccess;

    public TaskService(
        TaskRepository taskRepository,
        ColumnRepository columnRepository,
        UserRepository users,
        ProjectAccess projectAccess
    ) {
        this.taskRepository = taskRepository;
        this.columnRepository = columnRepository;
        this.users = users;
        this.projectAccess = projectAccess;
    }

    @Transactional
    public TaskResponse createTask(String projectId, CreateTaskRequest request) {
        projectAccess.requireMember(projectId);

        Column column = columnRepository.findById(request.columnId())
            .filter(found -> found.getProjectId().equals(projectId))
            .orElseThrow(InvalidColumnIdException::new);

        double position = taskRepository.findFirstByColumnIdOrderByPositionDesc(column.getId())
            .map(task -> task.getPosition() + 1)
            .orElse(1.0);

        Task task = new Task(column.getId(), request.title(), position);
        task.setDescription(request.description());
        if (request.assigneeId() != null) {
            users.findById(request.assigneeId()).ifPresent(task::setAssignee);
            if (task.getAssignee() == null) {
                task.setAssigneeId(request.assigneeId());
            }
        }
        if (request.label() != null) {
            task.setLabel(TaskLabel.valueOf(request.label()));
        }
        task.setPriority(request.priority() == null
            ? TaskPriority.MEDIUM
            : TaskPriority.valueOf(request.priority()));

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public DetailedTaskResponse getTask(String projectId, String taskId) {
        projectAccess.requireMember(projectId);

        Task task = taskRepository.findById(taskId)
            .filter(found -> found.getColumn() != null && found.getColumn().getProjectId().equals(projectId))
            .orElseThrow(TaskNotFoundException::new);

        return DetailedTaskResponse.from(task);
    }
}
