package helpdesk.model;

import java.time.LocalDateTime;

public class StatusChange {
    private final TicketStatus oldStatus;
    private final TicketStatus newStatus;
    private final LocalDateTime changedAt;

    public StatusChange(TicketStatus oldStatus, TicketStatus newStatus) {
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedAt = LocalDateTime.now();
    }

    public TicketStatus getOldStatus() { return oldStatus; }
    public TicketStatus getNewStatus() { return newStatus; }
    public LocalDateTime getChangedAt() { return changedAt; }

    @Override
    public String toString() {
        return oldStatus + " -> " + newStatus + " | " + changedAt;
    }
}
