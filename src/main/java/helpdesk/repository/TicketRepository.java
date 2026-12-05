package helpdesk.repository;
import helpdesk.model.*;
import java.util.List;
import java.util.Optional;

public interface TicketRepository {
    Ticket save(Ticket ticket);
    Optional<Ticket> findById(long id);
    List<Ticket> findAll();
    List<Ticket> findByStatus(TicketStatus status);
    List<Ticket> findByStatusAndPriority(TicketStatus status, TicketPriority priority);
    List<Ticket> search(String text);
    void update(Ticket ticket);
    boolean deleteById(long id);
    void changeStatus(long id, TicketStatus status, long changedBy);
    void assignTicket(long id, long agentId);
    List<TicketStatusHistory> findHistory(long id);
    List<String> findDetails();
    List<String> getStatistics();
}
