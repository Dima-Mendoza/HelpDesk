package helpdesk.model;

import java.time.LocalDateTime;

public abstract class User {
    private final Long id;
    private final String name;
    private final String email;
    private final Long departmentId;
    private final boolean active;
    private final LocalDateTime createdAt;

    public User(Long id, String name, String email, Long departmentId, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.departmentId = departmentId;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Long getDepartmentId() { return departmentId; }
    public boolean getActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public abstract UserRole getRole();
    public abstract void performAction();
}
