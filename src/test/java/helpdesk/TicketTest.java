package helpdesk;

import helpdesk.model.*;
import helpdesk.repository.*;
import helpdesk.service.*;
import helpdesk.extension.*;

// Простые тесты без JUnit и дополнительных библиотек.
public class TicketTest {
    public static void main(String[] args) {
        Ticket ticket = newTicket(TicketPriority.HIGH);
        check(ticket.getStatus() == TicketStatus.NEW, "Начальный статус");
        check(!ticket.resolve() && ticket.getStatus() == TicketStatus.NEW,
                "Нельзя решить новую заявку");
        check(!ticket.close(), "Нельзя закрыть новую заявку");
        check(ticket.startProcessing(), "Начало работы");
        check(!ticket.startProcessing(), "Нельзя начать работу повторно");
        check(ticket.resolve() && ticket.close() && ticket.getStatus() == TicketStatus.CLOSED,
                "Полный жизненный цикл");
        check(!ticket.cancel(), "Нельзя отменить закрытую заявку");
        check(ticket.getHistory().size() == 3, "История только успешных переходов");
        ticket.getHistory().clear();
        check(ticket.getHistory().size() == 3, "Защита истории");
        Ticket cancelled = newTicket(TicketPriority.LOW);
        check(cancelled.cancel() && !cancelled.startProcessing(), "Отмена заявки");
        check(ticket.getDeadline().equals(ticket.getCreatedAt().plusHours(2)), "SLA HIGH");
        Ticket critical = newTicket(TicketPriority.CRITICAL);
        check(critical.getDeadline().equals(critical.getCreatedAt().plusMinutes(30)), "SLA CRITICAL");
        Ticket medium = newTicket(TicketPriority.MEDIUM);
        check(medium.getDeadline().equals(medium.getCreatedAt().plusHours(8)), "SLA MEDIUM");
        check(cancelled.getDeadline().equals(cancelled.getCreatedAt().plusHours(24)), "SLA LOW");
        boolean rejected = false;
        try {
            new Ticket(2, "  ", "Описание", TicketPriority.LOW);
        } catch (IllegalArgumentException e) {
            rejected = true;
        }
        check(rejected, "Пустое название запрещено");
        TicketRepository repository = new InMemoryTicketRepository();
        repository.add(ticket);
        check(repository.findById(1).isPresent() && repository.findById(99).isEmpty(), "Поиск по ID");
        check(repository.findByStatus(TicketStatus.CLOSED).size() == 1, "Фильтр статуса");
        check(repository.findByPriority(TicketPriority.HIGH).size() == 1, "Фильтр приоритета");
        repository.findAll().clear();
        check(repository.findAll().size() == 1, "Защита коллекции репозитория");
        CountingNotification notification = new CountingNotification();
        TicketService service = new TicketService(notification, repository);
        service.startTicket(ticket);
        check(notification.count == 0, "Нет уведомления при ошибке");
        service.startTicket(critical);
        check(notification.count == 1, "Уведомление при успехе");
        UniversityTicket university = new UniversityTicket(3, "Сеть", "Ошибка",
                TicketPriority.HIGH, TicketCategory.NETWORK);
        repository.add(university);
        check(new CategoryFilter().findByCategory(repository.findAll(), TicketCategory.NETWORK).size() == 1,
                "Фильтр категории");
        System.out.println("Все 22 проверки пройдены.");
    }

    private static Ticket newTicket(TicketPriority priority) {
        return new Ticket(1, "Проверка", "Описание", priority);
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError(name);
        }
        System.out.println("OK: " + name);
    }

    private static class CountingNotification implements NotificationService {
        private int count = 0;
        public void send(String message) { count++; }
    }
}
