package ru.edu.campus.data;

import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;
import java.util.List;

public final class DemoData {
    private DemoData() { }

    public static List<Room> rooms() {
        return List.of(
            new Room("A101", RoomType.LECTURE_HALL, 30, true, true),
            new Room("A102", RoomType.LECTURE_HALL, 50, true, false),
            new Room("E201", RoomType.LECTURE_HALL, 35, true, true),
            new Room("D401", RoomType.LECTURE_HALL, 120, true, true),
            new Room("B201", RoomType.COMPUTER_LAB, 24, true, false),
            new Room("C301", RoomType.SEMINAR_ROOM, 20, true, true)
        );
    }
}
