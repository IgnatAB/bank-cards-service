package ru.ignatab.bcs.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ignatab.bcs.model.entity.Card;
import ru.ignatab.bcs.model.enums.CardStatus;

/**
 * Репозиторий для работы с сущностью {@link Card}.
 * <p>
 * Предоставляет стандартные CRUD-операции через {@link JpaRepository}
 * и дополнительные методы для фильтрации по пользователю и статусу карты.
 */
public interface CardRepository extends JpaRepository<Card, UUID> {

    /**
     * Находит все карты конкретного пользователя с постраничной выдачей.
     *
     * @param userId   уникальный идентификатор пользователя
     * @param pageable объект {@link Pageable} для постраничной сортировки и лимита
     * @return страница {@link Card} пользователя
     */
    Page<Card> findAllByUserUserId(UUID userId, Pageable pageable);

    /**
     * Находит карту по её идентификатору и идентификатору пользователя.
     * Используется для безопасного доступа к конкретной карте пользователя.
     *
     * @param cardId уникальный идентификатор карты
     * @param userId уникальный идентификатор пользователя
     * @return {@link Optional} с картой, если она найдена, иначе пустой
     */
    Optional<Card> findByCardIdAndUserUserId(UUID cardId, UUID userId);

    /**
     * Находит все карты с указанным статусом с постраничной выдачей.
     *
     * @param status   статус карты {@link CardStatus}
     * @param pageable объект {@link Pageable} для постраничной сортировки и лимита
     * @return страница карт с заданным статусом
     */
    Page<Card> findAllByStatus(CardStatus status, Pageable pageable);
}
