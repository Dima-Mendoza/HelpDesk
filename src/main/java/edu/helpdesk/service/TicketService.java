package edu.helpdesk.service;

import edu.helpdesk.model.*;
import edu.helpdesk.repository.CommentRepository;
import edu.helpdesk.repository.TicketRepository;
import edu.helpdesk.repository.UserRepository;

import java.util.List;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class TicketService {
    private final TicketRepository tickets;
    private final UserRepository users;
    private final CommentRepository comments;

    public TicketService(TicketRepository tickets, UserRepository users, CommentRepository comments) {
        this.tickets = tickets;
        this.users = users;
        this.comments = comments;
    }

    public Ticket createTicket(String title,
                               String description,
                               TicketPriority priority,
                               long authorId,
                               Long categoryId) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Тема обязательна");
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Описание обязательно");
        users.findById(authorId).orElseThrow(() -> new IllegalArgumentException("Автор не найден"));
        if (priority == null) throw new IllegalArgumentException("Приоритет обязателен");
        OffsetDateTime dueAt = OffsetDateTime.now(ZoneOffset.UTC).plusHours(slaHours(priority));
        return tickets.create(title.trim(), description.trim(), priority, authorId, categoryId, dueAt);
    }

    public void assignTicket(long ticketId, long assigneeId) {
        tickets.findById(ticketId).orElseThrow(() -> new IllegalArgumentException("Заявка не найдена"));
        User assignee = users.findById(assigneeId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        if (assignee.getRole() != UserRole.SUPPORT) {
            throw new IllegalArgumentException("Исполнителем может быть только SUPPORT");
        }
        int updated = tickets.assign(ticketId, assigneeId);
        if (updated != 1) {
            throw new IllegalStateException("Ожидалось изменение одной заявки, изменено: " + updated);
        }
    }

    public TicketComment addComment(long ticketId, long authorId, String text) {
        tickets.findById(ticketId).orElseThrow(() -> new IllegalArgumentException("Заявка не найдена"));
        users.findById(authorId).orElseThrow(() -> new IllegalArgumentException("Автор комментария не найден"));
        if (text == null || text.isBlank()) throw new IllegalArgumentException("Комментарий пуст");
        return comments.add(ticketId, authorId, text.trim());
    }

    public List<TicketComment> comments(long ticketId) {
        return comments.findByTicketId(ticketId);
    }

    public void changeStatus(long ticketId, TicketStatus newStatus, long changedBy) {
        Ticket ticket = tickets.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Заявка не найдена"));
        users.findById(changedBy).orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        TicketStatus old = ticket.getStatus();
        ticket.transitionTo(newStatus);
        tickets.changeStatusAndRecordHistory(ticketId, old, newStatus, changedBy);
    }

    private int slaHours(TicketPriority priority) {
        if (priority == TicketPriority.CRITICAL) return 1;
        if (priority == TicketPriority.HIGH) return 4;
        if (priority == TicketPriority.MEDIUM) return 8;
        return 24;
    }

    public List<Ticket> findOverdue() { return tickets.findOverdue(); }

    public List<Ticket> findPage(int page, int size) {
        if (page < 1 || size < 1) {
            throw new IllegalArgumentException("Страница и размер должны быть больше нуля");
        }
        return tickets.findPage(size, (long) (page - 1) * size);
    }

    public List<Ticket> findAll() { return tickets.findAll(); }
    public List<Ticket> findByStatus(TicketStatus status) { return tickets.findByStatus(status); }
    public List<Ticket> search(String query) { return tickets.searchByTitle(query); }
    public Ticket find(long id) { return tickets.findById(id).orElseThrow(() -> new IllegalArgumentException("Заявка не найдена")); }
}
