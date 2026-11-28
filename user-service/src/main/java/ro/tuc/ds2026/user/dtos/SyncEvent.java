package ro.tuc.ds2026.user.dtos;

import java.util.UUID;

public class SyncEvent {
    private String type;
    private UUID id;
    private String name;
    private String role;

    public SyncEvent() {
    }

    public SyncEvent(String type, UUID id, String name, String role) {
        this.type = type;
        this.id = id;
        this.name = name;
        this.role = role;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
