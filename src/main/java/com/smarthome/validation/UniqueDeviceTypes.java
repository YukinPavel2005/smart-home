package com.smarthome.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// в настройках режима один тип устройства можно указать только один раз
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueDeviceTypesValidator.class)
public @interface UniqueDeviceTypes {

    String message() default "Тип устройства в настройках режима не должен повторяться";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
