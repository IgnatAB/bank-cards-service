package ru.ignatab.bcs.repository;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ignatab.bcs.model.entity.User;

/**
 * Репозиторий для работы с сущностью {@link User}.
 * <p>
 * Предоставляет стандартные CRUD операции и дополнительные методы поиска по email.
 */
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Поиск пользователя по email.
     *
     * @param email электронная почта пользователя
     * @return {@link Optional} с найденным пользователем или пустой, если пользователь не найден
     */
    Optional<User> findByEmail(String email);

    /**
     * Проверка существования пользователя с указанным email.
     *
     * @param email электронная почта пользователя
     * @return true, если пользователь с таким email существует, иначе false
     */
    boolean existsByEmail(@Email @NotBlank String email);
}
