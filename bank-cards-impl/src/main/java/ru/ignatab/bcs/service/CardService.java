package ru.ignatab.bcs.service;

import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.ignatab.bcs.dto.BalanceResponse;
import ru.ignatab.bcs.dto.CardDto;
import ru.ignatab.bcs.dto.TransferResultDto;

public interface CardService {

    Page<CardDto> getCardsForCurrentUser(UUID userId, Pageable pageable);

    CardDto requestBlockCard(UUID userId, UUID cardId);

    TransferResultDto transferBetweenOwnCards(UUID userId, UUID fromCardId, UUID toCardId,
        BigDecimal amount);

    BalanceResponse getBalanceWithStatus(UUID userId, UUID cardId);

    CardDto createCard(CardDto cardDto);

    void blockCard(UUID cardId);

    void activateCard(UUID cardId);

    void deleteCard(UUID cardId);

    Page<CardDto> getAllCards(Pageable pageable);

    Page<CardDto> getCardsRequestedForBlock(Pageable pageable);
}
