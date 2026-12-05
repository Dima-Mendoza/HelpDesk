package ru.edu.campus.event;

import ru.edu.campus.model.Booking;
import java.util.ArrayList;
import java.util.List;

public final class AuditListener implements BookingListener {
    private final List<String> entries = new ArrayList<>();

    @Override
    public void onCreated(Booking booking) {
        entries.add("CREATED " + booking.id());
    }

    @Override
    public void onCancelled(Booking booking) {
        entries.add("CANCELLED " + booking.id());
    }

    public List<String> entries() {
        return List.copyOf(entries);
    }
}
