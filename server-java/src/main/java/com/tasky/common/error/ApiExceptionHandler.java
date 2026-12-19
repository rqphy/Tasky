package com.tasky.common.error;

import java.util.LinkedHashMap;
import java.util.Map;

import com.tasky.auth.exception.EmailAlreadyRegisteredException;
import com.tasky.auth.exception.ExpiredRefreshTokenException;
import com.tasky.auth.exception.InvalidCredentialsException;
import com.tasky.auth.exception.InvalidRefreshTokenException;
import com.tasky.auth.exception.InvalidResetTokenException;
import com.tasky.auth.exception.RefreshTokenRequiredException;
import com.tasky.auth.exception.UnknownLogoutTokenException;
import com.tasky.auth.exception.UserNotFoundException;

import com.tasky.project.exception.OwnerActionForbiddenException;
import com.tasky.project.exception.ProjectAccessDeniedException;
import com.tasky.project.exception.ProjectNotFoundException;
import com.tasky.project.exception.ProjectUpdateForbiddenException;
import com.tasky.project.exception.ProjectDeleteForbiddenException;

import com.tasky.column.exception.ColumnNotFoundException;
import com.tasky.column.exception.ColumnsNotInProjectException;

import com.tasky.member.exception.CannotTransferToSelfException;
import com.tasky.member.exception.MemberNotFoundException;
import com.tasky.member.exception.NotEnoughMembersException;
import com.tasky.member.exception.OnlyOwnerCanTransferException;
import com.tasky.member.exception.OwnerCannotLeaveException;

import com.tasky.task.exception.AssigneeNotMemberException;
import com.tasky.task.exception.InvalidColumnIdException;
import com.tasky.task.exception.TaskNotFoundException;

import com.tasky.comment.exception.CommentDeleteForbiddenException;
import com.tasky.comment.exception.CommentNotFoundException;

import com.tasky.invite.exception.AlreadyProjectMemberException;
import com.tasky.invite.exception.InviteEmailMismatchException;
import com.tasky.invite.exception.InviteNotFoundException;
import com.tasky.invite.exception.InvalidInviteException;
import com.tasky.invite.exception.UserAlreadyMemberException;

import com.tasky.share.exception.ShareLinkNotFound;

import com.tasky.notification.exception.NotificationNotFoundException;

