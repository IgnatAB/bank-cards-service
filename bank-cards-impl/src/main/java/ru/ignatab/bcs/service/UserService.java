package ru.ignatab.bcs.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.ignatab.bcs.dto.UserCreateDto;
import ru.ignatab.bcs.dto.UserDto;
import ru.ignatab.bcs.model.entity.User;

public interface UserService {

    User createUser(UserCreateDto dto);

    Optional<User> getUserById(UUID userId);

    Optional<User> getUserByEmail(String email);

    Page<UserDto> getAllUsers(Pageable pageable);

    User updateUser(UUID userId, UserDto dto);

    void deleteUser(UUID userId);

    void changePassword(UUID userId, String oldPassword, String newPassword);
}
