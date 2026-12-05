package edu.helpdesk.model;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

public class Ticket {
    private final long id;
    private final String title;
    private final String description;
    private TicketStatus status;
    private final TicketPriority priority;
    private final long authorId;
    private Long assigneeId;
    private final Long categoryId;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final OffsetDateTime dueAt;

    public Ticket(long id,
                  String title,
                  String description,
                  TicketStatus status,
                  TicketPriority priority,
                  long authorId,
                  Long assigneeId,
                  Long categoryId,
                  LocalDateTime createdAt,
                  LocalDateTime updatedAt,
                  OffsetDateTime dueAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.authorId = authorId;
        this.assigneeId = assigneeId;
        this.categoryId = categoryId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.dueAt = dueAt;
    }

    public boolean canTransitionTo(TicketStatus next) {
        if (status == next) {
            return true;
        }
        if (status == TicketStatus.NEW) {
            return next == TicketStatus.IN_PROGRESS;
        }
        if (status == TicketStatus.IN_PROGRESS) {
            return next == TicketStatus.RESOLVED || next == TicketStatus.NEW;
        }
        if (status == TicketStatus.RESOLVED) {
            return next == TicketStatus.CLOSED || next == TicketStatus.IN_PROGRESS;
        }
        return false;
    }

    public void transitionTo(TicketStatus next) {
        if (!canTransitionTo(next)) {
            throw new IllegalStateException("Недопустимый переход " + status + " -> " + next);
        }
        this.status = next;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TicketStatus getStatus() { return status; }
    public TicketPriority getPriority() { return priority; }
    public long getAuthorId() { return authorId; }
    public Long getAssigneeId() { return assigneeId; }
    public Long getCategoryId() { return categoryId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public OffsetDateTime getDueAt() { return dueAt; }

    @Override
    public String toString() {
        return "#" + id + " [" + status + "/" + priority + "] " + title
                + " | author=" + authorId + " | assignee=" + assigneeId
                + " | due=" + dueAt;
    }
}
