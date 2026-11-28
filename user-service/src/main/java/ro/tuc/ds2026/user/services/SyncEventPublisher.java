package ro.tuc.ds2026.user.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ro.tuc.ds2026.user.dtos.SyncEvent;
import ro.tuc.ds2026.user.entities.User;

import java.util.UUID;

// trimite evenimentele de sincronizare pentru useri in RabbitMQ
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

    public void userCreated(User user) {
        send("user.created", new SyncEvent("USER_CREATED", user.getId(), user.getUsername(), user.getRole().name()));
    }

    public void userDeleted(UUID userId) {
        send("user.deleted", new SyncEvent("USER_DELETED", userId, null, null));
    }

    private void send(String routingKey, SyncEvent event) {
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
        LOGGER.info("Sent sync event {} for user {}", event.getType(), event.getId());
    }
}
