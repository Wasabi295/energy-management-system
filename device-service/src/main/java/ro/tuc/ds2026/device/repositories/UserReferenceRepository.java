package ro.tuc.ds2026.device.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.tuc.ds2026.device.entities.UserReference;

import java.util.UUID;

public interface UserReferenceRepository extends JpaRepository<UserReference, UUID> {
}
