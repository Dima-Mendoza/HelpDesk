package ru.edu.campus;

import org.junit.jupiter.api.Test;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.event.AuditListener;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.*;
import ru.edu.campus.policy.DefaultPolicies;
import ru.edu.campus.policy.RoomSelectionPolicy;
import ru.edu.campus.schedule.*;
import ru.edu.campus.service.BookingService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class PatternExtensionTest {
    private final LocalDate day = LocalDate.of(2026, 12, 1);
    private final TimetablePort legacy = new LegacyTimetableAdapter(new LegacyTimetableApi());
    private final TimetablePort modern = new ModernTimetableAdapter(new ModernTimetableApi());

    private BookingRequest request(EventType type, int people, String start, String end) {
        return new BookingRequest(type, people, day, LocalTime.parse(start), LocalTime.parse(end), "Test");
    }

    private BookingService service(TimetablePort source) {
        return new BookingService(DemoData.rooms(), source);
    }

    @Test
    void hybridSelectsSmallestFreeRoom() {
        assertEquals("A101", service(legacy).book(request(EventType.HYBRID, 25, "11:00", "12:00")).room().id());
    }

    @Test
    void hybridSkipsBusyRoom() {
        assertEquals("E201", service(legacy).book(request(EventType.HYBRID, 25, "09:30", "10:00")).room().id());
    }

    @Test
    void providersAgreeForAllEventTypes() {
        for (EventType type : EventType.values()) {
            BookingRequest r = request(type, 16, "12:00", "13:00");
            assertEquals(service(legacy).book(r).room().id(), service(modern).book(r).room().id());
        }
    }

    @Test
    void providersAgreeForConflictAndBoundary() {
        for (TimetablePort source : List.of(legacy, modern)) {
            assertEquals("E201", service(source).book(request(EventType.HYBRID, 25, "09:30", "10:00")).room().id());
            assertEquals("A101", service(source).book(request(EventType.LECTURE, 25, "10:30", "11:00")).room().id());
        }
    }

    @Test
    void hybridExcludesComputerLabAndMissingEquipment() {
        List<Room> rooms = List.of(
            new Room("LAB", RoomType.COMPUTER_LAB, 25, true, true),
            new Room("NO_VIDEO", RoomType.LECTURE_HALL, 26, true, false),
            new Room("NO_PROJECTOR", RoomType.LECTURE_HALL, 27, false, true),
            new Room("SMALL", RoomType.LECTURE_HALL, 24, true, true),
            new Room("OK", RoomType.SEMINAR_ROOM, 30, true, true));
        BookingService s = new BookingService(rooms, legacy);
        assertEquals("OK", s.book(request(EventType.HYBRID, 25, "11:00", "12:00")).room().id());
    }

    @Test
    void policyCanBeReplacedAtAssembly() {
        Map<EventType, RoomSelectionPolicy> policies = DefaultPolicies.create();
        policies.put(EventType.LECTURE, new RoomSelectionPolicy() {
            @Override public boolean isSuitable(Room room, BookingRequest r) {
                return room.id().equals("D401") && room.capacity() >= r.attendees();
            }
        });
        BookingService s = new BookingService(DemoData.rooms(), legacy, policies);
        assertEquals("D401", s.book(request(EventType.LECTURE, 25, "11:00", "12:00")).room().id());
    }

    @Test
    void auditReceivesCreationAndCancellation() {
        BookingService s = service(legacy);
        AuditListener audit = new AuditListener();
        s.addListener(audit);
        Booking b = s.book(request(EventType.HYBRID, 25, "11:00", "12:00"));
        assertTrue(s.cancel(b.id()));
        assertFalse(s.cancel(b.id()));
        assertEquals(List.of("CREATED 1", "CANCELLED 1"), audit.entries());
    }

    @Test
    void noSuitableRoomDoesNotCreateBooking() {
        BookingService s = service(modern);
        assertThrows(IllegalStateException.class,
            () -> s.book(request(EventType.HYBRID, 200, "11:00", "12:00")));
        assertTrue(s.allBookings().isEmpty());
    }
}
