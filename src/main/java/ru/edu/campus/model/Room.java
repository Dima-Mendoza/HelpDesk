package ru.edu.campus.model;

public record Room(String id, RoomType type, int capacity, boolean projector, boolean videoSystem) {
    public Room {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Room ID is required");
        if (type == null) throw new IllegalArgumentException("Room type is required");
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
    }
}
