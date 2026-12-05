package helpdesk;

import helpdesk.model.*;

// Не требует PostgreSQL. Проверяет все 25 сочетаний статусов.
public class TransitionChecks {
    public static void main(String[] args) {
        int passed = 0;
        for (TicketStatus from : TicketStatus.values()) {
            for (TicketStatus to : TicketStatus.values()) {
                Ticket ticket = new Ticket(null, "Test", "Test", from, TicketPriority.HIGH,
                        1, null, null, null, null, null);
                boolean expected = (from == TicketStatus.NEW && (to == TicketStatus.IN_PROGRESS || to == TicketStatus.CANCELLED))
                        || (from == TicketStatus.IN_PROGRESS && (to == TicketStatus.RESOLVED || to == TicketStatus.CANCELLED))
                        || (from == TicketStatus.RESOLVED && (to == TicketStatus.CLOSED || to == TicketStatus.IN_PROGRESS));
                boolean actual = true;
                try { ticket.validateTransition(to); }
                catch (IllegalStateException e) { actual = false; }
                if (expected != actual) throw new AssertionError(from + " -> " + to);
                passed++;
                System.out.println("PASS: " + from + " -> " + to + " allowed=" + actual);
            }
        }
        System.out.println("Passed: " + passed + "/25");
    }
}
