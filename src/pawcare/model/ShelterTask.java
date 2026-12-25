package pawcare.model;

import java.time.LocalDate;

/** A dated shelter duty assigned to a volunteer, with completion status. */
public class ShelterTask {
    private String taskId;
    private String volunteerId;
    private String description;
    private LocalDate scheduledDate;
    private boolean completed;

    public ShelterTask(String taskId, String volunteerId, String description,
                       LocalDate scheduledDate, boolean completed) {
        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException("Task ID cannot be blank.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Task description cannot be blank.");
        }
        if (scheduledDate == null) {
            throw new IllegalArgumentException("Scheduled date cannot be null.");
        }

        this.taskId = taskId;
        this.volunteerId = volunteerId;
        this.description = description;
        this.scheduledDate = scheduledDate;
        this.completed = completed;
    }

    public ShelterTask(String taskId, String volunteerId, String description,
                       LocalDate scheduledDate) {
        this(taskId, volunteerId, description, scheduledDate, false);
    }

    public String getTaskId() {
        return taskId;
    }

    public String getVolunteerId() {
        return volunteerId;
    }

    public void setVolunteerId(String volunteerId) {
        this.volunteerId = volunteerId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Task description cannot be blank.");
        }
        this.description = description;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDate scheduledDate) {
        if (scheduledDate == null) {
            throw new IllegalArgumentException("Scheduled date cannot be null.");
        }
        this.scheduledDate = scheduledDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    /** Marks this shelter task as completed. */
    public void markCompleted() {
        this.completed = true;
    }

    @Override
    public String toString() {
        return "Task ID: " + taskId
                + " | Volunteer ID: " + (volunteerId == null ? "Unassigned" : volunteerId)
                + " | Description: " + description
                + " | Date: " + scheduledDate
                + " | Status: " + (completed ? "Completed" : "Pending");
    }

    /** Returns the display label for the task's completion state. */
    public String getStatus() {
        return completed ? "Completed" : "Pending";
    }
}