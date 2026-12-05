package ru.edu.campus;

import ru.edu.campus.data.DemoData;
import ru.edu.campus.event.AuditListener;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.*;
import ru.edu.campus.policy.*;
import ru.edu.campus.schedule.*;
import ru.edu.campus.service.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/** Standalone scenario checks for environments without Maven or JUnit. */
public final class SmokeChecks {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);
    private static int passed;

    private static BookingRequest request(EventType type, int people, String start, String end) {
        return new BookingRequest(type, people, DAY, LocalTime.parse(start), LocalTime.parse(end), "Test");
    }

    private static BookingService legacy() {
        return new BookingService(DemoData.rooms(), new LegacyTimetableApi());
    }

    private static BookingService modern() {
        return new BookingService(DemoData.rooms(), new ModernTimetableAdapter(new ModernTimetableApi()));
    }

    private static void check(String name, boolean result) {
        if (!result) throw new AssertionError(name);
        passed++;
        System.out.println("PASS: " + name);
    }

    public static void main(String[] args) {
        BookingRequest lecture = request(EventType.LECTURE, 25, "11:00", "12:00");
        BookingRequest conflict = request(EventType.LECTURE, 25, "09:30", "10:00");
        BookingRequest boundary = request(EventType.LECTURE, 25, "10:30", "11:00");
        BookingRequest hybrid = request(EventType.HYBRID, 25, "11:00", "12:00");
        BookingRequest hybridConflict = request(EventType.HYBRID, 25, "09:30", "10:00");
        check("lecture", legacy().book(lecture).room().id().equals("A101"));
        check("external conflict", legacy().book(conflict).room().id().equals("E201"));
        check("exam", legacy().book(request(EventType.EXAM, 21, "11:00", "12:00")).room().id().equals("D401"));
        check("lab", legacy().book(request(EventType.LAB, 16, "12:00", "13:00")).room().id().equals("B201"));
        check("half-open boundary", legacy().book(boundary).room().id().equals("A101"));
        BookingService s = legacy();
        Booking first = s.book(lecture);
        check("existing booking", s.book(lecture).room().id().equals("E201"));
        check("cancellation", s.cancel(first.id()) && s.book(lecture).room().id().equals("A101"));
        boolean invalid = false;
        try { request(EventType.LECTURE, 20, "12:00", "11:00"); }
        catch (IllegalArgumentException e) { invalid = true; }
        check("invalid interval", invalid);
        check("receipt", new ReceiptFormatter().format(legacy().book(lecture)).equals("Booking #1 | Room A101 | 11:00-12:00"));
        check("hybrid", legacy().book(hybrid).room().id().equals("A101"));
        check("hybrid conflict", legacy().book(hybridConflict).room().id().equals("E201"));
        boolean equal = true;
        for (EventType type : EventType.values()) {
            BookingRequest r = request(type, 16, "12:00", "13:00");
            if (!legacy().book(r).room().id().equals(modern().book(r).room().id())) equal = false;
        }
        check("all event types agree", equal);
        check("modern conflict and boundary", modern().book(hybridConflict).room().id().equals("E201")
            && modern().book(boundary).room().id().equals("A101"));
        List<Room> rooms = List.of(new Room("LAB", RoomType.COMPUTER_LAB, 25, true, true),
            new Room("NO_VIDEO", RoomType.LECTURE_HALL, 26, true, false),
            new Room("NO_PROJECTOR", RoomType.LECTURE_HALL, 27, false, true),
            new Room("SMALL", RoomType.LECTURE_HALL, 24, true, true),
            new Room("OK", RoomType.SEMINAR_ROOM, 30, true, true));
        TimetablePort port = new LegacyTimetableAdapter(new LegacyTimetableApi());
        check("hybrid equipment", new BookingService(rooms, port).book(hybrid).room().id().equals("OK"));
        Map<EventType, RoomSelectionPolicy> policies = DefaultPolicies.create();
        policies.put(EventType.LECTURE, new RoomSelectionPolicy() {
            public boolean isSuitable(Room room, BookingRequest r) { return room.id().equals("D401"); }
        });
        check("replacement policy", new BookingService(DemoData.rooms(), port, policies).book(lecture).room().id().equals("D401"));
        s = legacy();
        AuditListener audit = new AuditListener();
        s.addListener(audit);
        first = s.book(hybrid);
        check("observer", s.cancel(first.id()) && !s.cancel(first.id()) && audit.entries().equals(List.of("CREATED 1", "CANCELLED 1")));
        s = modern();
        boolean noRoom = false;
        try { s.book(request(EventType.HYBRID, 200, "11:00", "12:00")); }
        catch (IllegalStateException e) { noRoom = true; }
        check("no room", noRoom && s.allBookings().isEmpty());
        System.out.println("Standalone checks: " + passed + "/17 passed");
    }
}
