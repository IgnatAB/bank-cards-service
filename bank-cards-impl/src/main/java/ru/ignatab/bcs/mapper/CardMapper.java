package ru.ignatab.bcs.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.ignatab.bcs.dto.CardDto;
import ru.ignatab.bcs.model.entity.Card;

/**
 * Маппер для преобразования сущности {@link Card} в DTO {@link CardDto}.
 * <p>
 * Используется для вывода информации о карте пользователю или администратору.
 * Маскирует номер карты с помощью {@link CardDto#maskCard(String)}.
 */
@Mapper(componentModel = "spring")
public interface CardMapper {

    @Mapping(target = "cardNumberMasked", expression = "java(CardDto.maskCard(card.getCardNumber()))")
    CardDto toDto(Card card);
}
