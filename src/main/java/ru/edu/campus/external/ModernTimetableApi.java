package ru.edu.campus.external;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** New vendor SDK: structured busy slots instead of legacy text values. */
public final class ModernTimetableApi {
    private static final LocalDate DEMO_DATE = LocalDate.of(2026, 12, 1);

    public List<ScheduleSlot> occupiedSlots(LocalDate date) {
        if (!DEMO_DATE.equals(date)) return List.of();
        return List.of(
            slot("A101", date, "09:00", "10:30"),
            slot("A102", date, "11:00", "12:00"),
            slot("E201", date, "14:00", "15:00"),
            slot("B201", date, "10:00", "11:00")
        );
    }

    private ScheduleSlot slot(String room, LocalDate date, String start, String end) {
        return new ScheduleSlot(room, date, LocalTime.parse(start), LocalTime.parse(end));
    }
}
