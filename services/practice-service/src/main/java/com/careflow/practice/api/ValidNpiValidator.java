package com.careflow.practice.api;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidNpiValidator implements ConstraintValidator<ValidNpi, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {

        if (value == null) { // Lets @NotBlank handle missing values.
            return true;
        }

        if (value.length() != 10) { // NPI must contain exactly 10 digits.
            return false;
        }

        int total = 24; // Fixed contribution of the 80840 prefix.

        for (int i = 0; i < 9; i++) {

            int digit = value.charAt(i) - '0'; // Converts character to integer.

            if (digit < 0 || digit > 9) { // Rejects non-numeric characters.
                return false;
            }

            if (i % 2 == 0) { // Doubles digits at even indexes.
                digit *= 2;

                if (digit > 9) {
                    digit -= 9; // Reduces doubled values above 9.
                }
            }

            total += digit; // Adds the digit to the total.
        }

        int lastDigit = value.charAt(9) - '0'; // Retrieves the supplied check digit.

        int checkDigit = (10 - total % 10) % 10; // Calculates the expected check digit.

        return checkDigit == lastDigit; // Validates the NPI.
    }
}
