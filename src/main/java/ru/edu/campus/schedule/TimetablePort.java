package ru.edu.campus.schedule;

import ru.edu.campus.model.BusyInterval;
import java.time.LocalDate;
import java.util.List;

public interface TimetablePort {
    List<BusyInterval> busyIntervals(String roomId, LocalDate date);
}
