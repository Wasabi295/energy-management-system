package ro.tuc.ds2026.monitoring.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.tuc.ds2026.monitoring.controllers.handlers.exceptions.model.ResourceNotFoundException;
import ro.tuc.ds2026.monitoring.dtos.HourlyConsumptionDTO;
import ro.tuc.ds2026.monitoring.dtos.MeasurementDTO;
import ro.tuc.ds2026.monitoring.entities.HourlyConsumption;
import ro.tuc.ds2026.monitoring.entities.MonitoredDevice;
import ro.tuc.ds2026.monitoring.repositories.HourlyConsumptionRepository;
import ro.tuc.ds2026.monitoring.repositories.MonitoredDeviceRepository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class MonitoringService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MonitoringService.class);

    private final MonitoredDeviceRepository deviceRepository;
    private final HourlyConsumptionRepository consumptionRepository;

    @Autowired
    public MonitoringService(MonitoredDeviceRepository deviceRepository,
                             HourlyConsumptionRepository consumptionRepository) {
        this.deviceRepository = deviceRepository;
        this.consumptionRepository = consumptionRepository;
    }

    // adauga masuratoarea (consumul pe 10 minute) la totalul orei din care face parte
    @Transactional
    public void processMeasurement(MeasurementDTO measurement) {
        if (!deviceRepository.existsById(measurement.getDeviceId())) {
            LOGGER.warn("Measurement ignored, unknown device {}", measurement.getDeviceId());
            return;
        }
        LocalDateTime hour = LocalDateTime.ofInstant(Instant.ofEpochMilli(measurement.getTimestamp()), ZoneOffset.UTC)
                .truncatedTo(ChronoUnit.HOURS);
        HourlyConsumption consumption = consumptionRepository
                .findByDeviceIdAndHour(measurement.getDeviceId(), hour)
                .orElseGet(() -> new HourlyConsumption(measurement.getDeviceId(), hour));
        consumption.addMeasurement(measurement.getValue());
        consumptionRepository.save(consumption);
        LOGGER.info("Device {} - hour {}: total {} kWh ({} measurements)",
                measurement.getDeviceId(), hour, String.format("%.3f", consumption.getEnergy()),
                consumption.getMeasurements());
    }

    @Transactional
    public void addDevice(UUID id, String name, Double maxConsumption) {
        deviceRepository.save(new MonitoredDevice(id, name, maxConsumption));
    }

    @Transactional
    public void removeDevice(UUID id) {
        consumptionRepository.deleteByDeviceId(id);
        if (deviceRepository.existsById(id)) {
            deviceRepository.deleteById(id);
        }
    }

    public List<MonitoredDevice> findDevices() {
        return deviceRepository.findAll();
    }

    public List<HourlyConsumptionDTO> findDailyConsumption(UUID deviceId, LocalDate day) {
        if (!deviceRepository.existsById(deviceId)) {
            throw new ResourceNotFoundException("Device with id: " + deviceId);
        }
        return consumptionRepository
                .findByDeviceIdAndHourBetweenOrderByHour(deviceId, day.atStartOfDay(), day.atTime(23, 0))
                .stream()
                .map(c -> new HourlyConsumptionDTO(c.getHour(), c.getEnergy(), c.getMeasurements()))
                .collect(Collectors.toList());
    }
}
