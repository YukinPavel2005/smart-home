package com.smarthome.validation;

import com.smarthome.dto.DeviceTargetDTO;
import com.smarthome.entity.DeviceType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// проверка для @UniqueDeviceTypes: складываем типы в Set, если тип уже был, значит повтор
public class UniqueDeviceTypesValidator implements ConstraintValidator<UniqueDeviceTypes, List<DeviceTargetDTO>> {

    @Override
    public boolean isValid(List<DeviceTargetDTO> value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        Set<DeviceType> types = new HashSet<>();
        for (DeviceTargetDTO target : value) {
            if (target != null && target.getDeviceType() != null && !types.add(target.getDeviceType())) {
                return false;
            }
        }
        return true;
    }
}
