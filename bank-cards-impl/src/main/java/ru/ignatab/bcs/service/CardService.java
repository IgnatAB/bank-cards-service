package ru.ignatab.bcs.service;

import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.ignatab.bcs.dto.BalanceResponse;
import ru.ignatab.bcs.dto.CardDto;
import ru.ignatab.bcs.dto.TransferResultDto;

/**
 * Сервис для управления банковскими картами.
 * <p>
 * Содержит бизнес-логику работы с картами, включая создание, блокировку, активацию,
 * переводы и получение балансов.
 */
public interface CardService {

    /**
     * Получение списка карт текущего пользователя с поддержкой пагинации.
     *
     * @param userId   идентификатор пользователя
     * @param pageable параметры пагинации и сортировки
     * @return страница с картами пользователя
     */
    Page<CardDto> getCardsForCurrentUser(UUID userId, Pageable pageable);

    /**
     * Отправка запроса на блокировку карты пользователем.
     *
     * @param userId идентификатор пользователя
     * @param cardId идентификатор карты
     * @return DTO карты с обновленным статусом
     */
    CardDto requestBlockCard(UUID userId, UUID cardId);

    /**
     * Перевод средств между картами одного пользователя.
     *
     * @param userId     идентификатор пользователя
     * @param fromCardId идентификатор карты-источника
     * @param toCardId   идентификатор карты-получателя
     * @param amount     сумма перевода
     * @return результат перевода (балансы карт до/после)
     */
    TransferResultDto transferBetweenOwnCards(UUID userId, UUID fromCardId, UUID toCardId,
        BigDecimal amount);

    /**
     * Получение баланса и статуса карты.
     *
     * @param userId идентификатор пользователя
     * @param cardId идентификатор карты
     * @return баланс и статус карты
     */
    BalanceResponse getBalanceWithStatus(UUID userId, UUID cardId);

    /**
     * Создание новой карты для пользователя.
     *
     * @param userId идентификатор пользователя
     * @return DTO созданной карты
     */
    CardDto createCard(UUID userId);

    /**
     * Блокировка карты администратором.
     *
     * @param cardId идентификатор карты
     */
    void blockCard(UUID cardId);

    /**
     * Активация карты администратором.
     *
     * @param cardId идентификатор карты
     */
    void activateCard(UUID cardId);

    /**
     * Удаление карты администратором.
     *
     * @param cardId идентификатор карты
     */
    void deleteCard(UUID cardId);

    /**
     * Получение списка всех карт (для администратора) с поддержкой пагинации.
     *
     * @param pageable параметры пагинации и сортировки
     * @return страница с картами
     */
    Page<CardDto> getAllCards(Pageable pageable);

    /**
     * Получение списка карт, по которым был отправлен запрос на блокировку.
     *
     * @param pageable параметры пагинации и сортировки
     * @return страница с картами в статусе {@code REQUEST_BLOCK}
     */
    Page<CardDto> getCardsRequestedForBlock(Pageable pageable);
}
