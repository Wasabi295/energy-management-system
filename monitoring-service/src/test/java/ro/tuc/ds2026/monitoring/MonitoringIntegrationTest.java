package ro.tuc.ds2026.monitoring;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import ro.tuc.ds2026.monitoring.dtos.MeasurementDTO;
import ro.tuc.ds2026.monitoring.dtos.SyncEvent;
import ro.tuc.ds2026.monitoring.services.DeviceSyncListener;
import ro.tuc.ds2026.monitoring.services.MeasurementListener;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MonitoringIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private DeviceSyncListener deviceSyncListener;
    @Autowired
    private MeasurementListener measurementListener;

    private static long at(int hour, int minute) {
        return LocalDateTime.of(2026, 11, 20, hour, minute).toInstant(ZoneOffset.UTC).toEpochMilli();
    }

    @Test
    void measurementsAreAggregatedPerHour() throws Exception {
        UUID deviceId = UUID.randomUUID();
        deviceSyncListener.onSyncEvent(new SyncEvent("DEVICE_CREATED", deviceId, "Smart meter", 150.0));

        measurementListener.onMeasurement(new MeasurementDTO(at(10, 0), deviceId, 0.5));
        measurementListener.onMeasurement(new MeasurementDTO(at(10, 10), deviceId, 0.25));
        measurementListener.onMeasurement(new MeasurementDTO(at(10, 50), deviceId, 0.25));
        measurementListener.onMeasurement(new MeasurementDTO(at(11, 0), deviceId, 0.3));
        // device necunoscut: mesajul este ignorat
        measurementListener.onMeasurement(new MeasurementDTO(at(10, 0), UUID.randomUUID(), 9.0));

        mockMvc.perform(get("/monitoring/devices/" + deviceId + "/consumption").param("date", "2026-11-20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].energy", closeTo(1.0, 0.0001)))
                .andExpect(jsonPath("$[0].measurements", is(3)))
                .andExpect(jsonPath("$[1].energy", closeTo(0.3, 0.0001)));

        deviceSyncListener.onSyncEvent(new SyncEvent("DEVICE_DELETED", deviceId, null, null));
        mockMvc.perform(get("/monitoring/devices/" + deviceId + "/consumption").param("date", "2026-11-20"))
                .andExpect(status().isNotFound());
    }
}
