package com.smarthome.exception;

// такая запись уже есть (логин, тип режима), обработчик вернёт 409
public class AlreadyExistsException extends RuntimeException {

    public AlreadyExistsException(String message) {
        super(message);
    }
}
