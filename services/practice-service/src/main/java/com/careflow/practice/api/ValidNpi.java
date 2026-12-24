package com.careflow.practice.api;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidNpiValidator.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.PARAMETER})
public @interface ValidNpi {

    String message() default "Invalid NPI";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
