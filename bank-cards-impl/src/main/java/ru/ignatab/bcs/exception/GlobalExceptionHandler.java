package ru.ignatab.bcs.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;


/**
 * Глобальный обработчик исключений для REST-контроллеров.
 * <p>
 * Перехватывает различные типы исключений, логирует их и возвращает
 * клиенту структурированный JSON с сообщением об ошибке.
 * <p>
 * Включает обработку:
 * <ul>
 *     <li>Общие исключения {@link Exception}</li>
 *     <li>Ошибки аутентификации {@link BadCredentialsException}</li>
 *     <li>Истёкшие или некорректные JWT токены {@link ExpiredJwtException}, {@link JwtException}</li>
 *     <li>Некорректные аргументы методов {@link IllegalArgumentException}</li>
 *     <li>Ошибки валидации полей {@link MethodArgumentNotValidException}</li>
 *     <li>Бизнес-исключения {@link ApplicationException}</li>
 * </ul>
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Обработка всех непойманных исключений.
     *
     * @param ex исключение
     * @return карта с ключом "error" и сообщением "Внутренняя ошибка сервера"
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> handleAllExceptions(Exception ex) {
        log.error("Внутренняя ошибка сервера: {}", ex.getMessage(), ex);
        return Map.of("error", "Внутренняя ошибка сервера");
    }

    /**
     * Обработка ошибки неверных учетных данных.
     *
     * @param ex исключение {@link BadCredentialsException}
     * @return карта с ключом "error" и сообщением о неверном логине или пароле
     */
    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> handleBadCredentials(BadCredentialsException ex) {
        log.warn("Попытка входа с неверными данными: {}", ex.getMessage());
        return Map.of("error", "Неверный логин или пароль");
    }

    /**
     * Обработка истекшего JWT токена.
     *
     * @param ex исключение {@link ExpiredJwtException}
     * @return карта с ключом "error" и сообщением "JWT токен истёк"
     */
    @ExceptionHandler(ExpiredJwtException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> handleExpiredJwt(ExpiredJwtException ex) {
        log.warn("Истёк JWT токен: {}", ex.getMessage());
        return Map.of("error", "JWT токен истёк");
    }

    /**
     * Обработка некорректного JWT токена.
     *
     * @param ex исключение {@link JwtException}
     * @return карта с ключом "error" и сообщением о некорректном токене
     */
    @ExceptionHandler(JwtException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> handleJwtException(JwtException ex) {
        log.warn("Некорректный JWT токен: {}", ex.getMessage());
        return Map.of("error", "Некорректный JWT токен");
    }

    /**
     * Обработка некорректных аргументов методов.
     *
     * @param ex исключение {@link IllegalArgumentException}
     * @return карта с ключом "error" и сообщением исключения
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("Некорректный аргумент: {}", ex.getMessage());
        return Map.of("error", ex.getMessage());
    }


    /**
     * Обработка ошибок валидации полей DTO.
     *
     * @param ex исключение {@link MethodArgumentNotValidException}
     * @return карта, где ключ — имя поля, а значение — сообщение об ошибке
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = Optional.of(ex.getBindingResult())
            .map(BindingResult::getFieldErrors)
            .stream()
            .flatMap(List::stream)
            .collect(Collectors.toUnmodifiableMap(
                FieldError::getField,
                fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "Неверное значение",
                (existing, replacement) -> existing
            ));

        errors.forEach(
            (field, message) -> log.warn("Ошибка валидации поля '{}': {}", field, message));

        return errors;
    }

    /**
     * Обработка бизнес-исключений {@link ApplicationException}.
     *
     * @param ex      бизнес-исключение
     * @param request объект запроса {@link HttpServletRequest}
     * @return ResponseEntity с картой {"error": сообщение} и статусом из исключения
     */
    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<Map<String, String>> handleApplicationException(
        ApplicationException ex,
        HttpServletRequest request
    ) {
        log.warn("Бизнес-ошибка ({}): {} для запроса {}", ex.getStatus(), ex.getMessage(),
            request.getRequestURI());
        Map<String, String> response = Map.of("error", ex.getMessage());
        return new ResponseEntity<>(response, ex.getStatus());
    }

    /**
     * Обработка ошибки конкурентного изменения данных (optimistic lock).
     * <p>
     * Возникает, если версия сущности изменилась другим процессом в момент сохранения.
     *
     * @param ex исключение {@link ObjectOptimisticLockingFailureException}
     * @return карта с ключом "error" и сообщением о конфликте версий
     */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleOptimisticLock(ObjectOptimisticLockingFailureException ex) {
        log.warn("Конфликт версий при обновлении сущности: {}", ex.getMessage());
        return Map.of("error", "Баланс карты был изменён другим процессом, попробуйте снова");
    }

    /**
     * Обработка ошибок не консистентного состояния приложения.
     * <p>
     * Используется для сигнализации о логических ошибках бизнес-процессов.
     *
     * @param ex исключение {@link IllegalStateException}
     * @return карта с ключом "error" и сообщением исключения
     */
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleIllegalState(IllegalStateException ex) {
        log.warn("Ошибка бизнес-логики: {}", ex.getMessage());
        return Map.of("error", ex.getMessage());
    }
}