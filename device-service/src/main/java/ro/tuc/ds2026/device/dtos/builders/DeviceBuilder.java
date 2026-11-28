package ro.tuc.ds2026.device.dtos.builders;

import ro.tuc.ds2026.device.dtos.DeviceDTO;
import ro.tuc.ds2026.device.dtos.DeviceDetailsDTO;
import ro.tuc.ds2026.device.entities.Device;

public class DeviceBuilder {

    private DeviceBuilder() {
    }

    public static DeviceDTO toDeviceDTO(Device device) {
        return new DeviceDTO(device.getId(), device.getName(), device.getDescription(), device.getAddress(),
                device.getMaxConsumption(), device.getUser() == null ? null : device.getUser().getId());
    }

    public static Device toEntity(DeviceDetailsDTO dto) {
        return new Device(dto.getName(), dto.getDescription(), dto.getAddress(), dto.getMaxConsumption());
    }
}
