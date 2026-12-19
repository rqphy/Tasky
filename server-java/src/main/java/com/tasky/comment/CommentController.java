package com.tasky.comment;

import com.tasky.comment.dto.CommentResponse;
import com.tasky.comment.dto.PostCommentRequest;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/projects/{projectId}/tasks/{taskId}")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/comments")
    public ResponseEntity<CommentResponse> createComment(
        @PathVariable("projectId") String projectId,
        @PathVariable("taskId") String taskId,
        @Valid @RequestBody PostCommentRequest commentRequest
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(commentService.createComment(projectId, taskId, commentRequest));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
        @PathVariable("projectId") String projectId,
        @PathVariable("taskId") String taskId,
        @PathVariable("commentId") String commentId
    ) {
        commentService.deleteComment(projectId, taskId, commentId);
        return ResponseEntity.noContent().build();
    }
}
