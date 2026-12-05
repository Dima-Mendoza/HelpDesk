package ru.edu.campus;

import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.schedule.*;
import ru.edu.campus.event.AuditListener;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.service.ReceiptFormatter;
import java.time.LocalDate;
import java.time.LocalTime;

public final class App {
    public static void main(String[] args) {
        TimetablePort timetable;
        if (args.length == 0 || args[0].equals("legacy")) {
            timetable = new LegacyTimetableAdapter(new LegacyTimetableApi());
        } else if (args[0].equals("modern")) {
            timetable = new ModernTimetableAdapter(new ModernTimetableApi());
        } else {
            throw new IllegalArgumentException("Use legacy or modern");
        }
        BookingService bookingService = new BookingService(DemoData.rooms(), timetable);
        ReceiptFormatter formatter = new ReceiptFormatter();
        LocalDate day = LocalDate.of(2026, 12, 1);

        if (args.length > 1 && args[1].equals("hybrid")) {
            AuditListener audit = new AuditListener();
            bookingService.addListener(audit);
            System.out.println("Source: " + args[0]);
            var first = bookingService.book(new BookingRequest(
                EventType.HYBRID, 25, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Hybrid A"));
            var second = bookingService.book(new BookingRequest(
                EventType.HYBRID, 25, day, LocalTime.of(9, 30), LocalTime.of(10, 0), "Hybrid B"));
            System.out.println("HYBRID: " + formatter.format(first));
            System.out.println("HYBRID (external conflict): " + formatter.format(second));
            bookingService.cancel(first.id());
            System.out.println("Audit: " + audit.entries());
            return;
        }

        var lecture = bookingService.book(new BookingRequest(
            EventType.LECTURE, 25, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Dr. Ivanova"));
        var exam = bookingService.book(new BookingRequest(
            EventType.EXAM, 21, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Prof. Petrov"));
        var lab = bookingService.book(new BookingRequest(
            EventType.LAB, 16, day, LocalTime.of(12, 0), LocalTime.of(13, 0), "Assistant Kim"));

        System.out.println(formatter.format(lecture));
        System.out.println(formatter.format(exam));
        System.out.println(formatter.format(lab));
    }
}
