package ro.tuc.ds2026.device.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ro.tuc.ds2026.device.dtos.SyncEvent;
import ro.tuc.ds2026.device.entities.Device;

import java.util.UUID;

// trimite evenimentele de sincronizare pentru device-uri in RabbitMQ
@Component
public class SyncEventPublisher {
    private static final Logger LOGGER = LoggerFactory.getLogger(SyncEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    @Autowired
    public SyncEventPublisher(RabbitTemplate rabbitTemplate, @Value("${sync.exchange}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    public void deviceCreated(Device device) {
        send("device.created", new SyncEvent("DEVICE_CREATED", device.getId(), device.getName(), device.getMaxConsumption()));
    }

    public void deviceDeleted(UUID deviceId) {
        send("device.deleted", new SyncEvent("DEVICE_DELETED", deviceId, null, null));
    }

    private void send(String routingKey, SyncEvent event) {
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
        LOGGER.info("Sent sync event {} for device {}", event.getType(), event.getId());
    }
}
