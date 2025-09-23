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
 * DTO для отображения информации о банковской карте.
 * <p>
 * Используется при просмотре карт админом или пользователем. Содержит маскированный номер карты,
 * идентификатор владельца, статус, баланс и дату окончания действия.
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

    /**
     * Маскирует номер карты, оставляя видимыми только последние 4 цифры. Например, **** **** ****
     * 1234
     *
     * @param cardNumber исходный номер карты
     * @return маскированный номер карты
     */
    public static String maskCard(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        return cardNumber.replaceAll("\\d(?=\\d{4})", "*");
    }
}
