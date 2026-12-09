package com.smarthome.exception;

// своё исключение: не нашли запись по id, обработчик вернёт 404
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String entity, Long id) {
        super("Не найдено: " + entity + " с id=" + id);
    }
}
