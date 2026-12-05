package ru.edu.campus.model;

import java.time.LocalTime;

public record BusyInterval(LocalTime start, LocalTime end) {
    public BusyInterval {
        if (start == null || end == null || !start.isBefore(end)) {
            throw new IllegalArgumentException("Invalid busy interval");
        }
    }
}
