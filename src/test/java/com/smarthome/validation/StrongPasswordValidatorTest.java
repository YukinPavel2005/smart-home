package com.smarthome.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrongPasswordValidatorTest {

    private final StrongPasswordValidator validator = new StrongPasswordValidator();

    @Test
    void acceptsLettersAndDigits() {
        assertTrue(validator.isValid("admin123", null));
        assertTrue(validator.isValid("Пароль2024", null));
    }

    @Test
    void rejectsShortPassword() {
        assertFalse(validator.isValid("abc12", null));
    }

    @Test
    void rejectsOnlyDigitsOrOnlyLetters() {
        assertFalse(validator.isValid("12345678", null));
        assertFalse(validator.isValid("password", null));
    }

    @Test
    void nullIsCheckedByOtherAnnotation() {
        assertTrue(validator.isValid(null, null));
    }
}
