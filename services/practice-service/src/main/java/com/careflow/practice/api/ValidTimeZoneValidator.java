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

        try {
           return ZoneId.getAvailableZoneIds().contains(value); // Checks whether the time zone is recognized.
        } catch (DateTimeException e) { // Handles invalid time zones.
            return false;
        }
    }
}