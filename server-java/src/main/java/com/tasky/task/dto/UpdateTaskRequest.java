package com.tasky.task.dto;

import java.util.Set;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

@ValidUpdateTask
public class UpdateTaskRequest {

    private static final Set<String> LABELS = Set.of(
        "BUG", "FEATURE", "IMPROVEMENT", "DOCUMENTATION", "CHORE"
    );
    private static final Set<String> PRIORITIES = Set.of(
        "URGENT", "HIGH", "MEDIUM", "LOW", "NONE"
    );

    private String columnId;
    private boolean columnIdPresent;
    private String title;
    private boolean titlePresent;
    private String description;
    private boolean descriptionPresent;
    private String assigneeId;
    private boolean assigneeIdPresent;
    private String label;
    private boolean labelPresent;
    private String priority;
    private boolean priorityPresent;

    public void setColumnId(String columnId) {
        this.columnId = columnId;
        this.columnIdPresent = true;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titlePresent = true;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    public void setAssigneeId(String assigneeId) {
        this.assigneeId = assigneeId;
        this.assigneeIdPresent = true;
    }

    public void setLabel(String label) {
        this.label = label;
        this.labelPresent = true;
    }

    public void setPriority(String priority) {
        this.priority = priority;
        this.priorityPresent = true;
    }

    public String columnId() {
        return columnId;
    }

    public boolean columnIdPresent() {
        return columnIdPresent;
    }

    public String title() {
        return title;
    }

    public boolean titlePresent() {
        return titlePresent;
    }

    public String description() {
        return description;
    }

    public boolean descriptionPresent() {
        return descriptionPresent;
    }

    public String assigneeId() {
        return assigneeId;
    }

    public boolean assigneeIdPresent() {
        return assigneeIdPresent;
    }

    public String label() {
        return label;
    }

    public boolean labelPresent() {
        return labelPresent;
    }

    public String priority() {
        return priority;
    }

    public boolean priorityPresent() {
        return priorityPresent;
    }

    static boolean validLabel(String label) {
        return LABELS.contains(label);
    }

    static boolean validPriority(String priority) {
        return PRIORITIES.contains(priority);
    }
}

@java.lang.annotation.Target(java.lang.annotation.ElementType.TYPE)
@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidUpdateTask.Validator.class)
@interface ValidUpdateTask {

    String message() default "Validation failed";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<ValidUpdateTask, UpdateTaskRequest> {

        @Override
        public boolean isValid(UpdateTaskRequest request, ConstraintValidatorContext context) {
            if (request == null) {
                return true;
            }
            context.disableDefaultConstraintViolation();
            boolean valid = true;
            if (request.columnIdPresent() && request.columnId() == null) {
                valid = reject(context, "columnId", "Expected string, received null");
            }
            if (request.titlePresent()) {
                String title = request.title();
                if (title == null || title.isEmpty()) {
                    valid = reject(context, "title", "Title is required");
                } else if (title.length() > 200) {
                    valid = reject(context, "title", "Title too long");
                }
            }
            if (request.descriptionPresent() && request.description() == null) {
                valid = reject(context, "description", "Expected string, received null");
            }
            if (request.labelPresent() && request.label() != null && !UpdateTaskRequest.validLabel(request.label())) {
                valid = reject(context, "label", "Invalid label");
            }
            if (request.priorityPresent()) {
                if (request.priority() == null || !UpdateTaskRequest.validPriority(request.priority())) {
                    valid = reject(context, "priority", "Invalid priority");
                }
            }
            return valid;
        }

        private static boolean reject(ConstraintValidatorContext context, String field, String message) {
            context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
            return false;
        }
    }
}
