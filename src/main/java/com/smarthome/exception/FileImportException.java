package com.smarthome.exception;

// ошибка при чтении yaml-файла с режимами, обработчик вернёт 400
public class FileImportException extends RuntimeException {

    public FileImportException(String message) {
        super(message);
    }

    public FileImportException(String message, Throwable cause) {
        super(message, cause);
    }
}
