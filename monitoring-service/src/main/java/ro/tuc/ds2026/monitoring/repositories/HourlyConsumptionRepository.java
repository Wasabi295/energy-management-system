package ro.tuc.ds2026.monitoring.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.tuc.ds2026.monitoring.entities.HourlyConsumption;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HourlyConsumptionRepository extends JpaRepository<HourlyConsumption, UUID> {

    Optional<HourlyConsumption> findByDeviceIdAndHour(UUID deviceId, LocalDateTime hour);

    List<HourlyConsumption> findByDeviceIdAndHourBetweenOrderByHour(UUID deviceId, LocalDateTime from, LocalDateTime to);

    void deleteByDeviceId(UUID deviceId);
}
