package ro.tuc.ds2026.device.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.tuc.ds2026.device.entities.UserReference;
import ro.tuc.ds2026.device.repositories.DeviceRepository;
import ro.tuc.ds2026.device.repositories.UserReferenceRepository;

import java.util.UUID;

//sincronizarea userilor intre user-service si device-service
@Service
public class UserReferenceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserReferenceService.class);

    private final UserReferenceRepository userReferenceRepository;
    private final DeviceRepository deviceRepository;

    @Autowired
    public UserReferenceService(UserReferenceRepository userReferenceRepository, DeviceRepository deviceRepository) {
        this.userReferenceRepository = userReferenceRepository;
        this.deviceRepository = deviceRepository;
    }

    // idempotent: calling it twice for the same user is harmless
    @Transactional
    public void addUser(UUID userId) {
        if (!userReferenceRepository.existsById(userId)) {
            userReferenceRepository.save(new UserReference(userId));
            LOGGER.debug("User reference {} was added", userId);
        }
    }

    // the devices of a deleted user are kept, but become unassigned
    @Transactional
    public void removeUser(UUID userId) {
        if (!userReferenceRepository.existsById(userId)) {
            return;
        }
        int devices = deviceRepository.unassignAllFromUser(userId);
        userReferenceRepository.deleteById(userId);
        LOGGER.debug("User reference {} was removed, {} devices unassigned", userId, devices);
    }
}
