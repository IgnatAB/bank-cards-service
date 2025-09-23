package ru.ignatab.bcs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import ru.ignatab.bcs.dto.BalanceResponse;
import ru.ignatab.bcs.dto.CardDto;
import ru.ignatab.bcs.dto.TransferResultDto;
import ru.ignatab.bcs.exception.NotFoundException;
import ru.ignatab.bcs.mapper.CardMapper;
import ru.ignatab.bcs.mapper.CardMapperImpl;
import ru.ignatab.bcs.model.entity.Card;
import ru.ignatab.bcs.model.entity.User;
import ru.ignatab.bcs.model.enums.CardStatus;
import ru.ignatab.bcs.repository.CardRepository;
import ru.ignatab.bcs.repository.UserRepository;
import ru.ignatab.bcs.service.impl.CardServiceImpl;
import ru.ignatab.bcs.util.ConstantsUtil;

@ExtendWith(MockitoExtension.class)
@DisplayName("CardService тесты")
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private UserRepository userRepository;

    private CardMapper cardMapper = new CardMapperImpl();

    @InjectMocks
    private CardServiceImpl cardService;

    private UUID userId;
    private UUID cardId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        cardId = UUID.randomUUID();
    }

    private User buildUser(UUID userId) {
        User user = new User();
        user.setUserId(userId);
        return user;
    }

    private Card buildCard(UUID cardId, UUID ownerId, String balance, CardStatus status) {
        Card card = new Card();
        card.setCardId(cardId);
        card.setCardNumber("1234567812345678");
        card.setStatus(status);
        card.setBalance(new BigDecimal(balance));
        card.setUser(buildUser(ownerId));
        return card;
    }

    @Nested
    @DisplayName("Переводы между своими картами")
    class TransferBetweenOwnCardsTests {

        @Test
        @DisplayName("Успешный перевод изменяет баланс обеих карт")
        void transferBetweenOwnCardsSuccess() {
            UUID fromCardId = UUID.randomUUID();
            UUID toCardId = UUID.randomUUID();

            Card fromCard = buildCard(fromCardId, userId, "1000", CardStatus.ACTIVE);
            Card toCard = buildCard(toCardId, userId, "200", CardStatus.ACTIVE);

            when(cardRepository.findByCardIdAndUserUserId(fromCardId, userId))
                .thenReturn(Optional.of(fromCard));
            when(cardRepository.findByCardIdAndUserUserId(toCardId, userId))
                .thenReturn(Optional.of(toCard));

            TransferResultDto result = cardService.transferBetweenOwnCards(
                userId, fromCardId, toCardId, new BigDecimal("300"));

            assertEquals(new BigDecimal("700"), result.fromCardBalance());
            assertEquals(new BigDecimal("500"), result.toCardBalance());

            verify(cardRepository).save(fromCard);
            verify(cardRepository).save(toCard);
        }

        @Test
        @DisplayName("Перевод на ту же карту вызывает исключение")
        void transferBetweenOwnCardsSameCardThrows() {
            UUID sameCardId = UUID.randomUUID();
            Card card = buildCard(sameCardId, userId, "500", CardStatus.ACTIVE);

            when(cardRepository.findByCardIdAndUserUserId(sameCardId, userId))
                .thenReturn(Optional.of(card));

            assertThrows(IllegalArgumentException.class,
                () -> cardService.transferBetweenOwnCards(userId, sameCardId, sameCardId, BigDecimal.TEN));
        }

        @Test
        @DisplayName("Попытка перевода больше баланса вызывает исключение")
        void transferBetweenOwnCardsInsufficientBalanceThrows() {
            UUID fromCardId = UUID.randomUUID();
            UUID toCardId = UUID.randomUUID();

            Card fromCard = buildCard(fromCardId, userId, "100", CardStatus.ACTIVE);
            Card toCard = buildCard(toCardId, userId, "200", CardStatus.ACTIVE);

            when(cardRepository.findByCardIdAndUserUserId(fromCardId, userId))
                .thenReturn(Optional.of(fromCard));
            when(cardRepository.findByCardIdAndUserUserId(toCardId, userId))
                .thenReturn(Optional.of(toCard));

            IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> cardService.transferBetweenOwnCards(userId, fromCardId, toCardId, new BigDecimal("200")));

            assertEquals(ConstantsUtil.INSUFFICIENT_BALANCE, ex.getMessage());
        }

        @Test
        @DisplayName("Перевод отрицательной суммы вызывает исключение")
        void transferBetweenOwnCardsNegativeAmountThrows() {
            UUID fromCardId = UUID.randomUUID();
            UUID toCardId = UUID.randomUUID();

            Card fromCard = buildCard(fromCardId, userId, "500", CardStatus.ACTIVE);
            Card toCard = buildCard(toCardId, userId, "300", CardStatus.ACTIVE);

            when(cardRepository.findByCardIdAndUserUserId(fromCardId, userId))
                .thenReturn(Optional.of(fromCard));
            when(cardRepository.findByCardIdAndUserUserId(toCardId, userId))
                .thenReturn(Optional.of(toCard));

            IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> cardService.transferBetweenOwnCards(userId, fromCardId, toCardId, BigDecimal.valueOf(-10)));

            assertEquals(ConstantsUtil.INVALID_TRANSFER_AMOUNT, ex.getMessage());
        }

        @Test
        @DisplayName("Перевод с заблокированной карты вызывает исключение")
        void transferBetweenOwnCardsBlockedCardThrows() {
            UUID fromCardId = UUID.randomUUID();
            UUID toCardId = UUID.randomUUID();

            Card fromCard = buildCard(fromCardId, userId, "500", CardStatus.BLOCKED);
            Card toCard = buildCard(toCardId, userId, "300", CardStatus.ACTIVE);

            when(cardRepository.findByCardIdAndUserUserId(fromCardId, userId))
                .thenReturn(Optional.of(fromCard));
            when(cardRepository.findByCardIdAndUserUserId(toCardId, userId))
                .thenReturn(Optional.of(toCard));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cardService.transferBetweenOwnCards(userId, fromCardId, toCardId, BigDecimal.TEN));

            assertEquals(ConstantsUtil.CARD_BLOCKED_OR_REQUESTED, ex.getMessage());
        }
    }

    @Nested
    @DisplayName("Операции с блокировкой карт")
    class CardBlockingTests {

        @Test
        @DisplayName("Блокировка активной карты изменяет статус на BLOCKED")
        void blockCardSuccess() {
            Card card = buildCard(cardId, userId, "100", CardStatus.ACTIVE);

            when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

            cardService.blockCard(cardId);

            assertEquals(CardStatus.BLOCKED, card.getStatus());
            verify(cardRepository).save(card);
        }

        @Test
        @DisplayName("Блокировка уже заблокированной карты вызывает исключение")
        void blockCardAlreadyBlockedThrows() {
            Card card = buildCard(cardId, userId, "100", CardStatus.BLOCKED);

            when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

            IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> cardService.blockCard(cardId));

            assertEquals(ConstantsUtil.CARD_ALREADY_BLOCKED, ex.getMessage());
        }
    }

    @Test
    @DisplayName("Получение карт пользователя возвращает страницу DTO")
    void getCardsForCurrentUserReturnsPageOfDto() {
        Pageable pageable = PageRequest.of(0, 10);
        Card card = new Card();
        card.setCardId(cardId);
        Page<Card> cardsPage = new PageImpl<>(List.of(card));

        when(cardRepository.findAllByUserUserId(userId, pageable)).thenReturn(cardsPage);
        when(cardMapper.toDto(card)).thenReturn(new CardDto());

        Page<CardDto> result = cardService.getCardsForCurrentUser(userId, pageable);

        assertEquals(1, result.getContent().size());
        verify(cardRepository).findAllByUserUserId(userId, pageable);
    }

    @Test
    @DisplayName("Если у пользователя нет карт, возвращается пустая страница")
    void getCardsForCurrentUserEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Card> emptyPage = Page.empty();

        when(cardRepository.findAllByUserUserId(userId, pageable)).thenReturn(emptyPage);

        Page<CardDto> result = cardService.getCardsForCurrentUser(userId, pageable);

        assertTrue(result.getContent().isEmpty());
        verify(cardRepository).findAllByUserUserId(userId, pageable);
    }

    @Test
    @DisplayName("Если карта активна, устанавливает статус REQUEST_BLOCK и сохраняет карту")
    void requestBlockCardSetsRequestBlockStatus() {
        Card card = new Card();
        card.setCardId(cardId);
        card.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findByCardIdAndUserUserId(cardId, userId)).thenReturn(
            Optional.of(card));
        when(cardRepository.save(card)).thenReturn(card);
        when(cardMapper.toDto(card)).thenReturn(new CardDto());

        cardService.requestBlockCard(userId, cardId);

        assertEquals(CardStatus.REQUEST_BLOCK, card.getStatus());
        verify(cardRepository).save(card);
    }

    @Test
    @DisplayName("Попытка заблокировать уже заблокированную карту вызывает исключение")
    void requestBlockCardAlreadyBlockedThrows() {
        Card card = new Card();
        card.setStatus(CardStatus.BLOCKED);

        when(cardRepository.findByCardIdAndUserUserId(cardId, userId)).thenReturn(
            Optional.of(card));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> cardService.requestBlockCard(userId, cardId));

        assertEquals(ConstantsUtil.CARD_BLOCKED_OR_REQUESTED, ex.getMessage());
    }

    @Test
    @DisplayName("Перевод между своими картами изменяет баланс")
    void transferBetweenOwnCardsSuccess() {
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();

        Card fromCard = buildCard(fromCardId, userId, "1000");
        Card toCard = buildCard(toCardId, userId, "200");

        when(cardRepository.findByCardIdAndUserUserId(fromCardId, userId)).thenReturn(
            Optional.of(fromCard));
        when(cardRepository.findByCardIdAndUserUserId(toCardId, userId)).thenReturn(
            Optional.of(toCard));

        cardService.transferBetweenOwnCards(userId, fromCardId, toCardId, new BigDecimal("300"));

        assertEquals(new BigDecimal("700"), fromCard.getBalance());
        assertEquals(new BigDecimal("500"), toCard.getBalance());

        verify(cardRepository).save(fromCard);
        verify(cardRepository).save(toCard);
    }

    @Test
    @DisplayName("Попытка перевода больше баланса вызывает исключение")
    void transferBetweenOwnCardsInsufficientBalanceThrows() {
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();
        BigDecimal transferAmount = new BigDecimal("200");

        User user = new User();
        user.setUserId(userId);

        Card fromCard = new Card();
        fromCard.setCardId(fromCardId);
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setBalance(new BigDecimal("100"));
        fromCard.setUser(user);

        Card toCard = new Card();
        toCard.setCardId(toCardId);
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setBalance(new BigDecimal("200"));
        toCard.setUser(user);

        when(cardRepository.findByCardIdAndUserUserId(fromCardId, userId)).thenReturn(
            Optional.of(fromCard));
        when(cardRepository.findByCardIdAndUserUserId(toCardId, userId)).thenReturn(
            Optional.of(toCard));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
            () -> cardService.transferBetweenOwnCards(userId, fromCardId, toCardId,
                transferAmount));

        assertEquals(ConstantsUtil.INSUFFICIENT_BALANCE, ex.getMessage());
    }

    @Test
    @DisplayName("Получение баланса возвращает баланс и статус карты")
    void getBalanceWithStatusSuccess() {
        Card card = new Card();
        card.setCardId(cardId);
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(new BigDecimal("500"));

        when(cardRepository.findByCardIdAndUserUserId(cardId, userId)).thenReturn(
            Optional.of(card));

        BalanceResponse response = cardService.getBalanceWithStatus(userId, cardId);

        assertEquals(new BigDecimal("500"), response.balance());
        assertEquals(CardStatus.ACTIVE, response.status());
    }

    @Test
    @DisplayName("Попытка получить баланс несуществующей карты вызывает исключение")
    void getBalanceWithStatusCardNotFoundThrows() {
        when(cardRepository.findByCardIdAndUserUserId(cardId, userId)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
            () -> cardService.getBalanceWithStatus(userId, cardId));

        assertEquals(ConstantsUtil.CARD_NOT_FOUND, ex.getMessage());
    }

    @Test
    @DisplayName("Создание карты для существующего пользователя")
    void createCardSuccess() {
        User user = new User();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        Card card = new Card();
        when(cardRepository.save(any(Card.class))).thenReturn(card);
        when(cardMapper.toDto(card)).thenReturn(new CardDto());

        CardDto dto = cardService.createCard(userId);

        assertNotNull(dto);
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    @DisplayName("Создание карты для несуществующего пользователя вызывает исключение")
    void createCardUserNotFoundThrows() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
            () -> cardService.createCard(userId));

        assertEquals(ConstantsUtil.USER_NOT_FOUND, ex.getMessage());
    }

    @Test
    @DisplayName("Блокировка существующей карты изменяет статус на BLOCKED")
    void blockCardSuccess() {
        Card card = new Card();
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        cardService.blockCard(cardId);

        assertEquals(CardStatus.BLOCKED, card.getStatus());
        verify(cardRepository).save(card);
    }

    @Test
    @DisplayName("Блокировка несуществующей карты вызывает исключение")
    void blockCardNotFoundThrows() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
            () -> cardService.blockCard(cardId));

        assertEquals(ConstantsUtil.CARD_NOT_FOUND, ex.getMessage());
    }

    @Test
    @DisplayName("Активация существующей карты изменяет статус на ACTIVE")
    void activateCardSuccess() {
        Card card = new Card();
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(card));

        cardService.activateCard(cardId);

        assertEquals(CardStatus.ACTIVE, card.getStatus());
        verify(cardRepository).save(card);
    }

    @Test
    @DisplayName("Активация несуществующей карты вызывает исключение")
    void activateCardNotFoundThrows() {
        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
            () -> cardService.activateCard(cardId));

        assertEquals(ConstantsUtil.CARD_NOT_FOUND, ex.getMessage());
    }

    @Test
    @DisplayName("Перевод на ту же карту вызывает исключение")
    void transferBetweenOwnCardsSameCardThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> cardService.transferBetweenOwnCards(userId, cardId, cardId, BigDecimal.TEN));
    }

    @Test
    @DisplayName("Перевод отрицательной суммы вызывает исключение")
    void transferBetweenOwnCardsNegativeAmountThrows() {
        assertThrows(IllegalStateException.class,
            () -> cardService.transferBetweenOwnCards(userId, cardId, UUID.randomUUID(),
                BigDecimal.valueOf(-10)));
    }

    @Test
    @DisplayName("Перевод с заблокированной карты вызывает исключение")
    void transferBetweenOwnCardsBlockedCardThrows() {
        UUID fromCardId = cardId;
        UUID toCardId = UUID.randomUUID();
        BigDecimal transferAmount = BigDecimal.TEN;

        User user = buildUser(userId);

        Card fromCard = new Card();
        fromCard.setCardId(fromCardId);
        fromCard.setStatus(CardStatus.BLOCKED);
        fromCard.setBalance(new BigDecimal("500"));
        fromCard.setUser(user);

        Card toCard = new Card();
        toCard.setCardId(toCardId);
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setBalance(new BigDecimal("500"));
        toCard.setUser(user);

        when(cardRepository.findByCardIdAndUserUserId(fromCardId, userId)).thenReturn(
            Optional.of(fromCard));
        when(cardRepository.findByCardIdAndUserUserId(toCardId, userId)).thenReturn(
            Optional.of(toCard));

        assertThrows(IllegalArgumentException.class,
            () -> cardService.transferBetweenOwnCards(userId, fromCardId, toCardId,
                transferAmount));
    }


    @Test
    @DisplayName("Удаление несуществующей карты вызывает исключение")
    void deleteCardNotFoundThrows() {
        when(cardRepository.existsById(cardId)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> cardService.deleteCard(cardId));
    }

    @Test
    @DisplayName("Создание карты генерирует номер из 16 цифр")
    void createCardGenerates16DigitNumber() {
        User user = new User();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cardRepository.save(any(Card.class))).thenAnswer(
            invocation -> invocation.getArgument(0));
        when(cardMapper.toDto(any(Card.class))).thenAnswer(invocation -> {
            Card card = invocation.getArgument(0);
            CardDto dto = new CardDto();
            dto.setCardNumberMasked(card.getCardNumber());
            return dto;
        });

        CardDto dto = cardService.createCard(userId);

        assertNotNull(dto.getCardNumberMasked());
        assertEquals(16, dto.getCardNumberMasked().length());
    }

    @Test
    @DisplayName("Оптимистическая блокировка вызывает IllegalStateException")
    void transferBetweenOwnCardsOptimisticLockThrows() {
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();

        User user = buildUser(userId);

        Card fromCard = new Card();
        fromCard.setCardId(fromCardId);
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setBalance(new BigDecimal("500"));
        fromCard.setUser(user);

        Card toCard = new Card();
        toCard.setCardId(toCardId);
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setBalance(new BigDecimal("200"));
        toCard.setUser(user);

        when(cardRepository.findByCardIdAndUserUserId(fromCardId, userId)).thenReturn(
            Optional.of(fromCard));
        when(cardRepository.findByCardIdAndUserUserId(toCardId, userId)).thenReturn(
            Optional.of(toCard));
        doThrow(new ObjectOptimisticLockingFailureException(Card.class, fromCardId))
            .when(cardRepository).save(fromCard);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
            () -> cardService.transferBetweenOwnCards(userId, fromCardId, toCardId,
                BigDecimal.valueOf(100)));

        assertEquals(ConstantsUtil.CARD_BALANCE_OPTIMISTIC_LOCK_ERROR, ex.getMessage());
    }

}