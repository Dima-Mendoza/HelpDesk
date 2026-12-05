package helpdesk.extension;

import helpdesk.model.Ticket;
import java.util.ArrayList;
import java.util.List;

public class CategoryFilter {
    public List<Ticket> findByCategory(List<Ticket> tickets, TicketCategory category) {
        List<Ticket> result = new ArrayList<>();
        for (Ticket ticket : tickets) {
            // Категория есть только у заявок университета.
            if (ticket instanceof UniversityTicket) {
                UniversityTicket universityTicket = (UniversityTicket) ticket;
                if (universityTicket.getCategory() == category) {
                    result.add(universityTicket);
                }
            }
        }
        return result;
    }
}
