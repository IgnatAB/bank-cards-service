package ru.ignatab.bcs.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import ru.ignatab.bcs.model.enums.UserRole;


/**
 * DTO для отображения информации о пользователе.
 * <p>
 * Содержит идентификатор, email, имя, фамилию, роль и даты создания/обновления.
 */
@Builder
public record UserDto(
    UUID userId,
    String email,
    String firstName,
    String lastName,
    UserRole role,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {

}
