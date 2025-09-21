package ru.ignatab.bcs.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ignatab.bcs.model.entity.Card;
import ru.ignatab.bcs.model.enums.CardStatus;

public interface CardRepository extends JpaRepository<Card, UUID> {


    Page<Card> findAllByUserUserId(UUID userId, Pageable pageable);

    Optional<Card> findByCardIdAndUserUserId(UUID cardId, UUID userId);

    Page<Card> findAllByStatus(CardStatus status, Pageable pageable);
}

