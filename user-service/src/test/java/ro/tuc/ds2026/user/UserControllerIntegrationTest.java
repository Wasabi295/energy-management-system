package ro.tuc.ds2026.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.amqp.AmqpConnectException;
import ro.tuc.ds2026.user.dtos.UserDetailsDTO;
import ro.tuc.ds2026.user.entities.UserRole;
import ro.tuc.ds2026.user.repositories.UserRepository;
import ro.tuc.ds2026.user.services.SyncEventPublisher;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @MockBean
    private SyncEventPublisher syncEventPublisher;

    @Test
    void crudFlow() throws Exception {
        UserDetailsDTO dto = new UserDetailsDTO("ana", "secret123", "Ana Pop", "ana@mail.com", "Cluj", UserRole.CLIENT);

        String body = mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        UUID id = objectMapper.readValue(body, UUID.class);
        verify(syncEventPublisher).userCreated(argThat(user -> user.getId().equals(id)));

        // password is stored hashed and never returned
        assertNotEquals("secret123", userRepository.findById(id).get().getPassword());
        mockMvc.perform(get("/users/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("ana")))
                .andExpect(jsonPath("$.password").doesNotExist());

        // duplicate username
        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict());

        dto.setName("Ana Maria Pop");
        dto.setPassword(null);
        mockMvc.perform(put("/users/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Ana Maria Pop")));

        mockMvc.perform(delete("/users/" + id)).andExpect(status().isNoContent());
        verify(syncEventPublisher).userDeleted(id);
        mockMvc.perform(get("/users/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void loginWithDefaultAdmin() throws Exception {
        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role", is("ADMIN")))
                .andExpect(jsonPath("$.password").doesNotExist());
        mockMvc.perform(post("/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidInputIsRejected() throws Exception {
        UserDetailsDTO dto = new UserDetailsDTO("", "pw", "", "not-an-email", null, null);
        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasSize(greaterThan(0))));
    }

    @Test
    void userIsNotSavedWhenBrokerIsDown() throws Exception {
        doThrow(new AmqpConnectException(new RuntimeException("down"))).when(syncEventPublisher).userCreated(any());
        UserDetailsDTO dto = new UserDetailsDTO("bob", "secret123", "Bob", null, null, UserRole.ADMIN);
        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isServiceUnavailable());
        assertFalse(userRepository.existsByUsername("bob"));
    }
}
