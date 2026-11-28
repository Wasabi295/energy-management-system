package ro.tuc.ds2026.monitoring.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.tuc.ds2026.monitoring.dtos.HourlyConsumptionDTO;
import ro.tuc.ds2026.monitoring.entities.MonitoredDevice;
import ro.tuc.ds2026.monitoring.services.MonitoringService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping(value = "/monitoring")
@Tag(name = "Monitoring", description = "Hourly energy consumption computed from the device measurements")
public class MonitoringController {

    private final MonitoringService monitoringService;

    @Autowired
    public MonitoringController(MonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @GetMapping(value = "/devices")
    @Operation(summary = "Get the devices known by the monitoring service (synchronized through RabbitMQ)")
    @ApiResponse(responseCode = "200", description = "List of devices")
    public ResponseEntity<List<MonitoredDevice>> getDevices() {
        return new ResponseEntity<>(monitoringService.findDevices(), HttpStatus.OK);
    }

    @GetMapping(value = "/devices/{id}/consumption")
    @Operation(summary = "Get the hourly energy consumption of a device for one day")
    @ApiResponse(responseCode = "200", description = "Hourly totals in kWh")
    @ApiResponse(responseCode = "404", description = "Device not found")
    public ResponseEntity<List<HourlyConsumptionDTO>> getDailyConsumption(
            @Parameter(description = "Device id") @PathVariable("id") UUID deviceId,
            @Parameter(description = "Day, format yyyy-MM-dd") @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return new ResponseEntity<>(monitoringService.findDailyConsumption(deviceId, date), HttpStatus.OK);
    }
}
