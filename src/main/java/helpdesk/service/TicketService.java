package helpdesk.service;

import helpdesk.model.*;
import helpdesk.repository.*;
import java.util.List;

public class TicketService {
    private final TicketRepository tickets;
    private final UserRepository users;
    private final CatalogRepository catalog;
    private final CommentRepository comments;
    private final NotificationService notifications;

    public TicketService(TicketRepository tickets, UserRepository users, CatalogRepository catalog,
                         CommentRepository comments, NotificationService notifications) {
        this.tickets = tickets;
        this.users = users;
        this.catalog = catalog;
        this.comments = comments;
        this.notifications = notifications;
    }

    private User getActiveUser(long id) {
        User user = users.findById(id).orElseThrow();
        if (!user.getActive()) throw new IllegalArgumentException("Пользователь неактивен");
        return user;
    }
    public Ticket createTicket(String title, String description, TicketPriority priority, long customerId, Long categoryId) {
        if (title == null || title.trim().length() < 3 || title.trim().length() > 200) {
            throw new IllegalArgumentException("Название должно содержать от 3 до 200 символов");
        }
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Пустое описание");
        if (priority == null) throw new IllegalArgumentException("Укажите приоритет");
        if (getActiveUser(customerId).getRole() != UserRole.CUSTOMER) {
            throw new IllegalArgumentException("Заявку должен создать клиент");
        }
        if (categoryId != null) {
            Category category = catalog.findCategoryById(categoryId).orElseThrow();
            if (!category.getActive()) throw new IllegalArgumentException("Категория неактивна");
        }
        Ticket ticket = new Ticket(null, title.trim(), description, TicketStatus.NEW, priority,
                customerId, null, categoryId, null, null, null);
        return tickets.save(ticket);
    }
    public void assignTicket(long ticketId, long agentId) {
        if (getActiveUser(agentId).getRole() != UserRole.SUPPORT_AGENT) {
            throw new IllegalArgumentException("Назначать можно только специалиста поддержки");
        }
        tickets.assignTicket(ticketId, agentId);
        notifications.send("Заявка №" + ticketId + " принята в работу");
    }
    public void changeStatus(long ticketId, TicketStatus next, long actorId) {
        User actor = getActiveUser(actorId);
        Ticket ticket = tickets.findById(ticketId).orElseThrow();
        if (actor.getRole() == UserRole.CUSTOMER) {
            if (next != TicketStatus.CANCELLED || ticket.getCustomerId() != actorId) {
                throw new IllegalArgumentException("Клиент может отменить только свою заявку");
            }
        }
        if (next == TicketStatus.IN_PROGRESS && ticket.getAssigneeId() == null) {
            throw new IllegalStateException("Сначала назначьте исполнителя через assignTicket");
        }
        // Проверка самого перехода выполняется повторно по актуальной строке в транзакции.
        ticket.validateTransition(next);
        tickets.changeStatus(ticketId, next, actorId);
        notifications.send("Заявка №" + ticketId + ": " + next);
    }
    public TicketComment addComment(long ticketId, long authorId, String text, boolean internal) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException("Пустой комментарий");
        User author = getActiveUser(authorId);
        Ticket ticket = tickets.findById(ticketId).orElseThrow();
        if (author.getRole() == UserRole.CUSTOMER && (internal || ticket.getCustomerId() != authorId)) {
            throw new IllegalArgumentException("Клиент может писать только внешние комментарии к своей заявке");
        }
        return comments.add(new TicketComment(null, ticketId, authorId, text.trim(), internal, null, author.getName()));
    }
    public List<TicketComment> readComments(long ticketId, long viewerId) {
        User viewer = getActiveUser(viewerId);
        Ticket ticket = tickets.findById(ticketId).orElseThrow();
        if (viewer.getRole() == UserRole.CUSTOMER) {
            if (ticket.getCustomerId() != viewerId) throw new IllegalArgumentException("Чужая заявка");
            return comments.findExternalByTicketId(ticketId);
        }
        return comments.findByTicketId(ticketId);
    }
}
