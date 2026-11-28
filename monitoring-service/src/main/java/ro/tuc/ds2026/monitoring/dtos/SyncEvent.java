package ro.tuc.ds2026.monitoring.dtos;

import java.util.UUID;

public class SyncEvent {
    private String type;
    private UUID id;
    private String name;
    private Double maxConsumption;

    public SyncEvent() {
    }

    public SyncEvent(String type, UUID id, String name, Double maxConsumption) {
        this.type = type;
        this.id = id;
        this.name = name;
        this.maxConsumption = maxConsumption;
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

    public Double getMaxConsumption() {
        return maxConsumption;
    }

    public void setMaxConsumption(Double maxConsumption) {
        this.maxConsumption = maxConsumption;
    }
}
