package ro.tuc.ds2026.user.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.tuc.ds2026.user.controllers.handlers.exceptions.model.DuplicateResourceException;
import ro.tuc.ds2026.user.controllers.handlers.exceptions.model.ParameterValidationException;
import ro.tuc.ds2026.user.controllers.handlers.exceptions.model.ResourceNotFoundException;
import ro.tuc.ds2026.user.controllers.handlers.exceptions.model.UnauthorizedException;
import ro.tuc.ds2026.user.dtos.LoginDTO;
import ro.tuc.ds2026.user.dtos.UserDTO;
import ro.tuc.ds2026.user.dtos.UserDetailsDTO;
import ro.tuc.ds2026.user.dtos.builders.UserBuilder;
import ro.tuc.ds2026.user.entities.User;
import ro.tuc.ds2026.user.repositories.UserRepository;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SyncEventPublisher syncEventPublisher;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       SyncEventPublisher syncEventPublisher) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.syncEventPublisher = syncEventPublisher;
    }

    public List<UserDTO> findUsers() {
        return userRepository.findAll().stream()
                .map(UserBuilder::toUserDTO)
                .collect(Collectors.toList());
    }

    public UserDTO findUserById(UUID id) {
        return UserBuilder.toUserDTO(getUser(id));
    }


    //salvarea userului in baza de date si trimit un eveniment de sincronizare in RabbitMQ
    @Transactional
    public UUID insert(UserDetailsDTO dto) {
        if (dto.getPassword() == null || dto.getPassword().isEmpty()) {
            throw new ParameterValidationException(User.class.getSimpleName(),
                    Collections.singletonList("password:must not be empty"));
        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new DuplicateResourceException(User.class.getSimpleName() + " with username: " + dto.getUsername());
        }
        User user = userRepository.save(UserBuilder.toEntity(dto, passwordEncoder.encode(dto.getPassword())));
        syncEventPublisher.userCreated(user);
        LOGGER.debug("User with id {} was inserted in db", user.getId());
        return user.getId();
    }

    @Transactional
    public UserDTO update(UUID id, UserDetailsDTO dto) {
        User user = getUser(id);
        if (!user.getUsername().equals(dto.getUsername()) && userRepository.existsByUsername(dto.getUsername())) {
            throw new DuplicateResourceException(User.class.getSimpleName() + " with username: " + dto.getUsername());
        }
        user.setUsername(dto.getUsername());
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setAddress(dto.getAddress());
        user.setRole(dto.getRole());
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        return UserBuilder.toUserDTO(userRepository.save(user));
    }

   //sterg userul si trimit un eveniment de sincronizare in RabbitMQ
    @Transactional
    public void delete(UUID id) {
        User user = getUser(id);
        userRepository.delete(user);
        syncEventPublisher.userDeleted(id);
        LOGGER.debug("User with id {} was deleted from db", id);
    }

    
    //autentifiacare de baza: verifica username-ul si hash-ul parolei in BCrypt
    public UserDTO login(LoginDTO dto) {
        return userRepository.findByUsername(dto.getUsername())
                .filter(user -> passwordEncoder.matches(dto.getPassword(), user.getPassword()))
                .map(UserBuilder::toUserDTO)
                .orElseThrow(() -> {
                    LOGGER.error("Failed login for username {}", dto.getUsername());
                    return new UnauthorizedException(User.class.getSimpleName());
                });
    }

    private User getUser(UUID id) {
        return userRepository.findById(id).orElseThrow(() -> {
            LOGGER.error("User with id {} was not found in db", id);
            return new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
        });
    }
}
