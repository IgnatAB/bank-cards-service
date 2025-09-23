package ru.ignatab.bcs.util;

import lombok.experimental.UtilityClass;


/**
 * Утильный класс для хранения констант приложения.
 * <p>
 * Содержит сообщения об ошибках, регулярные выражения для валидации
 * пароля и email, а также другие статические значения, используемые
 * в бизнес-логике и валидации данных.
 */
@UtilityClass
public class ConstantsUtil {
    public static final String USER_EXIST = "Пользователь с таким email уже существует";
    public static final String PASSWORD_PATTERN = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[_@$!%*?&().^])[A-Za-z\\d_@$!%*?&().^]{8,50}$";
    public static final String PASSWORD_NOT_VALID = "Пароль должен быть длиной от 8 до 50 символов,"
                                              + " содержать минимум одну заглавную букву,"
                                              + " одну строчную букву, одну цифру и"
                                              + " один спецсимвол (_@$!%*?&().^)";
    public static final String EMAIL_PATTERN = "^[A-Za-z0-9._%+-]+@(?:(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)\\.)+[A-Za-z]{2,63}$";
    public static final String EMAIL_IS_EMPTY = "Поле email не может быть пустым";
    public static final String USER_NOT_FOUND = "Пользователь не найден";
    public static final String WRONG_OLD_PASSWORD = "Неверный старый пароль";
    public static final String ACCESS_DENIED = "Можно менять только свой пароль";
    public static final String CARD_NOT_FOUND = "Карта не найдена";
    public static final String CARD_ALREADY_BLOCKED = "Карта уже заблокирована";
    public static final String SAME_CARDS_TRANSFER = "Транзакция на ту же карту невозможна";
    public static final String INSUFFICIENT_BALANCE = "Недостаточный баланс";
    public static final String CARD_BLOCKED_OR_REQUESTED = "Карта заблокирована или находится в процессе блокировки";
    public static final String CARD_NOT_OWNED_BY_USER = "Одна из карт не принадлежит клиенту";
    public static final String INVALID_TRANSFER_AMOUNT = "сумма перевода должна быть положительной";
    public static final String CARD_BALANCE_OPTIMISTIC_LOCK_ERROR = "Баланс карты был изменён другим процессом, попробуйте снова";
}
