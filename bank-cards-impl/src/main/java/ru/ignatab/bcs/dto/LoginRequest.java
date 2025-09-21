package ru.ignatab.bcs.dto;

import lombok.Builder;

/**
 * DTO для логина
 */
@Builder
public record LoginRequest(
    String email,
    String password
) {

}
