package helpdesk.service;

import helpdesk.model.Ticket;
import helpdesk.model.TicketStatus;
import helpdesk.repository.TicketRepository;
import java.util.List;

public class TicketService {
    private final NotificationService notificationService;
    private final TicketRepository repository;

    public TicketService(NotificationService notificationService,
                         TicketRepository repository) {
        this.notificationService = notificationService;
        this.repository = repository;
    }

    public void addTicket(Ticket ticket) {
        repository.add(ticket);
    }

    public List<Ticket> getAllTickets() {
        return repository.findAll();
    }

    public void startTicket(Ticket ticket) {
        if (ticket.startProcessing()) {
            notificationService.send("Заявка №" + ticket.getId() + " принята в работу");
        }
    }

    public void resolveTicket(Ticket ticket) {
        if (ticket.resolve()) {
            notificationService.send("По заявке №" + ticket.getId() + " найдено решение");
        }
    }

    public void closeTicket(Ticket ticket) {
        if (ticket.close()) {
            notificationService.send("Заявка №" + ticket.getId() + " закрыта");
        }
    }

    public void cancelTicket(Ticket ticket) {
        if (ticket.cancel()) {
            notificationService.send("Заявка №" + ticket.getId() + " отменена");
        }
    }

    public void getStatistics() {
        for (TicketStatus status : TicketStatus.values()) {
            int count = repository.findByStatus(status).size();
            System.out.println(status + ": " + count);
        }
    }
}
