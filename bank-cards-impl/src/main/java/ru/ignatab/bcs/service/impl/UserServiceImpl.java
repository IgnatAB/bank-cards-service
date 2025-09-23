package ru.ignatab.bcs.service.impl;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ignatab.bcs.dto.UserCreateDto;
import ru.ignatab.bcs.dto.UserDto;
import ru.ignatab.bcs.exception.NotFoundException;
import ru.ignatab.bcs.mapper.UserMapper;
import ru.ignatab.bcs.model.entity.User;
import ru.ignatab.bcs.model.enums.UserRole;
import ru.ignatab.bcs.repository.UserRepository;
import ru.ignatab.bcs.service.UserService;
import ru.ignatab.bcs.util.ConstantsUtil;

/**
 * Реализация сервиса {@link UserService} для управления пользователями.
 * <p>
 * Предоставляет методы для создания, обновления, удаления пользователей, получения информации о
 * пользователях и изменения пароля.
 * <p>
 * Использует {@link UserRepository} для работы с базой данных, {@link PasswordEncoder} для
 * безопасного хэширования паролей и {@link UserMapper} для преобразования сущностей в DTO.
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;


    @Transactional
    @Override
    public UserDto createUser(UserCreateDto dto) {

        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException(ConstantsUtil.EMAIL_IS_EMPTY);
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException(ConstantsUtil.USER_EXIST);
        }

        User user = User.builder()
            .userId(UUID.randomUUID())
            .email(dto.getEmail())
            .password(passwordEncoder.encode(dto.getPassword()))
            .firstName(dto.getFirstName())
            .lastName(dto.getLastName())
            .role(dto.getRole() != null ? dto.getRole() : UserRole.USER)
            .build();

        User savedUser = userRepository.save(user);

        return userMapper.userToDto(savedUser);
    }

    @Transactional
    @Override
    public void changePassword(UUID userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException(ConstantsUtil.USER_NOT_FOUND));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException(ConstantsUtil.WRONG_OLD_PASSWORD);
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public UserDto getUserById(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException(ConstantsUtil.USER_NOT_FOUND + userId));
        return userMapper.userToDto(user);
    }

    @Transactional(readOnly = true)
    public UserDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new NotFoundException(ConstantsUtil.USER_NOT_FOUND + email));
        return userMapper.userToDto(user);
    }

    @Transactional(readOnly = true)
    public User getUserForLoginByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new NotFoundException(ConstantsUtil.USER_NOT_FOUND + ": " + email));
    }

    @Transactional(readOnly = true)
    @Override
    public Page<UserDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
            .map(userMapper::userToDto);
    }

    @Transactional
    @Override
    public UserDto updateUser(UUID userId, UserDto dto) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException(ConstantsUtil.USER_NOT_FOUND));

        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setRole(dto.role());

        User savedUser = userRepository.save(user);

        return userMapper.userToDto(savedUser);
    }

    @Transactional
    @Override
    public void deleteUser(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException(ConstantsUtil.USER_NOT_FOUND);
        }
        userRepository.deleteById(userId);
    }
}
