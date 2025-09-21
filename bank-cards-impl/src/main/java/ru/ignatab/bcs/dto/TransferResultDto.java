package ru.ignatab.bcs.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferResultDto(
    UUID fromCardId,
    UUID toCardId,
    BigDecimal amount,
    BigDecimal fromCardBalance,
    BigDecimal toCardBalance
) {

}