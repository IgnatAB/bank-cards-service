package ru.ignatab.bcs.dto;

import java.math.BigDecimal;
import java.util.UUID;


/**
 * DTO для результата перевода между картами.
 * <p>
 * Содержит идентификаторы карт, сумму перевода и актуальные балансы карт после операции.
 */
public record TransferResultDto(
    UUID fromCardId,
    UUID toCardId,
    BigDecimal amount,
    BigDecimal fromCardBalance,
    BigDecimal toCardBalance
) {

}