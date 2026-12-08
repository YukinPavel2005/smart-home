package com.smarthome.validation;

import com.smarthome.dto.DeviceTargetDTO;
import com.smarthome.entity.DeviceType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UniqueDeviceTypesValidatorTest {

    private final UniqueDeviceTypesValidator validator = new UniqueDeviceTypesValidator();

    @Test
    void differentTypesAreValid() {
        List<DeviceTargetDTO> targets = List.of(
                new DeviceTargetDTO(DeviceType.LIGHT, 40.0),
                new DeviceTargetDTO(DeviceType.SPEAKERS, 20.0));
        assertTrue(validator.isValid(targets, null));
    }

    @Test
    void sameTypeTwiceIsInvalid() {
        List<DeviceTargetDTO> targets = List.of(
                new DeviceTargetDTO(DeviceType.LIGHT, 40.0),
                new DeviceTargetDTO(DeviceType.LIGHT, 100.0));
        assertFalse(validator.isValid(targets, null));
    }
}
