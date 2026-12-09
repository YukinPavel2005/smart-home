package com.smarthome.exception;

// запрос неправильный по смыслу, обработчик вернёт 400
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
