package ru.ignatab.bcs.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ru.ignatab.bcs.dto.BalanceResponse;
import ru.ignatab.bcs.dto.CardDto;
import ru.ignatab.bcs.dto.TransferResultDto;
import ru.ignatab.bcs.model.enums.CardStatus;
import ru.ignatab.bcs.security.JwtTokenUtil;
import ru.ignatab.bcs.service.CardService;

/**
 * Unit-тесты для {@link UserController} с использованием {@link MockMvc}.
 * <p>
 * Проверяются основные действия пользователя:
 * <ul>
 *     <li>Получение всех карт текущего пользователя</li>
 *     <li>Запрос блокировки карты текущим пользователем</li>
 *     <li>Перевод средств между своими картами</li>
 *     <li>Получение баланса конкретной карты</li>
 * </ul>
 * <p>
 * Тесты используют {@link MockBean} для {@link CardService} и {@link JwtTokenUtil}.
 * {@link JwtTokenUtil} нужен для корректной загрузки контекста.
 */
@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;


    @MockBean
    private JwtTokenUtil jwtTokenUtil;

    @MockBean
    private CardService cardService;

    private final UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private final UUID cardId = UUID.randomUUID();
    private final UUID toCardId = UUID.randomUUID();

    @Test
    @DisplayName("Получение карт текущего пользователя")
    @WithMockUser(username = "00000000-0000-0000-0000-000000000001", roles = "USER")
    void getMyCardsSuccess() throws Exception {
        Page<CardDto> page = new PageImpl<>(List.of(new CardDto()));
        when(cardService.getCardsForCurrentUser(eq(userId), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/user/cards")
                .with(csrf()))
            .andExpect(status().isOk());

        verify(cardService).getCardsForCurrentUser(eq(userId), any(Pageable.class));
    }

    @Test
    @DisplayName("Запрос блокировки карты текущим пользователем")
    @WithMockUser(username = "00000000-0000-0000-0000-000000000001", roles = "USER")
    void requestBlockCardSuccess() throws Exception {
        CardDto dto = new CardDto();
        when(cardService.requestBlockCard(userId, cardId)).thenReturn(dto);

        mockMvc.perform(post("/api/v1/user/cards/{cardId}/block", cardId)
                .with(csrf()))
            .andExpect(status().isOk());

        verify(cardService).requestBlockCard(userId, cardId);
    }

    @Test
    @DisplayName("Перевод между своими картами")
    @WithMockUser(username = "00000000-0000-0000-0000-000000000001", roles = "USER")
    void transferBetweenCardsSuccess() throws Exception {
        TransferResultDto result = new TransferResultDto(
            cardId,
            toCardId,
            BigDecimal.TEN,
            new BigDecimal("90"),
            new BigDecimal("210")
        );
        BigDecimal amount = BigDecimal.TEN;

        when(cardService.transferBetweenOwnCards(userId, cardId, toCardId, amount))
            .thenReturn(result);

        mockMvc.perform(post("/api/v1/user/cards/transfer")
                .with(csrf())
                .param("fromCardId", cardId.toString())
                .param("toCardId", toCardId.toString())
                .param("amount", amount.toString()))
            .andExpect(status().isOk());

        verify(cardService).transferBetweenOwnCards(userId, cardId, toCardId, amount);
    }

    @Test
    @DisplayName("Получение баланса карты")
    @WithMockUser(username = "00000000-0000-0000-0000-000000000001", roles = "USER")
    void getBalanceSuccess() throws Exception {
        BalanceResponse balance = new BalanceResponse(new BigDecimal("100.00"), CardStatus.ACTIVE);
        when(cardService.getBalanceWithStatus(userId, cardId)).thenReturn(balance);

        mockMvc.perform(get("/api/v1/user/cards/{cardId}/balance", cardId)
                .with(csrf()))
            .andExpect(status().isOk());

        verify(cardService).getBalanceWithStatus(userId, cardId);
    }
}

