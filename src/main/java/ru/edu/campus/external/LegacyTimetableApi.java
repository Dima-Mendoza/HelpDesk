package ru.edu.campus.external;

import java.util.Map;

/** External legacy API: room ID -> semicolon-separated time intervals. */
public final class LegacyTimetableApi {
    public Map<String, String> loadBusyHours(String dateAsText) {
        if (!"2026-12-01".equals(dateAsText)) return Map.of();
        return Map.of(
            "A101", "09:00-10:30",
            "A102", "11:00-12:00",
            "E201", "14:00-15:00",
            "B201", "10:00-11:00"
        );
    }
}
