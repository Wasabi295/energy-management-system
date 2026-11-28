package ro.tuc.ds2026.monitoring.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ro.tuc.ds2026.monitoring.dtos.SyncEvent;

// consuma evenimentele de sincronizare trimise de device-service
@Component
public class DeviceSyncListener {
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceSyncListener.class);

    private final MonitoringService monitoringService;

    @Autowired
    public DeviceSyncListener(MonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @RabbitListener(queues = "${sync.queue}")
    public void onSyncEvent(SyncEvent event) {
        LOGGER.info("Received sync event {} for device {}", event.getType(), event.getId());
        if ("DEVICE_CREATED".equals(event.getType())) {
            monitoringService.addDevice(event.getId(), event.getName(), event.getMaxConsumption());
        } else if ("DEVICE_DELETED".equals(event.getType())) {
            monitoringService.removeDevice(event.getId());
        }
    }
}
