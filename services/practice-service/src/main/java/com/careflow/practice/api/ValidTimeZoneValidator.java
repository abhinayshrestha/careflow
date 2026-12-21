package com.careflow.practice.api;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.DateTimeException;
import java.time.ZoneId;

public class ValidTimeZoneValidator
        implements ConstraintValidator<ValidTimeZone, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {

        if (value == null) { // Let @NotBlank handle missing values.
            return true;
        }
        return ZoneId.getAvailableZoneIds().contains(value); // Checks whether the time zone is recognized.

    }
}