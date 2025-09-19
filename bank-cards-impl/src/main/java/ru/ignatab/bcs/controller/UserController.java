//package ru.ignatab.bcs.controller;
//
//
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.media.Content;
//import io.swagger.v3.oas.annotations.media.Schema;
//import io.swagger.v3.oas.annotations.responses.ApiResponse;
//import io.swagger.v3.oas.annotations.responses.ApiResponses;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import java.math.BigDecimal;
//import java.util.UUID;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.ErrorResponse;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//import ru.ignatab.bcs.dto.CardDto;
//
//@RestController
//@RequestMapping("/api/v1/user")
//@RequiredArgsConstructor
//@PreAuthorize("hasRole('USER')")
//@Tag(name = "User API", description = "Контроллер для операций пользователя")
//public class UserController {
//
//    private final CardService cardService;
//
//    @GetMapping("/cards")
//    @Operation(summary = "Просмотр своих карт", description = "Получение всех карт текущего пользователя с пагинацией")
//    @ApiResponses(value = {
//        @ApiResponse(responseCode = "200", description = "Список карт успешно получен"),
//        @ApiResponse(responseCode = "400", description = "Некорректный запрос",
//            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))}),
//        @ApiResponse(responseCode = "404", description = "Карты не найдены",
//            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))}),
//        @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
//            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))}),
//        @ApiResponse(responseCode = "503", description = "Сервер недоступен",
//            content = {@Content(schema = @Schema(implementation = ErrorResponse.class))})
//    })
//    public Page<CardDto> getMyCards(Pageable pageable) {
//        return cardService.getCardsForCurrentUser(pageable);
//    }
//
//    @PostMapping("/cards/{cardId}/block")
//    @Operation(summary = "Запрос блокировки карты",
//        description = "Пользователь запрашивает блокировку своей карты")
//    public void requestBlockCard(@PathVariable UUID cardId) {
//        cardService.requestBlockCard(cardId);
//    }
//
//    @PostMapping("/cards/transfer")
//    @Operation(summary = "Перевод между своими картами",
//        description = "Пользователь переводит деньги между своими картами")
//    public void transferBetweenCards(@RequestParam UUID fromCardId,
//        @RequestParam UUID toCardId,
//        @RequestParam BigDecimal amount) {
//        cardService.transferBetweenOwnCards(fromCardId, toCardId, amount);
//    }
//
//    @GetMapping("/cards/{cardId}/balance")
//    @Operation(summary = "Просмотр баланса карты", description = "Получение текущего баланса выбранной карты пользователя")
//    public BigDecimal getBalance(@PathVariable UUID cardId) {
//        return cardService.getBalance(cardId);
//    }
//}