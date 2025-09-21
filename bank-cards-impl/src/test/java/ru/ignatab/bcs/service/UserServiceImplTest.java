package ru.ignatab.bcs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import ru.ignatab.bcs.dto.UserCreateDto;
import ru.ignatab.bcs.dto.UserDto;
import ru.ignatab.bcs.mapper.UserMapper;
import ru.ignatab.bcs.model.entity.User;
import ru.ignatab.bcs.model.enums.UserRole;
import ru.ignatab.bcs.repository.UserRepository;
import ru.ignatab.bcs.service.impl.UserServiceImpl;
import ru.ignatab.bcs.util.ConstantsUtil;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Создание нового пользователя")
    void createUserSuccess() {
        UserCreateDto dto = new UserCreateDto(
            "test@example.com",
            "password",
            "Иван",
            "Иванов",
            null);

        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(dto.getPassword())).thenReturn("encodedPassword");
        User savedUser = new User();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = userService.createUser(dto);

        assertNotNull(result);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Попытка создать пользователя с существующим email вызывает исключение")
    void createUserEmailExistsThrows() {
        UserCreateDto dto = new UserCreateDto("test@example.com", "password", "Иван", "Иванов", null);

        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> userService.createUser(dto));

        assertEquals(ConstantsUtil.USER_EXIST, ex.getMessage());
    }

    @Test
    @DisplayName("Смена пароля успешна")
    void changePasswordSuccess() {
        User user = new User();
        user.setPassword("encodedOld");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "encodedOld")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNew");

        userService.changePassword(userId, "oldPass", "newPass");

        assertEquals("encodedNew", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Смена пароля с неверным старым паролем вызывает исключение")
    void changePasswordWrongOldPasswordThrows() {
        User user = new User();
        user.setPassword("encodedOld");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongOld", "encodedOld")).thenReturn(false);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> userService.changePassword(userId, "wrongOld", "newPass"));

        assertEquals(ConstantsUtil.WRONG_OLD_PASSWORD, ex.getMessage());
    }

    @Test
    @DisplayName("Получение пользователя по ID возвращает Optional")
    void getUserByIdReturnsOptional() {
        User user = new User();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        Optional<User> result = userService.getUserById(userId);

        assertTrue(result.isPresent());
        assertEquals(user, result.get());
    }

    @Test
    @DisplayName("Получение пользователя по несуществующему ID возвращает пустой Optional")
    void getUserByIdEmptyOptional() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        Optional<User> result = userService.getUserById(userId);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Получение пользователя по email возвращает Optional")
    void getUserByEmailReturnsOptional() {
        User user = new User();
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        Optional<User> result = userService.getUserByEmail("test@example.com");

        assertTrue(result.isPresent());
        assertEquals(user, result.get());
    }

    @Test
    @DisplayName("Получение пользователя по несуществующему email возвращает пустой Optional")
    void getUserByEmailEmptyOptional() {
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        Optional<User> result = userService.getUserByEmail("notfound@example.com");

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Получение всех пользователей возвращает страницу DTO")
    void getAllUsersReturnsPageOfDto() {
        Pageable pageable = PageRequest.of(0, 10);
        User user = new User();
        Page<User> usersPage = new PageImpl<>(List.of(user));

        when(userRepository.findAll(pageable)).thenReturn(usersPage);
        when(userMapper.userToDto(user)).thenReturn(createTestUserDto());

        Page<UserDto> result = userService.getAllUsers(pageable);

        assertEquals(1, result.getContent().size());
        verify(userRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Если пользователей нет, возвращается пустая страница")
    void getAllUsersEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<User> emptyPage = Page.empty();

        when(userRepository.findAll(pageable)).thenReturn(emptyPage);

        Page<UserDto> result = userService.getAllUsers(pageable);

        assertTrue(result.getContent().isEmpty());
    }

    @Test
    @DisplayName("Обновление пользователя успешно")
    void updateUserSuccess() {
        User user = new User();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        UserDto dto = createTestUserDto();

        when(userRepository.save(user)).thenReturn(user);

        User result = userService.updateUser(userId, dto);

        assertEquals(dto.firstName(), result.getFirstName());
        assertEquals(dto.lastName(), result.getLastName());
        assertEquals(dto.role(), result.getRole());
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Обновление несуществующего пользователя вызывает исключение")
    void updateUserNotFoundThrows() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        UserDto dto = createTestUserDto();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> userService.updateUser(userId, dto));

        assertEquals(ConstantsUtil.USER_NOT_FOUND, ex.getMessage());
    }

    @Test
    @DisplayName("Удаление существующего пользователя")
    void deleteUserSuccess() {
        when(userRepository.existsById(userId)).thenReturn(true);

        userService.deleteUser(userId);

        verify(userRepository).deleteById(userId);
    }

    @Test
    @DisplayName("Удаление несуществующего пользователя вызывает исключение")
    void deleteUserNotFoundThrows() {
        when(userRepository.existsById(userId)).thenReturn(false);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> userService.deleteUser(userId));

        assertEquals(ConstantsUtil.USER_NOT_FOUND, ex.getMessage());
    }

    @Test
    @DisplayName("Создание пользователя с null DTO вызывает NullPointerException")
    void createUserNullDtoThrows() {
        assertThrows(NullPointerException.class, () -> userService.createUser(null));
    }

    @Test
    @DisplayName("Создание пользователя с null email вызывает исключение")
    void createUserNullEmailThrows() {
        UserCreateDto dto = UserCreateDto.builder()
            .email(null)
            .password("pass")
            .firstName("Иван")
            .lastName("Иванов")
            .build();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> userService.createUser(dto));
        assertEquals(ConstantsUtil.EMAIL_IS_EMPTY, ex.getMessage());

    }

    @Test
    @DisplayName("Обновление пользователя с null DTO вызывает NullPointerException")
    void updateUserNullDtoThrows() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(new User()));
        assertThrows(NullPointerException.class, () -> userService.updateUser(userId, null));
    }

    @Test
    @DisplayName("Смена пароля на тот же самый проходит корректно")
    void changePasswordSameAsOld() {
        User user = new User();
        user.setPassword("encodedPass");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("pass", "encodedPass")).thenReturn(true);
        when(passwordEncoder.encode("pass")).thenReturn("encodedPass");

        userService.changePassword(userId, "pass", "pass");

        assertEquals("encodedPass", user.getPassword());
        verify(userRepository).save(user);
    }


    private UserDto createTestUserDto() {
        return UserDto.builder()
            .userId(UUID.randomUUID())
            .email("test@example.com")
            .firstName("Пётр")
            .lastName("Петров")
            .role(UserRole.ADMIN)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }

}
