package helpdesk.model;

import java.time.LocalDateTime;

public class Ticket {
    private final Long id;
    private final String title;
    private final String description;
    private final TicketStatus status;
    private final TicketPriority priority;
    private final long customerId;
    private final Long assigneeId;
    private final Long categoryId;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final LocalDateTime closedAt;

    public Ticket(Long id, String title, String description, TicketStatus status, TicketPriority priority, long customerId, Long assigneeId, Long categoryId, LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime closedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.customerId = customerId;
        this.assigneeId = assigneeId;
        this.categoryId = categoryId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.closedAt = closedAt;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TicketStatus getStatus() { return status; }
    public TicketPriority getPriority() { return priority; }
    public long getCustomerId() { return customerId; }
    public Long getAssigneeId() { return assigneeId; }
    public Long getCategoryId() { return categoryId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
    // Правило из практики №2: решённую заявку можно вернуть в работу.
    public void validateTransition(TicketStatus next) {
        boolean allowed = false;
        if (status == TicketStatus.NEW) {
            allowed = next == TicketStatus.IN_PROGRESS || next == TicketStatus.CANCELLED;
        } else if (status == TicketStatus.IN_PROGRESS) {
            allowed = next == TicketStatus.RESOLVED || next == TicketStatus.CANCELLED;
        } else if (status == TicketStatus.RESOLVED) {
            allowed = next == TicketStatus.CLOSED || next == TicketStatus.IN_PROGRESS;
        }
        if (!allowed) {
            throw new IllegalStateException("Недопустимый переход: " + status + " -> " + next);
        }
    }
    @Override
    public String toString() {
        return "#" + id + " " + title + " | " + status + " | " + priority + " | updated_at=" + updatedAt;
    }
}
