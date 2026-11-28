package ro.tuc.ds2026.monitoring.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.tuc.ds2026.monitoring.entities.MonitoredDevice;

import java.util.UUID;

public interface MonitoredDeviceRepository extends JpaRepository<MonitoredDevice, UUID> {
}
