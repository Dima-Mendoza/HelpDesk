package edu.helpdesk;

import edu.helpdesk.model.Ticket;
import edu.helpdesk.model.TicketPriority;
import edu.helpdesk.model.TicketStatus;

/** Local checks independent of PostgreSQL. */
public class ModelChecks {
    public static void main(String[] args) {
        boolean[][] expected = {
                {true, true, false, false},
                {true, true, true, false},
                {false, true, true, true},
                {false, false, false, true}
        };
        int count = 0;
        for (TicketStatus old : TicketStatus.values()) {
            for (TicketStatus next : TicketStatus.values()) {
                Ticket ticket = new Ticket(1, "Test", "Description", old,
                        TicketPriority.HIGH, 1, null, null, null, null, null);
                boolean accepted = true;
                try {
                    ticket.transitionTo(next);
                } catch (IllegalStateException e) {
                    accepted = false;
                }
                if (accepted != expected[old.ordinal()][next.ordinal()]) {
                    throw new AssertionError(old + " -> " + next);
                }
                TicketStatus expectedStatus = old;
                if (accepted) expectedStatus = next;
                if (ticket.getStatus() != expectedStatus) throw new AssertionError("Unexpected state");
                count++;
            }
        }
        System.out.println("Local model checks: " + count + " passed");
    }
}
