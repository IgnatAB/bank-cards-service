package ru.ignatab.bcs.dto;

import java.math.BigDecimal;
import ru.ignatab.bcs.model.enums.CardStatus;


/**
 * DTO для ответа с балансом карты.
 * <p>
 * Содержит текущий баланс и статус карты.
 */
public record BalanceResponse(
    BigDecimal balance,
    CardStatus status
) {

}
