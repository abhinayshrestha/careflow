package com.careflow.practice.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record OnboardPracticeRequest(
        @NotBlank @Pattern(regexp = "prc_[a-z0-9]{3,28}") String id,
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Pattern(regexp = "\\d{2}-\\d{7}") String taxId,
        @NotBlank @ValidTimeZone String timeZone
) {
}
