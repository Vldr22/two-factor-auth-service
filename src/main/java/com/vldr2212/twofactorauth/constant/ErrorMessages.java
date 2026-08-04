package com.vldr2212.twofactorauth.constant;

import lombok.experimental.UtilityClass;

/**
 * Текст сообщений об ошибках, возвращаемый в HttpProblem
 */
@UtilityClass
public class ErrorMessages {

    public final String CODE_EXPIRED = "Срок действия кода истек";
    public final String CODE_ALREADY_USED = "Код уже был использован для входа";
    public final String MAX_ATTEMPTS_EXCEEDED = "Превышено количество попыток ввести код";
    public final String AUTHENTICATION_FAILED = "Ошибка аутентификации";
    public final String INCORRECT_IDENTIFIER = "Некорректный идентификатор;";
    public final String UNEXPECTED_SERVER = "Произошла непредвиденная ошибка";
    public final String METHOD_NOT_ALLOWED = "Метод не поддерживается для данного ресурса";
}