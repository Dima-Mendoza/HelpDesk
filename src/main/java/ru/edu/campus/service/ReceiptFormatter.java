package ru.edu.campus.service;

import ru.edu.campus.model.Booking;

/** A small, stable utility with no current need for polymorphism. */
public final class ReceiptFormatter {
    public String format(Booking booking) {
        return "Booking #" + booking.id() + " | Room " + booking.room().id()
            + " | " + booking.request().start() + "-" + booking.request().end();
    }
}
