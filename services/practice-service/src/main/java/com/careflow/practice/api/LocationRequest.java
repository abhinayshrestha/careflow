package com.careflow.practice.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LocationRequest(
        @NotBlank @NotNull @Size(max=100) String name,
        @NotNull @Valid AddressRequest address,
        @NotNull @NotBlank @Pattern(regexp = "\\+1\\d{10}") String phone
) {
}
