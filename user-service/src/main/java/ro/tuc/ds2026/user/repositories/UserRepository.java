package ro.tuc.ds2026.user.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.tuc.ds2026.user.entities.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
