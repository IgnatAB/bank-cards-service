package ru.ignatab.bcs.service.impl;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ignatab.bcs.dto.BalanceResponse;
import ru.ignatab.bcs.dto.CardDto;
import ru.ignatab.bcs.dto.TransferResultDto;
import ru.ignatab.bcs.exception.NotFoundException;
import ru.ignatab.bcs.mapper.CardMapper;
import ru.ignatab.bcs.model.entity.Card;
import ru.ignatab.bcs.model.entity.User;
import ru.ignatab.bcs.model.enums.CardStatus;
import ru.ignatab.bcs.repository.CardRepository;
import ru.ignatab.bcs.repository.UserRepository;
import ru.ignatab.bcs.service.CardService;
import ru.ignatab.bcs.util.ConstantsUtil;

/**
 * Реализация интерфейса {@link CardService}.
 * <p>
 * Предоставляет методы для работы с банковскими картами пользователей:
 * создание, блокировка, активация, удаление, переводы между картами,
 * а также получение баланса и списка карт с поддержкой пагинации.
 * <p>
 * Использует {@link CardRepository} и {@link UserRepository} для работы с базой данных,
 * {@link CardMapper} для преобразования сущностей в DTO.
 */
@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardMapper cardMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<CardDto> getCardsForCurrentUser(UUID userId, Pageable pageable) {
        return cardRepository.findAllByUserUserId(userId, pageable)
            .map(cardMapper::toDto);
    }

    @Override
    @Transactional
    public CardDto requestBlockCard(UUID userId, UUID cardId) {
        Card card = cardRepository.findByCardIdAndUserUserId(cardId, userId)
            .orElseThrow(() -> new NotFoundException(ConstantsUtil.CARD_NOT_FOUND));

        if (card.getStatus() == CardStatus.BLOCKED
            || card.getStatus() == CardStatus.REQUEST_BLOCK) {
            throw new IllegalArgumentException(ConstantsUtil.CARD_BLOCKED_OR_REQUESTED);
        }

        card.setStatus(CardStatus.REQUEST_BLOCK);
        return cardMapper.toDto(cardRepository.save(card));
    }

    @Override
    @Transactional
    public TransferResultDto transferBetweenOwnCards(UUID userId,
        UUID fromCardId,
        UUID toCardId,
        BigDecimal amount) {
        // 1. Проверки параметров (раньше базы)
        if (fromCardId.equals(toCardId)) {
            throw new IllegalArgumentException(ConstantsUtil.SAME_CARDS_TRANSFER);
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException(ConstantsUtil.INVALID_TRANSFER_AMOUNT);
        }

        try {
            // 2. Загрузка карт
            Card fromCard = cardRepository.findByCardIdAndUserUserId(fromCardId, userId)
                .orElseThrow(() -> new NotFoundException(ConstantsUtil.CARD_NOT_FOUND));
            Card toCard = cardRepository.findByCardIdAndUserUserId(toCardId, userId)
                .orElseThrow(() -> new NotFoundException(ConstantsUtil.CARD_NOT_FOUND));

            validateCards(userId, fromCard, toCard);

            if (fromCard.getBalance().compareTo(amount) < 0) {
                throw new IllegalStateException(ConstantsUtil.INSUFFICIENT_BALANCE);
            }

            fromCard.setBalance(fromCard.getBalance().subtract(amount));
            toCard.setBalance(toCard.getBalance().add(amount));

            cardRepository.save(fromCard);
            cardRepository.save(toCard);

            return new TransferResultDto(
                fromCardId,
                toCardId,
                amount,
                fromCard.getBalance(),
                toCard.getBalance()
            );
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new IllegalStateException(ConstantsUtil.CARD_BALANCE_OPTIMISTIC_LOCK_ERROR, e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public BalanceResponse getBalanceWithStatus(UUID userId, UUID cardId) {
        Card card = cardRepository.findByCardIdAndUserUserId(cardId, userId)
            .orElseThrow(() -> new NotFoundException(ConstantsUtil.CARD_NOT_FOUND));

        return new BalanceResponse(card.getBalance(), card.getStatus());
    }

    @Override
    @Transactional
    public CardDto createCard(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException(ConstantsUtil.USER_NOT_FOUND));

        String cardNumber = generateCardNumber();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expirationDate = now.plusYears(5);

        Card card = Card.builder()
            .cardId(UUID.randomUUID())
            .cardNumber(cardNumber)
            .user(user)
            .balance(BigDecimal.ZERO)
            .status(CardStatus.ACTIVE)
            .expirationDate(expirationDate)
            .build();

        return cardMapper.toDto(cardRepository.save(card));
    }

    /**
     * Генерация случайного 16-значного номера карты
     */
    private String generateCardNumber() {
        return RandomStringUtils.randomNumeric(16);
    }

    @Override
    @Transactional
    public void blockCard(UUID cardId) {
        Card card = cardRepository.findById(cardId)
            .orElseThrow(() -> new NotFoundException(ConstantsUtil.CARD_NOT_FOUND));
        if (card.getStatus() == CardStatus.BLOCKED || card.getStatus() == CardStatus.REQUEST_BLOCK) {
            throw new IllegalArgumentException(ConstantsUtil.CARD_BLOCKED_OR_REQUESTED);
        }

        card.setStatus(CardStatus.BLOCKED);
        cardRepository.save(card);
    }

    @Override
    @Transactional
    public void activateCard(UUID cardId) {
        Card card = cardRepository.findById(cardId)
            .orElseThrow(() -> new NotFoundException(ConstantsUtil.CARD_NOT_FOUND));
        card.setStatus(CardStatus.ACTIVE);
        cardRepository.save(card);
    }

    @Override
    @Transactional
    public void deleteCard(UUID cardId) {
        if (!cardRepository.existsById(cardId)) {
            throw new NotFoundException(ConstantsUtil.CARD_NOT_FOUND);
        }
        cardRepository.deleteById(cardId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CardDto> getAllCards(Pageable pageable) {
        return cardRepository.findAll(pageable)
            .map(cardMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CardDto> getCardsRequestedForBlock(Pageable pageable) {
        return cardRepository.findAllByStatus(CardStatus.REQUEST_BLOCK, pageable)
            .map(cardMapper::toDto);
    }

    /**
     * Проверяет, что карты принадлежат пользователю и находятся в активном статусе.
     */
    private void validateCards(UUID userId, Card fromCard, Card toCard) {
        if (!fromCard.getUser().getUserId().equals(userId) ||
            !toCard.getUser().getUserId().equals(userId)) {
            throw new IllegalArgumentException(ConstantsUtil.CARD_NOT_OWNED_BY_USER);
        }

        if (fromCard.getStatus() != CardStatus.ACTIVE ||
            toCard.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalArgumentException(ConstantsUtil.CARD_BLOCKED_OR_REQUESTED);
        }
    }

}
