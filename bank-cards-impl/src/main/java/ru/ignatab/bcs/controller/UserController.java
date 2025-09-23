package ru.ignatab.bcs.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.ignatab.bcs.dto.BalanceResponse;
import ru.ignatab.bcs.dto.CardDto;
import ru.ignatab.bcs.dto.TransferResultDto;
import ru.ignatab.bcs.service.CardService;

/**
 * REST-контроллер для операций пользователя.
 * <p>
 * Позволяет пользователю просматривать свои карты, запрашивать блокировку, переводить средства
 * между своими картами и получать информацию о балансе. Все методы доступны пользователю с ролью
 * USER.
 * <p>
 * Использует сервис {@link CardService} для работы с картами.
 */
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER')")
@Validated
@Tag(name = "User API", description = "Контроллер для операций пользователя")
public class UserController {

    private final CardService cardService;

    @GetMapping("/cards")
    @Operation(summary = "Просмотр своих карт", description = "Получение всех карт текущего пользователя с пагинацией")
    public Page<CardDto> getMyCards(@ParameterObject
        @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
        Authentication authentication) {
        UUID currentUserId = UUID.fromString(authentication.getName());
        return cardService.getCardsForCurrentUser(currentUserId, pageable);
    }

    @PostMapping("/cards/{cardId}/block")
    @Operation(summary = "Запрос блокировки карты",
        description = "Пользователь запрашивает блокировку своей карты")
    public CardDto requestBlockCard(@PathVariable UUID cardId, Authentication authentication) {
        UUID currentUserId = UUID.fromString(authentication.getName());
        return cardService.requestBlockCard(currentUserId, cardId);
    }

    @PostMapping("/cards/transfer")
    @Operation(summary = "Перевод между своими картами",
        description = "Пользователь переводит деньги между своими картами")
    public TransferResultDto transferBetweenCards(@RequestParam UUID fromCardId,
        @RequestParam UUID toCardId,
        @RequestParam BigDecimal amount,
        Authentication authentication) {
        UUID currentUserId = UUID.fromString(authentication.getName());
        return cardService.transferBetweenOwnCards(currentUserId, fromCardId, toCardId, amount);
    }

    @GetMapping("/cards/{cardId}/balance")
    @Operation(summary = "Просмотр баланса карты", description = "Получение текущего баланса и статуса карты пользователя")
    public BalanceResponse getBalance(@PathVariable UUID cardId, Authentication authentication) {
        UUID currentUserId = UUID.fromString(authentication.getName());
        return cardService.getBalanceWithStatus(currentUserId, cardId);
    }
}