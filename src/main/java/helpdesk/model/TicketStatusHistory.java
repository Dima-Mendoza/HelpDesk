package helpdesk.model;

import java.time.LocalDateTime;

public class TicketStatusHistory {
    private final long id;
    private final long ticketId;
    private final TicketStatus oldStatus;
    private final TicketStatus newStatus;
    private final Long changedById;
    private final LocalDateTime changedAt;

    public TicketStatusHistory(long id, long ticketId, TicketStatus oldStatus, TicketStatus newStatus, Long changedById, LocalDateTime changedAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedById = changedById;
        this.changedAt = changedAt;
    }

    public long getId() { return id; }
    public long getTicketId() { return ticketId; }
    public TicketStatus getOldStatus() { return oldStatus; }
    public TicketStatus getNewStatus() { return newStatus; }
    public Long getChangedById() { return changedById; }
    public LocalDateTime getChangedAt() { return changedAt; }
    @Override
    public String toString() { return oldStatus + " -> " + newStatus + " | пользователь: " + changedById + " | " + changedAt; }
}
