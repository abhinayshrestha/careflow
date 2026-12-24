package com.careflow.practice.api;

import com.careflow.practice.domain.ProviderType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterProviderRequest(
        @NotBlank @ValidNpi String npi,
        @NotBlank @Size(max = 60) String firstName,
        @NotBlank @Size(max = 60) String lastName,
        @NotNull ProviderType type,
        @NotBlank @Pattern(regexp = "[0-9]{3}[0-9A-Z]{6}X") String taxonomyCode,
        @NotBlank @Size(max = 30) String licenseNumber,
        @NotBlank @Pattern(regexp = "[A-Z]{2}") String licenseState
) {
}
