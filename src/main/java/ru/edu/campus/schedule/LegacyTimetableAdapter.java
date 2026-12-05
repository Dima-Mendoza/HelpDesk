package ru.edu.campus.schedule;

import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.model.BusyInterval;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class LegacyTimetableAdapter implements TimetablePort {
    private final LegacyTimetableApi api;

    public LegacyTimetableAdapter(LegacyTimetableApi api) {
        this.api = api;
    }

    @Override
    public List<BusyInterval> busyIntervals(String roomId, LocalDate date) {
        String text = api.loadBusyHours(date.toString()).getOrDefault(roomId, "");
        List<BusyInterval> result = new ArrayList<>();
        if (!text.isBlank()) {
            for (String interval : text.split(";")) {
                String[] parts = interval.trim().split("-");
                if (parts.length != 2) {
                    throw new IllegalArgumentException("Invalid timetable interval: " + interval);
                }
                result.add(new BusyInterval(LocalTime.parse(parts[0].trim()),
                                            LocalTime.parse(parts[1].trim())));
            }
        }
        return result;
    }
}
