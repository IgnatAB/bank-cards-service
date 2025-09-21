package ru.ignatab.bcs.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.ignatab.bcs.model.enums.CardStatus;

/**
 * Просмотр карт админом, маскированные данные
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardDto {

    private UUID cardId;
    private String cardNumberMasked;
    private UUID userId;
    private LocalDateTime expirationDate;
    private CardStatus status;
    private BigDecimal balance;

    public static String maskCard(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        return cardNumber.replaceAll("\\d(?=\\d{4})", "*");
    }
}
