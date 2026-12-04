package com.tasky.task;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tasky.column.Column;
import com.tasky.column.ColumnRepository;

import com.tasky.member.ProjectMemberRepository;

import com.tasky.user.UserRepository;

import com.tasky.project.ProjectAccess;

import com.tasky.task.dto.CreateTaskRequest;
import com.tasky.task.dto.TaskResponse;
import com.tasky.task.dto.DetailedTaskResponse;
import com.tasky.task.dto.UpdateTaskRequest;
import com.tasky.task.dto.MoveTaskRequest;
import com.tasky.task.exception.AssigneeNotMemberException;
import com.tasky.task.exception.InvalidColumnIdException;
import com.tasky.task.exception.TaskNotFoundException;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final ColumnRepository columnRepository;
    private final ProjectMemberRepository members;
    private final UserRepository users;
    private final ProjectAccess projectAccess;

    public TaskService(
        TaskRepository taskRepository,
        ColumnRepository columnRepository,
        ProjectMemberRepository members,
        UserRepository users,
        ProjectAccess projectAccess
    ) {
        this.taskRepository = taskRepository;
        this.columnRepository = columnRepository;
        this.members = members;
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

    @Transactional
    public TaskResponse updateTask(String projectId, String taskId, UpdateTaskRequest request) {
        projectAccess.requireMember(projectId);

        Task task = taskRepository.findById(taskId)
            .filter(found -> found.getColumn() != null && found.getColumn().getProjectId().equals(projectId))
            .orElseThrow(TaskNotFoundException::new);

        if (request.columnIdPresent() && !request.columnId().equals(task.getColumnId())) {
            Column column = columnRepository.findById(request.columnId())
                .filter(found -> found.getProjectId().equals(projectId))
                .orElseThrow(InvalidColumnIdException::new);
            double position = taskRepository.findFirstByColumnIdOrderByPositionDesc(column.getId())
                .map(existing -> existing.getPosition() + 1)
                .orElse(1.0);
            task.setColumn(column);
            task.setPosition(position);
        }
        if (request.titlePresent()) {
            task.setTitle(request.title());
        }
        if (request.descriptionPresent()) {
            task.setDescription(request.description());
        }
        if (request.assigneeIdPresent()) {
            if (request.assigneeId() == null) {
                task.setAssignee(null);
            } else if (!members.existsByUserIdAndProjectId(request.assigneeId(), projectId)) {
                throw new AssigneeNotMemberException();
            } else {
                users.findById(request.assigneeId()).ifPresent(task::setAssignee);
            }
        }
        if (request.labelPresent()) {
            task.setLabel(request.label() == null ? null : TaskLabel.valueOf(request.label()));
        }
        if (request.priorityPresent()) {
            task.setPriority(TaskPriority.valueOf(request.priority()));
        }

        return TaskResponse.from(taskRepository.saveAndFlush(task));
    }

    @Transactional
    public void deleteTask(String projectId, String taskId) {
        projectAccess.requireMember(projectId);

        Task task = taskRepository.findById(taskId)
            .filter(found -> found.getColumn() != null && found.getColumn().getProjectId().equals(projectId))
            .orElseThrow(TaskNotFoundException::new);

        taskRepository.delete(task);
    }

    @Transactional
    public TaskResponse moveTask(String projectId, String taskId, MoveTaskRequest request) {
        projectAccess.requireMember(projectId);

        Task task = taskRepository.findById(taskId)
            .filter(found -> found.getColumn() != null && found.getColumn().getProjectId().equals(projectId))
            .orElseThrow(TaskNotFoundException::new);

        Column column = columnRepository.findById(request.columnId())
            .filter(found -> found.getProjectId().equals(projectId))
            .orElseThrow(InvalidColumnIdException::new);

        task.setColumn(column);
        task.setPosition(request.position());

        return TaskResponse.from(taskRepository.saveAndFlush(task));
    }
}
