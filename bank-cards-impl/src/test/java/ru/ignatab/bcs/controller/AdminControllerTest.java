package ru.ignatab.bcs.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.ignatab.bcs.dto.CardCreateRequest;
import ru.ignatab.bcs.dto.CardDto;
import ru.ignatab.bcs.dto.UserCreateDto;
import ru.ignatab.bcs.dto.UserDto;
import ru.ignatab.bcs.mapper.UserMapper;
import ru.ignatab.bcs.model.entity.User;
import ru.ignatab.bcs.model.enums.UserRole;
import ru.ignatab.bcs.security.JwtTokenUtil;
import ru.ignatab.bcs.service.CardService;
import ru.ignatab.bcs.service.UserService;
import ru.ignatab.bcs.util.ConstantsUtil;

/**
 * Unit-тесты для {@link AdminController} с использованием {@link MockMvc}.
 * <p>
 * Проверяются основные эндпоинты администратора:
 * <ul>
 *     <li>Создание, блокировка и активация карт</li>
 *     <li>Получение всех карт и карт </li>
 *     <li>Создание, обновление и удаление пользователей</li>
 *     <li>Смена пароля текущим пользователем</li>
 *     <li>Получение пользователя по email</li>
 * </ul>
 * <p>
 * Тесты используют {@link MockBean} для {@link CardService}, {@link UserService} и {@link UserMapper}.
 * {@link JwtTokenUtil} нужен для корректного запуска контекста.
 */
@WebMvcTest(AdminController.class)
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JwtTokenUtil jwtTokenUtil;

    @MockBean
    private CardService cardService;

    @MockBean
    private UserService userService;

    @MockBean
    private UserMapper userMapper;

    private final UUID userId = UUID.randomUUID();
    private final UUID cardId = UUID.randomUUID();

    @BeforeEach
    void setup() {
    }

    @Test
    @DisplayName("Создание карты")
    @WithMockUser(roles = "ADMIN")
    void createCardSuccess() throws Exception {
        CardCreateRequest request = new CardCreateRequest(userId);
        CardDto dto = new CardDto();
        when(cardService.createCard(userId)).thenReturn(dto);

        mockMvc.perform(post("/api/v1/admin/cards")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk());

        verify(cardService).createCard(userId);
    }

    @Test
    @DisplayName("Блокировка карты")
    @WithMockUser(roles = "ADMIN")
    void blockCardSuccess() throws Exception {
        doNothing().when(cardService).blockCard(cardId);

        mockMvc.perform(post("/api/v1/admin/cards/{cardId}/block", cardId)
                .with(csrf()))
            .andExpect(status().isOk());

        verify(cardService).blockCard(cardId);
    }

    @Test
    @DisplayName("Получение всех карт")
    @WithMockUser(roles = "ADMIN")
    void getAllCardsSuccess() throws Exception {
        Page<CardDto> page = new PageImpl<>(List.of(new CardDto()));
        when(cardService.getAllCards(any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/admin/cards")
                .with(csrf()))
            .andExpect(status().isOk());

        verify(cardService).getAllCards(any());
    }

    @Test
    @DisplayName("Получение пользователя по email")
    @WithMockUser(roles = "ADMIN")
    void getUserByEmailSuccess() throws Exception {
        String email = "test@example.com";
        User user = new User();
        UserDto userDto = new UserDto(
            UUID.randomUUID(),
            email,
            "Иван",
            "Иванов",
            UserRole.USER,
            LocalDateTime.now(),
            LocalDateTime.now()
        );

        when(userService.getUserByEmail(email)).thenReturn(Optional.of(user));
        when(userMapper.userToDto(user)).thenReturn(userDto);

        mockMvc.perform(get("/api/v1/admin/users/by-email")
                .with(csrf())
                .param("email", email))
            .andExpect(status().isOk())
            .andExpect(content().json(objectMapper.writeValueAsString(userDto)));

        verify(userService).getUserByEmail(email);
        verify(userMapper).userToDto(user);
    }

    @Test
    @DisplayName("Получение пользователя по email, пользователь не найден")
    @WithMockUser(roles = "ADMIN")
    void getUserByEmailNotFound() throws Exception {
        String email = "notfound@example.com";

        when(userService.getUserByEmail(email)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/admin/users/by-email")
                .with(csrf())
                .param("email", email))
            .andExpect(status().isInternalServerError()) // RuntimeException приводит к 500
            .andExpect(
                result -> assertTrue(result.getResolvedException() instanceof RuntimeException))
            .andExpect(result -> assertEquals(
                ConstantsUtil.USER_NOT_FOUND, result.getResolvedException().getMessage()));

        verify(userService).getUserByEmail(email);
    }

    @Test
    @DisplayName("Создание пользователя")
    @WithMockUser(roles = "ADMIN")
    void createUserSuccess() throws Exception {
        UserCreateDto dto = new UserCreateDto(
            "test@example.com",
            "Abcdef1!",
            "Иван",
            "Иванов",
            null);
        when(userService.createUser(any(UserCreateDto.class))).thenReturn(null);

        mockMvc.perform(post("/api/v1/admin/users")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk());

        verify(userService).createUser(any(UserCreateDto.class));
    }

    @Test
    @DisplayName("Удаление пользователя")
    @WithMockUser(roles = "ADMIN")
    void deleteUserSuccess() throws Exception {
        doNothing().when(userService).deleteUser(userId);

        mockMvc.perform(delete("/api/v1/admin/users/{userId}", userId)
                .with(csrf()))
            .andExpect(status().isOk());

        verify(userService).deleteUser(userId);
    }

    @Test
    @DisplayName("Смена пароля своим пользователем")
    @WithMockUser(username = "00000000-0000-0000-0000-000000000001", roles = "USER")
    void changePasswordSuccess() throws Exception {
        UUID currentUserId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        doNothing().when(userService).changePassword(
            currentUserId,
            "Old_password1",
            "New_password2");

        mockMvc.perform(post("/api/v1/admin/{id}/change-password", currentUserId)
                .with(csrf())
                .param("oldPassword", "Old_password1")
                .param("newPassword", "New_password2"))
            .andExpect(status().isOk());

        verify(userService).changePassword(
            currentUserId,
            "Old_password1",
            "New_password2");
    }

    @Test
    @DisplayName("Обновление пользователя")
    @WithMockUser(roles = "ADMIN")
    void updateUserSuccess() throws Exception {
        UserDto dto = new UserDto(null, null, "Иван", "Иванов", null, null, null);
        when(userService.updateUser(any(), any(UserDto.class))).thenReturn(null);

        mockMvc.perform(put("/api/v1/admin/users/{userId}", userId)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk());

        verify(userService).updateUser(any(), any(UserDto.class));
    }

}
