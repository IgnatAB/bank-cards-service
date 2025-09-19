package ru.ignatab.bcs.repository;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ignatab.bcs.model.entity.Card;
import ru.ignatab.bcs.model.entity.User;

public interface CardRepository extends JpaRepository<Card, UUID> {

    List<Card> findAllByUser(User user, Pageable pageable);

    Optional<Card> findByCardNumberAndUser(String cardNumber, User user);
}
