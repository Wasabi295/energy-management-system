package ro.tuc.ds2026.monitoring.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

// mesajul trimis de simulator: <timestamp, device_id, measurement_value>
public class MeasurementDTO {

    @JsonProperty("timestamp")
    private long timestamp;

    @JsonProperty("device_id")
    private UUID deviceId;

    @JsonProperty("measurement_value")
    private double value;

    public MeasurementDTO() {
    }

    public MeasurementDTO(long timestamp, UUID deviceId, double value) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.value = value;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public UUID getDeviceId() {
        return deviceId;
    }

    public double getValue() {
        return value;
    }

    @Override
    public String toString() {
        return "{timestamp=" + timestamp + ", device_id=" + deviceId + ", measurement_value=" + value + "}";
    }
}
