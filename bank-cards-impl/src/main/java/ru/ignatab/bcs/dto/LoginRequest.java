package ru.ignatab.bcs.dto;

import lombok.Builder;

/**
 * DTO для запроса аутентификации пользователя.
 * <p>
 * Содержит email и пароль для входа в систему.
 */
@Builder
public record LoginRequest(
    String email,
    String password
) {

}
