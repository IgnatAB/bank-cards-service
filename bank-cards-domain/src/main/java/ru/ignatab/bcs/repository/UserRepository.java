package ru.ignatab.bcs.repository;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ignatab.bcs.model.entity.User;

public interface UserRepository extends JpaRepository<User, UUID> {

   Optional<User> findByEmail(String email);

    boolean existsByEmail(@Email @NotBlank String email);
}
