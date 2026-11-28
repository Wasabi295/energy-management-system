package ro.tuc.ds2026.monitoring.entities;

import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

// consumul total al unui device intr-o ora
@Entity
@Table(name = "hourly_consumption",
        uniqueConstraints = @UniqueConstraint(columnNames = {"device_id", "hour_start"}))
public class HourlyConsumption implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @Column(name = "device_id", nullable = false)
    private UUID deviceId;

    @Column(name = "hour_start", nullable = false)
    private LocalDateTime hour;

    @Column(name = "energy_kwh", nullable = false)
    private double energy;

    @Column(name = "measurements", nullable = false)
    private int measurements;

    public HourlyConsumption() {
    }

    public HourlyConsumption(UUID deviceId, LocalDateTime hour) {
        this.deviceId = deviceId;
        this.hour = hour;
    }

    public void addMeasurement(double value) {
        energy += value;
        measurements++;
    }

    public UUID getId() {
        return id;
    }

    public UUID getDeviceId() {
        return deviceId;
    }

    public LocalDateTime getHour() {
        return hour;
    }

    public double getEnergy() {
        return energy;
    }

    public int getMeasurements() {
        return measurements;
    }
}
