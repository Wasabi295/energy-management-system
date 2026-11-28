package ro.tuc.ds2026.monitoring.entities;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.UUID;

// copie locala a device-urilor din device-service, primita prin coada de sincronizare
@Entity
@Table(name = "devices")
public class MonitoredDevice implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private UUID id;

    @Column(name = "name")
    private String name;

    @Column(name = "max_consumption")
    private Double maxConsumption;

    public MonitoredDevice() {
    }

    public MonitoredDevice(UUID id, String name, Double maxConsumption) {
        this.id = id;
        this.name = name;
        this.maxConsumption = maxConsumption;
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
