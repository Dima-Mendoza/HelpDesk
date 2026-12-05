package helpdesk.repository;

import helpdesk.model.Ticket;
import helpdesk.model.TicketStatus;
import helpdesk.model.TicketPriority;
import java.util.List;
import java.util.Optional;

public interface TicketRepository {
    void add(Ticket ticket);
    List<Ticket> findAll();
    Optional<Ticket> findById(long id);
    List<Ticket> findByStatus(TicketStatus status);
    List<Ticket> findByPriority(TicketPriority priority);
}
