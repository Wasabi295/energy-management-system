package ro.tuc.ds2026.device.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.tuc.ds2026.device.dtos.DeviceDTO;
import ro.tuc.ds2026.device.dtos.DeviceDetailsDTO;
import ro.tuc.ds2026.device.services.DeviceService;

import javax.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping(value = "/devices")
@Tag(name = "Devices", description = "CRUD operations on devices and device-user associations")
public class DeviceController {

    private final DeviceService deviceService;

    @Autowired
    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping()
    @Operation(summary = "Get all devices")
    @ApiResponse(responseCode = "200", description = "List of devices")
    public ResponseEntity<List<DeviceDTO>> getDevices() {
        return new ResponseEntity<>(deviceService.findDevices(), HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    @Operation(summary = "Get a device by id")
    @ApiResponse(responseCode = "200", description = "The device")
    @ApiResponse(responseCode = "404", description = "Device not found")
    public ResponseEntity<DeviceDTO> getDevice(@Parameter(description = "Device id") @PathVariable("id") UUID deviceId) {
        return new ResponseEntity<>(deviceService.findDeviceById(deviceId), HttpStatus.OK);
    }

    @GetMapping(value = "/user/{userId}")
    @Operation(summary = "Get the devices assigned to a user")
    @ApiResponse(responseCode = "200", description = "List of the user's devices")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<List<DeviceDTO>> getDevicesOfUser(@Parameter(description = "User id") @PathVariable("userId") UUID userId) {
        return new ResponseEntity<>(deviceService.findDevicesByUser(userId), HttpStatus.OK);
    }

    @PostMapping()
    @Operation(summary = "Create a device", description = "userId is optional")
    @ApiResponse(responseCode = "201", description = "Id of the created device")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<UUID> insertDevice(@Valid @RequestBody DeviceDetailsDTO deviceDTO) {
        return new ResponseEntity<>(deviceService.insert(deviceDTO), HttpStatus.CREATED);
    }

    @PutMapping(value = "/{id}")
    @Operation(summary = "Update a device")
    @ApiResponse(responseCode = "200", description = "The updated device")
    @ApiResponse(responseCode = "404", description = "Device or user not found")
    public ResponseEntity<DeviceDTO> updateDevice(@Parameter(description = "Device id") @PathVariable("id") UUID deviceId,
                                                  @Valid @RequestBody DeviceDetailsDTO deviceDTO) {
        return new ResponseEntity<>(deviceService.update(deviceId, deviceDTO), HttpStatus.OK);
    }

    @DeleteMapping(value = "/{id}")
    @Operation(summary = "Delete a device")
    @ApiResponse(responseCode = "204", description = "Device deleted")
    @ApiResponse(responseCode = "404", description = "Device not found")
    public ResponseEntity<Void> deleteDevice(@Parameter(description = "Device id") @PathVariable("id") UUID deviceId) {
        deviceService.delete(deviceId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping(value = "/{id}/user/{userId}")
    @Operation(summary = "Assign a device to a user")
    @ApiResponse(responseCode = "200", description = "The updated device")
    @ApiResponse(responseCode = "404", description = "Device or user not found")
    public ResponseEntity<DeviceDTO> assignDevice(@Parameter(description = "Device id") @PathVariable("id") UUID deviceId,
                                                  @Parameter(description = "User id") @PathVariable("userId") UUID userId) {
        return new ResponseEntity<>(deviceService.assignToUser(deviceId, userId), HttpStatus.OK);
    }

    @DeleteMapping(value = "/{id}/user")
    @Operation(summary = "Remove the user assignment of a device")
    @ApiResponse(responseCode = "200", description = "The updated device")
    @ApiResponse(responseCode = "404", description = "Device not found")
    public ResponseEntity<DeviceDTO> unassignDevice(@Parameter(description = "Device id") @PathVariable("id") UUID deviceId) {
        return new ResponseEntity<>(deviceService.unassign(deviceId), HttpStatus.OK);
    }
}
