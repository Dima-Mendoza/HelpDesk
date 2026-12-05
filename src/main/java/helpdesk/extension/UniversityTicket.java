package helpdesk.extension;

import helpdesk.model.Ticket;
import helpdesk.model.TicketPriority;

public class UniversityTicket extends Ticket {
    private final TicketCategory category;

    public UniversityTicket(long id, String title, String description,
                            TicketPriority priority, TicketCategory category) {
        super(id, title, description, priority);
        this.category = category;
    }

    public TicketCategory getCategory() { return category; }

    @Override
    public String toString() {
        return super.toString() + " | " + category;
    }
}
