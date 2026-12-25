package com.taskflow.model;

import com.taskflow.exception.InvalidTaskException;

import java.time.LocalDate;

public class Task implements Comparable<Task> {

    private final String ownerUsername;
    private final String id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private int priority;
    private TaskStatus status;

    public Task(String id, String title, String description, LocalDate dueDate, int priority, String ownerUsername) {

        validateOwnerUsername(ownerUsername);
        validateId(id);
        validateTitle(title);
        validateDescription(description);
        validateDueDate(dueDate);
        validatePriority(priority);

        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.ownerUsername = ownerUsername;
        this.status = TaskStatus.TO_DO;
    }

    //==================== getters ====================
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public int getPriority() {
        return priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    //==================== setters ====================
    public void setTitle(String title) {
        validateTitle(title);
        this.title = title;
    }

    public void setDescription(String description) {
        validateDescription(description);
        this.description = description;
    }

    public void setDueDate(LocalDate dueDate) {
        validateDueDate(dueDate);
        this.dueDate = dueDate;
    }

    public void setPriority(int priority) {
        validatePriority(priority);
        this.priority = priority;
    }

    public void setStatus(TaskStatus status) {
        validateStatus(status);
        this.status = status;
    }

    //==================== validations ====================
    private void validateOwnerUsername(String ownerUsername) {
        if (ownerUsername == null || ownerUsername.isBlank()) {
            throw new InvalidTaskException("Owner username cannot be empty.");
        }
    }

    private void validateId(String id) {
        if (id == null || id.isBlank()) {
            throw new InvalidTaskException("Task id cannot be empty.");
        }
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new InvalidTaskException("Task title cannot be empty.");
        }
    }

    private void validateDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new InvalidTaskException("Description cannot be empty.");
        }
    }

    private void validateDueDate(LocalDate dueDate) {
        if (dueDate == null) {
            throw new InvalidTaskException("Due date cannot be empty.");
        }
    }

    private void validatePriority(int priority) {
        if (priority < 1 || priority > 5) {
            throw new InvalidTaskException("Priority must be between 1 and 5.");
        }
    }

    private void validateStatus(TaskStatus status) {
        if (status == null) {
            throw new InvalidTaskException("Status cannot be null.");
        }
    }

    //مقایسه ای
    @Override
    public int compareTo(Task other) {
        int priorityCompare = Integer.compare(other.priority, this.priority);
        if (priorityCompare != 0) {
            return priorityCompare;
        }
        return this.dueDate.compareTo(other.dueDate);
    }

    //رشته
    @Override
    public String toString() {
        return """
                *****************************
                Owner      : %s
                ID         : %s
                Title      : %s
                Description: %s
                Due Date   : %s
                Priority   : %d
                Status     : %s
                *****************************
                """.formatted(ownerUsername, id, title, description, dueDate, priority, status);
    }
}