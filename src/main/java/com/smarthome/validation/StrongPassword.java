package com.smarthome.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// пароль от 8 символов, обязательно буквы и цифры
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = StrongPasswordValidator.class)
public @interface StrongPassword {

    String message() default "Пароль должен быть не короче 8 символов и содержать буквы и цифры";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
