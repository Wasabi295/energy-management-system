package ro.tuc.ds2026.monitoring.dtos;

import java.time.LocalDateTime;

public class HourlyConsumptionDTO {
    private LocalDateTime hour;
    private double energy;
    private int measurements;

    public HourlyConsumptionDTO() {
    }

    public HourlyConsumptionDTO(LocalDateTime hour, double energy, int measurements) {
        this.hour = hour;
        this.energy = energy;
        this.measurements = measurements;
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
