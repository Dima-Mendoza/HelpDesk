package ru.edu.campus.event;

import ru.edu.campus.model.Booking;

public final class NotificationListener implements BookingListener {
    @Override
    public void onCreated(Booking booking) {
        System.out.println("[notification] Confirmed " + booking.id()
            + " for " + booking.request().organizer());
    }

    @Override
    public void onCancelled(Booking booking) {
        System.out.println("[notification] Cancelled " + booking.id());
    }
}
