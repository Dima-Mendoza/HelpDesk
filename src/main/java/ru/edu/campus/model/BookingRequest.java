package ru.edu.campus.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public record BookingRequest(EventType type, int attendees, LocalDate date,
                             LocalTime start, LocalTime end, String organizer) {
    public BookingRequest {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        if (attendees <= 0) throw new IllegalArgumentException("Attendees must be positive");
        if (!start.isBefore(end)) throw new IllegalArgumentException("Start must be before end");
        if (organizer == null || organizer.isBlank())
            throw new IllegalArgumentException("Organizer is required");
    }
}
