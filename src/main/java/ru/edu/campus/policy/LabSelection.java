package ru.edu.campus.policy;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;

public final class LabSelection implements RoomSelectionPolicy {
    @Override
    public boolean isSuitable(Room room, BookingRequest request) {
        return room.type() == RoomType.COMPUTER_LAB
            && room.capacity() >= request.attendees();
    }
}
