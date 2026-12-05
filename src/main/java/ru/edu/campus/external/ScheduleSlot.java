package ru.edu.campus.external;

import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleSlot(String roomId, LocalDate date, LocalTime start, LocalTime end) { }
