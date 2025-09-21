package ru.ignatab.bcs.dto;

import java.math.BigDecimal;
import ru.ignatab.bcs.model.enums.CardStatus;

public record BalanceResponse(
    BigDecimal balance,
    CardStatus status
) {

}
