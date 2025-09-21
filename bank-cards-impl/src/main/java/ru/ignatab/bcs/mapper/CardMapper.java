package ru.ignatab.bcs.mapper;

import org.mapstruct.Mapper;
import ru.ignatab.bcs.dto.CardDto;
import ru.ignatab.bcs.model.entity.Card;

@Mapper(componentModel = "spring")
public interface CardMapper {

    default CardDto toDto(Card card) {
        if (card == null) {
            return null;
        }

        CardDto dto = new CardDto();
        dto.setCardId(card.getCardId());
        dto.setUserId(card.getUser() != null ? card.getUser().getUserId() : null);
        dto.setExpirationMonth(card.getExpirationMonth());
        dto.setExpirationYear(card.getExpirationYear());
        dto.setStatus(card.getStatus());
        dto.setBalance(card.getBalance());
        dto.setCardNumberMasked(CardDto.maskCard(card.getCardNumber()));

        return dto;
    }
}