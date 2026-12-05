package ru.edu.campus.schedule;

import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.external.ScheduleSlot;
import ru.edu.campus.model.BusyInterval;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class ModernTimetableAdapter implements TimetablePort {
    private final ModernTimetableApi api;

    public ModernTimetableAdapter(ModernTimetableApi api) {
        this.api = api;
    }

    @Override
    public List<BusyInterval> busyIntervals(String roomId, LocalDate date) {
        List<BusyInterval> result = new ArrayList<>();
        for (ScheduleSlot slot : api.occupiedSlots(date)) {
            if (slot.roomId().equals(roomId) && slot.date().equals(date)) {
                result.add(new BusyInterval(slot.start(), slot.end()));
            }
        }
        return result;
    }
}
