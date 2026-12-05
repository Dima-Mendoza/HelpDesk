package helpdesk.model;

import java.time.LocalDateTime;

public class TicketComment {
    private final Long id;
    private final long ticketId;
    private final long authorId;
    private final String text;
    private final boolean internal;
    private final LocalDateTime createdAt;
    private final String authorName;

    public TicketComment(Long id, long ticketId, long authorId, String text, boolean internal, LocalDateTime createdAt, String authorName) {
        this.id = id;
        this.ticketId = ticketId;
        this.authorId = authorId;
        this.text = text;
        this.internal = internal;
        this.createdAt = createdAt;
        this.authorName = authorName;
    }

    public Long getId() { return id; }
    public long getTicketId() { return ticketId; }
    public long getAuthorId() { return authorId; }
    public String getText() { return text; }
    public boolean getInternal() { return internal; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getAuthorName() { return authorName; }
    @Override
    public String toString() { return authorName + (internal ? " [внутренний]" : " [внешний]") + ": " + text + " | " + createdAt; }
}