import com.tasky.user.dto.OwnedProjectsErrorResponse;
import com.tasky.user.exception.InvalidPasswordException;
import com.tasky.user.exception.UserStillOwnerOfProjectException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    ResponseEntity<ApiError> emailAlreadyRegistered() {
        return ResponseEntity.badRequest()
            .body(ApiError.of("Email already registered"));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ResponseEntity<ApiError> invalidCredentials() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(ApiError.of("Invalid credentials"));
    }

    @ExceptionHandler(RefreshTokenRequiredException.class)
    ResponseEntity<ApiError> refreshTokenRequired() {
        return ResponseEntity.badRequest()
            .body(ApiError.of("Refresh token is required"));
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    ResponseEntity<ApiError> invalidRefreshToken() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(ApiError.of("Invalid refresh token"));
    }

    @ExceptionHandler(ExpiredRefreshTokenException.class)
    ResponseEntity<ApiError> expiredRefreshToken() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(ApiError.of("Refresh token expired"));
    }

    @ExceptionHandler(UnknownLogoutTokenException.class)
    ResponseEntity<ApiError> unknownLogoutToken() {
        return ResponseEntity.badRequest()
            .body(ApiError.of("Invalid refresh token"));
    }

    @ExceptionHandler(InvalidResetTokenException.class)
    ResponseEntity<ApiError> invalidResetToken() {
        return ResponseEntity.badRequest()
            .body(ApiError.of("Invalid or expired reset link"));
    }

    @ExceptionHandler(UserNotFoundException.class)
    ResponseEntity<ApiError> userNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiError.of("User not found"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> validationFailed(MethodArgumentNotValidException exception) {
        Map<String, String> details = new LinkedHashMap<>();
        exception.getBindingResult()
            .getFieldErrors()
            .forEach(error -> details.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest()
            .body(new ApiError("Validation failed", details));
    }

    @ExceptionHandler(ProjectAccessDeniedException.class)
    ResponseEntity<ApiError> projectAccessDenied() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ApiError.of("Access denied"));
    }

    @ExceptionHandler(OwnerActionForbiddenException.class)
    ResponseEntity<ApiError> ownerActionForbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ApiError.of("Only the owner can perform this action"));
    }

    @ExceptionHandler(ProjectNotFoundException.class)
    ResponseEntity<ApiError> projectNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiError.of("Project not found"));
    }

    @ExceptionHandler(ProjectUpdateForbiddenException.class)
    ResponseEntity<ApiError> projectUpdateForbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ApiError.of("Only the owner can update this project"));
    }

    @ExceptionHandler(ProjectDeleteForbiddenException.class)
    ResponseEntity<ApiError> projectDeleteForbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ApiError.of("Only the owner can delete this project"));
    }

    @ExceptionHandler(ColumnNotFoundException.class)
    ResponseEntity<ApiError> columnNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiError.of("Column not found"));
    }

    @ExceptionHandler(ColumnsNotInProjectException.class)
    ResponseEntity<ApiError> columnsNotInProject() {
        return ResponseEntity.badRequest()
            .body(ApiError.of("Some column IDs do not belong to this project"));
    }

    @ExceptionHandler(InvalidColumnIdException.class)
    ResponseEntity<ApiError> invalidColumnId() {
        return ResponseEntity.badRequest()
            .body(ApiError.of("Invalid column ID"));
    }

    @ExceptionHandler(AssigneeNotMemberException.class)
    ResponseEntity<ApiError> assigneeNotMember() {
        return ResponseEntity.badRequest()
            .body(ApiError.of("Assignee is not a project member"));
    }

    @ExceptionHandler(TaskNotFoundException.class)
    ResponseEntity<ApiError> taskNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiError.of("Task not found"));
    }

    @ExceptionHandler(MemberNotFoundException.class)
    ResponseEntity<ApiError> memberNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiError.of("Member not found"));
    }

    @ExceptionHandler(OwnerCannotLeaveException.class)
    ResponseEntity<ApiError> ownerCannotLeave() {
        return ResponseEntity.badRequest()
            .body(ApiError.of("Transfer ownership before leaving the project"));
    }

    @ExceptionHandler(OnlyOwnerCanTransferException.class)
    ResponseEntity<ApiError> onlyOwnerCanTransfer() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ApiError.of("Only the owner can transfer ownership"));
    }

    @ExceptionHandler(CannotTransferToSelfException.class)
    ResponseEntity<ApiError> cannotTransferToSelf() {
        return ResponseEntity.badRequest()
            .body(ApiError.of("Cannot transfer ownership to yourself"));
    }

    @ExceptionHandler(NotEnoughMembersException.class)
    ResponseEntity<ApiError> notEnoughMembers() {
        return ResponseEntity.badRequest()
            .body(ApiError.of("Add another member before transferring ownership"));
    }

    @ExceptionHandler(CommentDeleteForbiddenException.class)
    ResponseEntity<ApiError> commentDeleteForbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ApiError.of("Only the author can delete this comment"));
    }

    @ExceptionHandler(CommentNotFoundException.class)
    ResponseEntity<ApiError> commentNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiError.of("Comment not found"));
    }

    @ExceptionHandler(AlreadyProjectMemberException.class)
    ResponseEntity<ApiError> alreadyProjectMember() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ApiError.of("This user is already a member of the project"));
    }

    @ExceptionHandler(InviteNotFoundException.class)
    ResponseEntity<ApiError> inviteNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiError.of("Invite not found"));
    }

    @ExceptionHandler(InvalidInviteException.class)
    ResponseEntity<ApiError> invalidInvite() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiError.of("Invalid or expired invite"));
    }

    @ExceptionHandler(InviteEmailMismatchException.class)
    ResponseEntity<ApiError> inviteEmailMismatch() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ApiError.of("This invite was sent to a different email address"));
    }

    @ExceptionHandler(UserAlreadyMemberException.class)
    ResponseEntity<ApiError> userAlreadyMember() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(ApiError.of("You are already a member of this project"));
    }

    @ExceptionHandler(ShareLinkNotFound.class)
    ResponseEntity<ApiError> shareLinkNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiError.of("Share link not found"));
    }

    @ExceptionHandler(InvalidPasswordException.class)
    ResponseEntity<ApiError> invalidPasswordException() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(ApiError.of("Invalid password"));
    }

    @ExceptionHandler(UserStillOwnerOfProjectException.class)
    ResponseEntity<OwnedProjectsErrorResponse> userStillOwnerOfProject(UserStillOwnerOfProjectException exception) {
        return ResponseEntity.badRequest()
            .body(
                    new OwnedProjectsErrorResponse(
                        "Transfer ownership of all projects before deleting your account",
                        exception.getOwnedProjects()
                    )
            );
    }

    @ExceptionHandler(NotificationNotFoundException.class)
    ResponseEntity<ApiError> notificationNotFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiError.of("Notification not found"));
    }
}
