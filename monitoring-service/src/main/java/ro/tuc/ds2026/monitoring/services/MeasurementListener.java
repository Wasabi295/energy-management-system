package ro.tuc.ds2026.monitoring.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ro.tuc.ds2026.monitoring.dtos.MeasurementDTO;

// consumer pentru coada de masuratori (Data Collection Broker)
@Component
public class MeasurementListener {
    private static final Logger LOGGER = LoggerFactory.getLogger(MeasurementListener.class);

    private final MonitoringService monitoringService;

    @Autowired
    public MeasurementListener(MonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @RabbitListener(queues = "${measurements.queue}")
    public void onMeasurement(MeasurementDTO measurement) {
        LOGGER.info("Received measurement {}", measurement);
        monitoringService.processMeasurement(measurement);
    }
}
