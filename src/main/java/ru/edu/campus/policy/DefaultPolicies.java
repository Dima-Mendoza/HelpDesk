package ru.edu.campus.policy;

import ru.edu.campus.model.EventType;
import java.util.EnumMap;
import java.util.Map;

public final class DefaultPolicies {
    private DefaultPolicies() { }

    public static Map<EventType, RoomSelectionPolicy> create() {
        Map<EventType, RoomSelectionPolicy> policies = new EnumMap<>(EventType.class);
        policies.put(EventType.LECTURE, new LectureSelection());
        policies.put(EventType.EXAM, new ExamSelection());
        policies.put(EventType.LAB, new LabSelection());
        policies.put(EventType.HYBRID, new HybridSelection());
        return policies;
    }
}
