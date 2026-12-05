package helpdesk;

import helpdesk.config.DatabaseConfig;
import helpdesk.model.*;
import helpdesk.repository.*;
import helpdesk.repository.jdbc.*;
import helpdesk.service.*;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        System.out.println("=== HELP DESK / PostgreSQL ===");
        try (Connection connection = DatabaseConfig.getConnection()) {
            System.out.println("Подключение успешно: " + connection.getMetaData().getDatabaseProductVersion());
            System.out.println("AutoCommit = " + connection.getAutoCommit());
        }
        TicketRepository tickets = new JdbcTicketRepository();
        UserRepository users = new JdbcUserRepository();
        CatalogRepository catalog = new JdbcCatalogRepository();
        CommentRepository comments = new JdbcCommentRepository();
        TicketService service = new TicketService(tickets, users, catalog, comments, new ConsoleNotificationService());

        // Повторный запуск без INSERT: читаем ранее сохранённые данные.
        if (args.length > 0 && args[0].equals("list")) {
            System.out.println("=== СОХРАНЁННЫЕ ЗАЯВКИ ===");
            for (String row : tickets.findDetails()) System.out.println(row);
            return;
        }
        User customer = users.findByEmail("anna@example.org").orElseThrow();
        User agent = users.findByEmail("sergey.net@example.org").orElseThrow();
        System.out.println("Клиент: " + customer.getName());
        System.out.println("Исполнитель: " + agent.getName());
        System.out.println("Отсутствующий email: " + users.findByEmail("missing@example.org").isEmpty());
        System.out.println("=== КАТЕГОРИИ ===");
        Category selected = null;
        for (Category category : catalog.findAllCategories()) {
            System.out.println(category);
            if (category.getName().equals("Сеть") && category.getActive()) selected = category;
        }
        if (selected == null) throw new IllegalStateException("Нет активной категории Сеть");
        System.out.println("=== ПОДРАЗДЕЛЕНИЯ ===");
        for (Department department : catalog.findAllDepartments()) System.out.println(department);

        Ticket ticket = service.createTicket("Не работает Wi-Fi", "Ноутбук подключён, но Интернета нет",
                selected.getDefaultPriority(), customer.getId(), selected.getId());
        long id = ticket.getId();
        System.out.println("=== ЖИЗНЕННЫЙ ЦИКЛ ===");
        System.out.println("ID из PostgreSQL: " + id);
        System.out.println(tickets.findById(id).orElseThrow());
        service.assignTicket(id, agent.getId());
        System.out.println(tickets.findById(id).orElseThrow());
        service.addComment(id, customer.getId(), "После перезагрузки сеть не появилась", false);
        service.changeStatus(id, TicketStatus.RESOLVED, agent.getId());
        System.out.println(tickets.findById(id).orElseThrow());
        service.addComment(id, agent.getId(), "Исправлены настройки DNS", true);
        service.changeStatus(id, TicketStatus.CLOSED, agent.getId());
        System.out.println(tickets.findById(id).orElseThrow());
        System.out.println("=== ИСТОРИЯ СТАТУСОВ ===");
        for (TicketStatusHistory history : tickets.findHistory(id)) System.out.println(history);
        System.out.println("=== ВСЕ КОММЕНТАРИИ (СОТРУДНИК) ===");
        for (TicketComment comment : service.readComments(id, agent.getId())) System.out.println(comment);
        System.out.println("=== ТОЛЬКО ВНЕШНИЕ (КЛИЕНТ) ===");
        for (TicketComment comment : service.readComments(id, customer.getId())) System.out.println(comment);
        System.out.println("=== JOIN: КАРТОЧКИ ЗАЯВОК ===");
        for (String row : tickets.findDetails()) System.out.println(row);
        System.out.println("=== ФИЛЬТР CLOSED + HIGH ===");
        for (Ticket item : tickets.findByStatusAndPriority(TicketStatus.CLOSED, TicketPriority.HIGH)) System.out.println(item);
        System.out.println("=== ПОИСК ILIKE: wi-fi ===");
        for (Ticket item : tickets.search("wi-fi")) System.out.println(item);
        System.out.println("=== СТАТИСТИКА ===");
        for (String row : tickets.getStatistics()) System.out.println(row);
        System.out.println("Перезапустите с аргументом list: заявка #" + id + " сохранена.");
    }
}
