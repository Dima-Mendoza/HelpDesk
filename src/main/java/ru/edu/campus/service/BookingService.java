package ru.edu.campus.service;

import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.schedule.LegacyTimetableAdapter;
import ru.edu.campus.schedule.TimetablePort;
import ru.edu.campus.model.*;
import ru.edu.campus.policy.DefaultPolicies;
import ru.edu.campus.policy.RoomSelectionPolicy;
import ru.edu.campus.event.BookingListener;
import ru.edu.campus.event.NotificationListener;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class BookingService {
    private final List<Room> rooms;
    private final TimetablePort timetable;
    private final Map<EventType, RoomSelectionPolicy> policies;
    private final List<Booking> bookings = new ArrayList<>();
    private final List<BookingListener> listeners = new ArrayList<>();
    private long nextId = 1;

    // Compatibility with the nine original tests. No vendor logic here.
    public BookingService(List<Room> rooms, LegacyTimetableApi legacyApi) {
        this(rooms, new LegacyTimetableAdapter(legacyApi));
    }

    public BookingService(List<Room> rooms, TimetablePort timetable) {
        this(rooms, timetable, DefaultPolicies.create());
    }

    public BookingService(List<Room> rooms, TimetablePort timetable,
                          Map<EventType, RoomSelectionPolicy> policies) {
        this.rooms = List.copyOf(rooms);
        this.timetable = Objects.requireNonNull(timetable);
        this.policies = Map.copyOf(policies);
        addListener(new NotificationListener());
    }

    public void addListener(BookingListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    public Booking book(BookingRequest request) {
        RoomSelectionPolicy policy = policies.get(request.type());
        if (policy == null) {
            throw new UnsupportedOperationException("Event type not supported: " + request.type());
        }

        Room best = null;
        for (Room room : rooms) {
            if (policy.isSuitable(room, request) && isFree(room, request)) {
                if (best == null || room.capacity() < best.capacity()) {
                    best = room;
                }
            }
        }
        if (best == null) throw new IllegalStateException("No suitable room available");

        Booking booking = new Booking(nextId++, best, request);
        bookings.add(booking);
        for (BookingListener listener : List.copyOf(listeners)) {
            try {
                listener.onCreated(booking);
            } catch (RuntimeException e) {
                System.err.println("Listener failed: " + e.getMessage());
            }
        }
        return booking;
    }

    public boolean cancel(long bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).id() == bookingId) {
                Booking removed = bookings.remove(i);
                for (BookingListener listener : List.copyOf(listeners)) {
                    try {
                        listener.onCancelled(removed);
                    } catch (RuntimeException e) {
                        System.err.println("Listener failed: " + e.getMessage());
                    }
                }
                return true;
            }
        }
        return false;
    }

    public List<Booking> allBookings() {
        return List.copyOf(bookings);
    }

    private boolean isFree(Room room, BookingRequest request) {
        for (BusyInterval interval : timetable.busyIntervals(room.id(), request.date())) {
            if (overlap(request.start(), request.end(), interval.start(), interval.end())) {
                return false;
            }
        }
        for (Booking current : bookings) {
            if (current.room().id().equals(room.id())
                    && current.request().date().equals(request.date())
                    && overlap(request.start(), request.end(),
                               current.request().start(), current.request().end())) {
                return false;
            }
        }
        return true;
    }

    private boolean overlap(LocalTime firstStart, LocalTime firstEnd,
                            LocalTime secondStart, LocalTime secondEnd) {
        return firstStart.isBefore(secondEnd) && secondStart.isBefore(firstEnd);
    }
}
