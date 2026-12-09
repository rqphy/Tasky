package com.tasky.comment;

import com.tasky.comment.dto.CommentResponse;
import com.tasky.comment.dto.PostCommentRequest;
import com.tasky.comment.exception.CommentDeleteForbiddenException;
import com.tasky.comment.exception.CommentNotFoundException;
import com.tasky.member.ProjectMemberRepository;
import com.tasky.member.ProjectRole;
import com.tasky.project.Project;
import com.tasky.project.ProjectAccess;
import com.tasky.project.exception.ProjectAccessDeniedException;
import com.tasky.task.TaskRepository;
import com.tasky.task.exception.TaskNotFoundException;
import com.tasky.user.User;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectAccess projectAccess;

    public CommentService(
        CommentRepository commentRepository,
        TaskRepository taskRepository,
        ProjectMemberRepository projectMemberRepository,
        ProjectAccess projectAccess
    ) {
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.projectAccess = projectAccess;
    }

    @Transactional
    public CommentResponse createComment(String projectId, String taskId, PostCommentRequest commentRequest) {
        User author = projectAccess.currentUser();
        Project project = projectAccess.requireMember(projectId);
        if (!project.getOwnerId().equals(author.getId())) {
            boolean canComment = projectMemberRepository.findByUserIdAndProjectId(author.getId(), projectId)
                .filter(member -> member.getRole() == ProjectRole.OWNER || member.getRole() == ProjectRole.MEMBER)
                .isPresent();
            if (!canComment) {
                throw new ProjectAccessDeniedException();
            }
        }

        taskRepository.findById(taskId)
            .filter(found -> found.getColumn() != null && found.getColumn().getProjectId().equals(projectId))
            .orElseThrow(TaskNotFoundException::new);

        Comment comment = commentRepository.save(
            new Comment(commentRequest.content(), taskId, author.getId())
        );
        return CommentResponse.from(comment, author);
    }

    @Transactional
    public void deleteComment(String projectId, String taskId, String commentId) {
        User author = projectAccess.currentUser();
        projectAccess.requireMember(projectId);
        taskRepository.findById(taskId)
            .filter(found -> found.getColumn() != null && found.getColumn().getProjectId().equals(projectId))
            .orElseThrow(TaskNotFoundException::new);
        Comment comment = commentRepository.findById(commentId)
            .filter(found -> found.getTaskId().equals(taskId))
            .orElseThrow(CommentNotFoundException::new);

        if (!comment.getAuthorId().equals(author.getId())) {
            throw new CommentDeleteForbiddenException();
        }

        commentRepository.delete(comment);
    }
}
