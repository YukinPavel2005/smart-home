package com.smarthome.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String entity, Long id) {
        super("Не найдено: " + entity + " с id=" + id);
    }
}
