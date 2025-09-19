//package ru.ignatab.bcs.controller;
//
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import java.util.List;
//import java.util.UUID;
//import lombok.RequiredArgsConstructor;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.DeleteMapping;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import ru.ignatab.bcs.dto.CardDto;
//
//@RestController
//@RequestMapping("/api/v1/admin")
//@RequiredArgsConstructor
//@PreAuthorize("hasRole('ADMIN')")
//@Tag(name = "Admin API", description = "Контроллер для управления картами и пользователями")
//public class AdminController {
//
//    private final CardService cardService;
//    private final UserService userService;
//
//    @PostMapping("/cards")
//    @Operation(summary = "Создание карты", description = "Администратор создаёт новую карту")
//    public CardDto createCard(@RequestBody CardDto cardDto) {
//        return cardService.createCard(cardDto);
//    }
//
//    @PostMapping("/cards/{cardId}/block")
//    @Operation(summary = "Блокировка карты", description = "Администратор блокирует карту")
//    public void blockCard(@PathVariable UUID cardId) {
//        cardService.blockCard(cardId);
//    }
//
//    @PostMapping("/cards/{cardId}/activate")
//    @Operation(summary = "Активация карты", description = "Администратор активирует карту")
//    public void activateCard(@PathVariable UUID cardId) {
//        cardService.activateCard(cardId);
//    }
//
//    @DeleteMapping("/cards/{cardId}")
//    @Operation(summary = "Удаление карты", description = "Администратор удаляет карту")
//    public void deleteCard(@PathVariable UUID cardId) {
//        cardService.deleteCard(cardId);
//    }
//
//    @GetMapping("/cards")
//    @Operation(summary = "Список всех карт", description = "Администратор получает список всех карт")
//    public List<CardDto> getAllCards() {
//        return cardService.getAllCards();
//    }
//
//    // Управление пользователями
//    @PostMapping("/users")
//    @Operation(summary = "Создание пользователя", description = "Администратор создаёт нового пользователя")
//    public UserDto createUser(@RequestBody UserDto userDto) {
//        return userService.createUser(userDto);
//    }
//
//    @PostMapping("/users/{userId}/block")
//    @Operation(summary = "Блокировка пользователя", description = "Администратор блокирует пользователя")
//    public void blockUser(@PathVariable UUID userId) {
//        userService.blockUser(userId);
//    }
//
//    @DeleteMapping("/users/{userId}")
//    @Operation(summary = "Удаление пользователя", description = "Администратор удаляет пользователя")
//    public void deleteUser(@PathVariable UUID userId) {
//        userService.deleteUser(userId);
//    }
//
//    @GetMapping("/users")
//    @Operation(summary = "Список пользователей", description = "Администратор получает список всех пользователей")
//    public List<UserDto> getAllUsers() {
//        return userService.getAllUsers();
//    }
//}
