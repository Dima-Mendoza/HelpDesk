package ru.edu.campus.event;

import ru.edu.campus.model.Booking;

public interface BookingListener {
    void onCreated(Booking booking);
    void onCancelled(Booking booking);
}
