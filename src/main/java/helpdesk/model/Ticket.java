package helpdesk.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Ticket {
    private final long id;
    private final String title;
    private final String description;
    private TicketStatus status;
    private final TicketPriority priority;
    private final LocalDateTime createdAt;
    private final LocalDateTime deadline;
    private final List<StatusChange> history = new ArrayList<>();

    public Ticket(long id, String title, String description,
                  TicketPriority priority) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Название не может быть пустым");
        }
        if (priority == null) {
            throw new IllegalArgumentException("Укажите приоритет");
        }
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = TicketStatus.NEW;
        this.createdAt = LocalDateTime.now();
        this.deadline = calculateDeadline();
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TicketStatus getStatus() { return status; }
    public TicketPriority getPriority() { return priority; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getDeadline() { return deadline; }

    public List<StatusChange> getHistory() {
        return new ArrayList<>(history);
    }

    // Срок решения зависит от приоритета (SLA).
    private LocalDateTime calculateDeadline() {
        if (priority == TicketPriority.CRITICAL) {
            return createdAt.plusMinutes(30);
        } else if (priority == TicketPriority.HIGH) {
            return createdAt.plusHours(2);
        } else if (priority == TicketPriority.MEDIUM) {
            return createdAt.plusHours(8);
        }
        return createdAt.plusHours(24);
    }

    // Единственное место изменения статуса и записи истории.
    private void changeStatus(TicketStatus newStatus) {
        history.add(new StatusChange(status, newStatus));
        status = newStatus;
    }

    public boolean startProcessing() {
        if (status != TicketStatus.NEW) {
            System.out.println("Ошибка: в работу берётся только новая заявка");
            return false;
        }
        changeStatus(TicketStatus.IN_PROGRESS);
        return true;
    }

    public boolean resolve() {
        if (status != TicketStatus.IN_PROGRESS) {
            System.out.println("Ошибка: решить можно только заявку в работе");
            return false;
        }
        changeStatus(TicketStatus.RESOLVED);
        return true;
    }

    public boolean close() {
        if (status != TicketStatus.RESOLVED) {
            System.out.println("Ошибка: закрыть можно только решённую заявку");
            return false;
        }
        changeStatus(TicketStatus.CLOSED);
        return true;
    }

    public boolean cancel() {
        if (status == TicketStatus.CLOSED || status == TicketStatus.CANCELLED) {
            System.out.println("Ошибка: заявку уже нельзя отменить");
            return false;
        }
        changeStatus(TicketStatus.CANCELLED);
        return true;
    }

    @Override
    public String toString() {
        return "#" + id + " " + title + " | " + status + " | " + priority;
    }
}
