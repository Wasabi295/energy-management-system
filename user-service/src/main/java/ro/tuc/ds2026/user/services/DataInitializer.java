package ro.tuc.ds2026.user.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ro.tuc.ds2026.user.entities.User;
import ro.tuc.ds2026.user.entities.UserRole;
import ro.tuc.ds2026.user.repositories.UserRepository;

/**
 * Creates a default administrator at startup, so that there is always someone who can log in
 * into the frontend and create the other users.
 */
@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;

    @Autowired
    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           @Value("${admin.username}") String adminUsername,
                           @Value("${admin.password}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByUsername(adminUsername)) {
            return;
        }
        userRepository.save(new User(adminUsername, passwordEncoder.encode(adminPassword),
                "Administrator", null, null, UserRole.ADMIN));
        LOGGER.info("Default admin '{}' was created", adminUsername);
    }
}
