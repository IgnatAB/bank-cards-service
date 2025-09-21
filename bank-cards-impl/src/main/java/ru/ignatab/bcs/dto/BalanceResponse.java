package ru.ignatab.bcs.dto;

import java.math.BigDecimal;
import ru.ignatab.bcs.model.enums.CardStatus;


/**
 * ДТО для просмотра баланса карты
 */

public record BalanceResponse(
    BigDecimal balance,
    CardStatus status
) {

}
