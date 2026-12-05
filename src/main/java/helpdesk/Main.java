package helpdesk;

import helpdesk.model.*;
import helpdesk.repository.*;
import helpdesk.service.*;
import helpdesk.extension.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== HELP DESK ===");
        Customer customer = new Customer(1, "Анна Петрова", "anna@mail.ru");
        SupportAgent agent = new SupportAgent(2, "Сергей Иванов", "sergey@helpdesk.ru");
        Administrator admin = new Administrator(3, "Олег", "admin@helpdesk.ru");
        System.out.println("Клиент: " + customer.getName());
        System.out.println("Специалист: " + agent.getName());

        TicketRepository repository = new InMemoryTicketRepository();
        NotificationService notification = new ConsoleNotificationService();
        TicketService service = new TicketService(notification, repository);

        Ticket ticket = new UniversityTicket(1, "Не работает Wi-Fi",
                "Нет подключения к сети", TicketPriority.HIGH, TicketCategory.NETWORK);
        System.out.println("Заявка #" + ticket.getId() + ": " + ticket.getTitle()
                + " | " + ticket.getStatus());
        service.startTicket(ticket);
        System.out.println("Статус: " + ticket.getStatus());
        service.resolveTicket(ticket);
        System.out.println("Статус: " + ticket.getStatus());
        service.closeTicket(ticket);
        System.out.println("Статус: " + ticket.getStatus());
        service.addTicket(ticket);

        Ticket second = new UniversityTicket(2, "Ошибка приложения",
                "Программа не запускается", TicketPriority.MEDIUM, TicketCategory.SOFTWARE);
        Ticket third = new UniversityTicket(3, "Не печатает принтер",
                "Принтер не отвечает", TicketPriority.LOW, TicketCategory.HARDWARE);
        service.addTicket(second);
        service.addTicket(third);

        System.out.println("\n=== Все заявки ===");
        printTickets(service.getAllTickets());

        System.out.println("\n=== Полиморфизм пользователей ===");
        List<User> users = new ArrayList<>();
        users.add(customer);
        users.add(agent);
        users.add(admin);
        for (User user : users) {
            user.performAction();
        }

        System.out.println("\n=== Проверка запрещённых переходов ===");
        service.resolveTicket(second);
        service.cancelTicket(ticket);

        System.out.println("\n=== Другие способы уведомления ===");
        TicketService emailService = new TicketService(new EmailNotificationService(), repository);
        TicketService telegramService = new TicketService(new TelegramNotificationService(), repository);
        emailService.startTicket(second);
        telegramService.cancelTicket(third);

        System.out.println("\n=== Поиск по ID ===");
        Optional<Ticket> found = repository.findById(2);
        if (found.isPresent()) {
            System.out.println(found.get());
        } else {
            System.out.println("Заявка не найдена");
        }
        System.out.println("ID 99 существует: " + repository.findById(99).isPresent());

        System.out.println("\n=== Заявки IN_PROGRESS ===");
        printTickets(repository.findByStatus(TicketStatus.IN_PROGRESS));
        System.out.println("\n=== Заявки HIGH ===");
        printTickets(repository.findByPriority(TicketPriority.HIGH));
        System.out.println("\n=== Категория NETWORK ===");
        CategoryFilter filter = new CategoryFilter();
        printTickets(filter.findByCategory(repository.findAll(), TicketCategory.NETWORK));

        System.out.println("\n=== Статистика ===");
        service.getStatistics();

        System.out.println("\n=== SLA и история заявки #1 ===");
        System.out.println("Создана: " + ticket.getCreatedAt());
        System.out.println("Срок: " + ticket.getDeadline());
        for (StatusChange change : ticket.getHistory()) {
            System.out.println(change);
        }
    }

    private static void printTickets(List<Ticket> tickets) {
        for (Ticket ticket : tickets) {
            System.out.println(ticket);
        }
    }
}
