package com.careflow.practice.api;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidTimeZoneValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTimeZone {
    String message() default "Invalid time zone";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
