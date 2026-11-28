package ro.tuc.ds2026.device.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ro.tuc.ds2026.device.dtos.SyncEvent;

// consuma evenimentele de sincronizare trimise de user-service
@Component
public class UserSyncListener {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserSyncListener.class);

    private final UserReferenceService userReferenceService;

    @Autowired
    public UserSyncListener(UserReferenceService userReferenceService) {
        this.userReferenceService = userReferenceService;
    }

    @RabbitListener(queues = "${sync.queue}")
    public void onSyncEvent(SyncEvent event) {
        LOGGER.info("Received sync event {} for user {}", event.getType(), event.getId());
        if ("USER_CREATED".equals(event.getType())) {
            userReferenceService.addUser(event.getId());
        } else if ("USER_DELETED".equals(event.getType())) {
            userReferenceService.removeUser(event.getId());
        }
    }
}
