package ro.tuc.ds2026.device.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.tuc.ds2026.device.controllers.handlers.exceptions.model.ResourceNotFoundException;
import ro.tuc.ds2026.device.dtos.DeviceDTO;
import ro.tuc.ds2026.device.dtos.DeviceDetailsDTO;
import ro.tuc.ds2026.device.dtos.builders.DeviceBuilder;
import ro.tuc.ds2026.device.entities.Device;
import ro.tuc.ds2026.device.entities.UserReference;
import ro.tuc.ds2026.device.repositories.DeviceRepository;
import ro.tuc.ds2026.device.repositories.UserReferenceRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DeviceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceService.class);

    private final DeviceRepository deviceRepository;
    private final UserReferenceRepository userReferenceRepository;
    private final SyncEventPublisher syncEventPublisher;

    @Autowired
    public DeviceService(DeviceRepository deviceRepository, UserReferenceRepository userReferenceRepository,
                         SyncEventPublisher syncEventPublisher) {
        this.deviceRepository = deviceRepository;
        this.userReferenceRepository = userReferenceRepository;
        this.syncEventPublisher = syncEventPublisher;
    }

    public List<DeviceDTO> findDevices() {
        return deviceRepository.findAll().stream()
                .map(DeviceBuilder::toDeviceDTO)
                .collect(Collectors.toList());
    }

    public DeviceDTO findDeviceById(UUID id) {
        return DeviceBuilder.toDeviceDTO(getDevice(id));
    }

    public List<DeviceDTO> findDevicesByUser(UUID userId) {
        getUserReference(userId);
        return deviceRepository.findByUserId(userId).stream()
                .map(DeviceBuilder::toDeviceDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public UUID insert(DeviceDetailsDTO dto) {
        Device device = DeviceBuilder.toEntity(dto);
        device.setUser(dto.getUserId() == null ? null : getUserReference(dto.getUserId()));
        device = deviceRepository.save(device);
        syncEventPublisher.deviceCreated(device);
        LOGGER.debug("Device with id {} was inserted in db", device.getId());
        return device.getId();
    }

    @Transactional
    public DeviceDTO update(UUID id, DeviceDetailsDTO dto) {
        Device device = getDevice(id);
        device.setName(dto.getName());
        device.setDescription(dto.getDescription());
        device.setAddress(dto.getAddress());
        device.setMaxConsumption(dto.getMaxConsumption());
        device.setUser(dto.getUserId() == null ? null : getUserReference(dto.getUserId()));
        return DeviceBuilder.toDeviceDTO(deviceRepository.save(device));
    }

    @Transactional
    public void delete(UUID id) {
        deviceRepository.delete(getDevice(id));
        syncEventPublisher.deviceDeleted(id);
        LOGGER.debug("Device with id {} was deleted from db", id);
    }

    @Transactional
    public DeviceDTO assignToUser(UUID deviceId, UUID userId) {
        Device device = getDevice(deviceId);
        device.setUser(getUserReference(userId));
        return DeviceBuilder.toDeviceDTO(deviceRepository.save(device));
    }

    @Transactional
    public DeviceDTO unassign(UUID deviceId) {
        Device device = getDevice(deviceId);
        device.setUser(null);
        return DeviceBuilder.toDeviceDTO(deviceRepository.save(device));
    }

    private Device getDevice(UUID id) {
        return deviceRepository.findById(id).orElseThrow(() -> {
            LOGGER.error("Device with id {} was not found in db", id);
            return new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        });
    }

    private UserReference getUserReference(UUID userId) {
        return userReferenceRepository.findById(userId).orElseThrow(() -> {
            LOGGER.error("User with id {} is not known by the device service", userId);
            return new ResourceNotFoundException("User with id: " + userId);
        });
    }
}
