package ru.ignatab.bcs.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Статусы банковской карты.
 */
@Getter
@AllArgsConstructor
public enum CardStatus {
    ACTIVE("Карта активна"),
    BLOCKED("Карта заблокирована"),
    EXPIRED("У карты истек срок действия"),
    REQUEST_BLOCK("Запрос блокировки пользователем");

    private final String description;
}
