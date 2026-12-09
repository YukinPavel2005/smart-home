package com.smarthome.exception;

// не получилось войти или токен недействителен, обработчик вернёт 401
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
