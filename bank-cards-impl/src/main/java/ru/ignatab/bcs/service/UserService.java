package ru.ignatab.bcs.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.ignatab.bcs.dto.UserCreateDto;
import ru.ignatab.bcs.dto.UserDto;
import ru.ignatab.bcs.model.entity.User;

/**
 * Сервис для управления пользователями.
 * <p>
 * Предоставляет методы для создания, обновления, получения и удаления пользователей,
 * а также для изменения пароля.
 */
public interface UserService {

    /**
     * Создает нового пользователя на основе переданного DTO.
     *
     * @param dto объект с данными нового пользователя
     * @return созданный пользователь {@link User}
     */
    User createUser(UserCreateDto dto);

    /**
     * Получает пользователя по его уникальному идентификатору.
     *
     * @param userId уникальный идентификатор пользователя
     * @return {@link UserDto} с пользователем, если найден
     */
    UserDto getUserById(UUID userId);

    /**
     * Получает Дто пользователя по его email.
     *
     * @param email email пользователя
     * @return {@link UserDto} с пользователем, если найден
     */
    UserDto getUserByEmail(String email);

    /**
     * Получает пользователя по его email.
     * Используется для логина.
     * @param email email пользователя
     * @return {@link User} с пользователем, если найден
     */
    User getUserForLoginByEmail(String email);

    /**
     * Получает всех пользователей с поддержкой постраничного вывода.
     *
     * @param pageable объект с параметрами пагинации
     * @return {@link Page} с {@link UserDto} пользователей
     */
    Page<UserDto> getAllUsers(Pageable pageable);

    /**
     * Обновляет данные существующего пользователя.
     *
     * @param userId уникальный идентификатор пользователя
     * @param dto объект с обновленными данными пользователя
     * @return обновленный пользователь {@link User}
     */
    User updateUser(UUID userId, UserDto dto);

    /**
     * Удаляет пользователя по его уникальному идентификатору.
     *
     * @param userId уникальный идентификатор пользователя
     */
    void deleteUser(UUID userId);

    /**
     * Изменяет пароль пользователя.
     *
     * @param userId уникальный идентификатор пользователя
     * @param oldPassword старый пароль
     * @param newPassword новый пароль
     */
    void changePassword(UUID userId, String oldPassword, String newPassword);
}
