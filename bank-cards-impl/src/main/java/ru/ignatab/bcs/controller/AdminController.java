package ru.ignatab.bcs.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.ignatab.bcs.dto.CardCreateRequest;
import ru.ignatab.bcs.dto.CardDto;
import ru.ignatab.bcs.dto.UserCreateDto;
import ru.ignatab.bcs.dto.UserDto;
import ru.ignatab.bcs.mapper.UserMapper;
import ru.ignatab.bcs.model.entity.User;
import ru.ignatab.bcs.service.CardService;
import ru.ignatab.bcs.service.UserService;
import ru.ignatab.bcs.util.ConstantsUtil;

/**
 * REST-контроллер для администраторов.
 * <p>
 * Предоставляет возможность управления картами и пользователями.
 * Все методы защищены ролью ADMIN, за исключением смены пароля, доступной и пользователю.
 * <p>
 * Использует сервисы {@link CardService} и {@link UserService} для бизнес-логики,
 * а также {@link UserMapper} для конвертации сущностей пользователей в DTO.
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Validated
@Tag(name = "Admin API", description = "Контроллер для управления админом картами и пользователями")
public class AdminController {

    private final CardService cardService;
    private final UserService userService;
    private final UserMapper userMapper;

    @PostMapping("/cards")
    @Operation(summary = "Создание карты", description = "Администратор создаёт новую карту")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Карта успешно создана"),
        @ApiResponse(responseCode = "400", description = "Некорректный запрос",
            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))}),
        @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))})
    })
    public CardDto createCard(@RequestBody @Valid CardCreateRequest request) {
        return cardService.createCard(request.getUserId());
    }

    @PostMapping("/cards/{cardId}/block")
    @Operation(summary = "Блокировка карты", description = "Администратор блокирует карту")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Карта успешно заблокирована"),
        @ApiResponse(responseCode = "404", description = "Карта не найдена",
            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))})
    })
    public void blockCard(@PathVariable UUID cardId) {
        cardService.blockCard(cardId);
    }

    @GetMapping("/cards/request-block")
    @Operation(summary = "Карты с запросами на блокировку",
        description = "Администратор получает список карт со статусом REQUEST_BLOCK")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Список карт успешно получен")
    })
    public Page<CardDto> getCardsRequestedForBlock(@ParameterObject
    @PageableDefault(size = 20, sort = "createdAt", direction = Direction.ASC) Pageable pageable) {
        return cardService.getCardsRequestedForBlock(pageable);
    }

    @PostMapping("/cards/{cardId}/activate")
    @Operation(summary = "Активация карты", description = "Администратор активирует карту")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Карта успешно активирована"),
        @ApiResponse(responseCode = "404", description = "Карта не найдена",
            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))})
    })
    public void activateCard(@PathVariable UUID cardId) {
        cardService.activateCard(cardId);
    }

    @DeleteMapping("/cards/{cardId}")
    @Operation(summary = "Удаление карты", description = "Администратор удаляет карту")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Карта успешно удалена"),
        @ApiResponse(responseCode = "404", description = "Карта не найдена",
            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))})
    })
    public void deleteCard(@PathVariable UUID cardId) {
        cardService.deleteCard(cardId);
    }

    @GetMapping("/cards")
    @Operation(summary = "Список всех карт", description = "Администратор получает список всех карт")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Список карт успешно получен")
    })
    public Page<CardDto> getAllCards(@ParameterObject
    @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return cardService.getAllCards(pageable);
    }

    @PostMapping("/users")
    @Operation(summary = "Создание пользователя", description = "Администратор создаёт нового пользователя")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Пользователь успешно создан"),
        @ApiResponse(responseCode = "400", description = "Некорректные данные пользователя",
            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))}),
        @ApiResponse(responseCode = "409", description = "Пользователь с таким email уже существует",
            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))})
    })
    public User createUser(@RequestBody @Valid UserCreateDto userCreateDto) {
        return userService.createUser(userCreateDto);
    }


    @Operation(summary = "Обновить пользователя",
        description = "Администратор может изменить только имя, фамилию и роль")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Пользователь успешно обновлен"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @PutMapping("/users/{userId}")
    public User updateUser(@PathVariable UUID userId, @RequestBody @Valid UserDto dto) {
        return userService.updateUser(userId, dto);
    }

    @DeleteMapping("/users/{userId}")
    @Operation(summary = "Удаление пользователя", description = "Администратор удаляет пользователя")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Пользователь успешно удалён"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден",
            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))})
    })
    public void deleteUser(@PathVariable UUID userId) {
        userService.deleteUser(userId);
    }

    @GetMapping("/users")
    @Operation(summary = "Список пользователей", description = "Администратор получает список всех пользователей")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Список пользователей успешно получен"),
        @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))})
    })
    public Page<UserDto> getAllUsers(@ParameterObject
    @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return userService.getAllUsers(pageable);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/{id}/change-password")
    @Operation(summary = "Смена пароля", description = "Пользователь или администратор может сменить только свой пароль")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Пароль успешно изменён"),
        @ApiResponse(responseCode = "400", description = "Некорректный запрос или неверный старый пароль",
            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))}),
        @ApiResponse(responseCode = "403", description = "Доступ запрещён",
            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))}),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден",
            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))})
    })
    public void changePassword(@PathVariable UUID id,
        @RequestParam String oldPassword,
        @RequestParam String newPassword,
        Authentication authentication) {

        UUID currentUserId = UUID.fromString(authentication.getName());
        if (!currentUserId.equals(id)) {
            throw new AccessDeniedException(ConstantsUtil.ACCESS_DENIED);
        }

        userService.changePassword(id, oldPassword, newPassword);
    }

    @Operation(summary = "Получить пользователя по ID", description = "Администратор получает пользователя по UUID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Пользователь найден"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @GetMapping("/users/{userId}")
    public UserDto getUserById(@PathVariable UUID userId) {
        return userService.getUserById(userId)
            .map(userMapper::userToDto)
            .orElseThrow(() -> new RuntimeException(ConstantsUtil.USER_NOT_FOUND));
    }

    @Operation(summary = "Получить пользователя по email",
        description = "Администратор получает пользователя по указанному email")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Пользователь найден"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден",
            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))})
    })
    @GetMapping("/users/by-email")
    public UserDto getUserByEmail(@RequestParam @Email @NotBlank String email) {
        return userService.getUserByEmail(email)
            .map(userMapper::userToDto)
            .orElseThrow(() -> new RuntimeException(ConstantsUtil.USER_NOT_FOUND));
    }

}
