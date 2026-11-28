package ro.tuc.ds2026.device;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ro.tuc.ds2026.device.dtos.DeviceDetailsDTO;
import ro.tuc.ds2026.device.dtos.SyncEvent;
import ro.tuc.ds2026.device.services.SyncEventPublisher;
import ro.tuc.ds2026.device.services.UserSyncListener;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DeviceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserSyncListener userSyncListener;
    @MockBean
    private SyncEventPublisher syncEventPublisher;

    private UUID createDevice(DeviceDetailsDTO dto) throws Exception {
        String body = mockMvc.perform(post("/devices").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readValue(body, UUID.class);
    }

    @Test
    void crudAndAssignmentFlow() throws Exception {
        UUID userId = UUID.randomUUID();
        // eveniment USER_CREATED primit din coada de sincronizare
        userSyncListener.onSyncEvent(new SyncEvent("USER_CREATED", userId, "ana", null));

        UUID deviceId = createDevice(new DeviceDetailsDTO("Smart meter", "Kitchen", "Cluj", 150.0, null));
        verify(syncEventPublisher).deviceCreated(argThat(d -> d.getId().equals(deviceId)));
        mockMvc.perform(get("/devices/" + deviceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Smart meter")))
                .andExpect(jsonPath("$.userId").value(nullValue()));

        mockMvc.perform(put("/devices/" + deviceId + "/user/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId", is(userId.toString())));
        mockMvc.perform(get("/devices/user/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(put("/devices/" + deviceId).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new DeviceDetailsDTO("Smart meter 2", "Kitchen", "Cluj", 200.0, userId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maxConsumption", is(200.0)));

        // user service deletes the user -> device stays, but is unassigned
        userSyncListener.onSyncEvent(new SyncEvent("USER_DELETED", userId, null, null));
        mockMvc.perform(get("/devices/" + deviceId))
                .andExpect(jsonPath("$.userId").value(nullValue()));

        mockMvc.perform(delete("/devices/" + deviceId)).andExpect(status().isNoContent());
        mockMvc.perform(get("/devices/" + deviceId)).andExpect(status().isNotFound());
    }

    @Test
    void assigningToUnknownUserFails() throws Exception {
        UUID deviceId = createDevice(new DeviceDetailsDTO("Plug", null, null, 10.0, null));
        mockMvc.perform(put("/devices/" + deviceId + "/user/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidInputIsRejected() throws Exception {
        mockMvc.perform(post("/devices").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new DeviceDetailsDTO("", null, null, -5.0, null))))
                .andExpect(status().isBadRequest());
    }
}
