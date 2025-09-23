package ru.ignatab.bcs.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.ignatab.bcs.model.enums.UserRole;
import ru.ignatab.bcs.util.ConstantsUtil;


/**
 * DTO для создания нового пользователя.
 * <p>
 * Содержит email, пароль, имя, фамилию и роль пользователя. Поля валидируются аннотациями
 * {@link NotBlank}, {@link Email} и {@link Pattern}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCreateDto {

    @Schema(description = "Почта", type = "string", format = "email",
        maxLength = 128, minLength = 5)
    @NotBlank(message = "Почта не может быть пустой")
    @Email(regexp = ConstantsUtil.EMAIL_PATTERN, message = "Неверный формат email")
    private String email;

    @Schema(description = "Пароль",
        type = "string",
        minLength = 8,
        maxLength = 50)
    @NotBlank(message = "Пароль не может быть пустым")
    @Pattern(regexp = ConstantsUtil.PASSWORD_PATTERN, message = ConstantsUtil.PASSWORD_NOT_VALID)
    private String password;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    private UserRole role;
}
