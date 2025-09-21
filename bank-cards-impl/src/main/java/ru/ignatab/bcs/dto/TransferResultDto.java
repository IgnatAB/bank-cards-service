package ru.ignatab.bcs.dto;

import java.math.BigDecimal;
import java.util.UUID;


/**
 * ДТО для создания транзакции между картами пользователя
 */

public record TransferResultDto(
    UUID fromCardId,
    UUID toCardId,
    BigDecimal amount,
    BigDecimal fromCardBalance,
    BigDecimal toCardBalance
) {

}