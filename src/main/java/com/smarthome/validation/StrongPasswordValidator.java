package com.smarthome.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

// проверка для @StrongPassword: от 8 символов, есть хотя бы одна буква и одна цифра
public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // null проверяет @NotBlank там, где пароль обязателен
        if (value == null) {
            return true;
        }
        if (value.length() < 8) {
            return false;
        }
        boolean hasLetter = value.chars().anyMatch(Character::isLetter);
        boolean hasDigit = value.chars().anyMatch(Character::isDigit);
        return hasLetter && hasDigit;
    }
}
