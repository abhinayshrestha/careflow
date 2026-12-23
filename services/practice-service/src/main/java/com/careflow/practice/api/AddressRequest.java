package com.careflow.practice.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequest(
        @NotBlank @Size(max = 100) String address_line1,
        @Size(max = 100) String address_line2,
        @NotBlank @Size(max=60) String city,
        @NotBlank @Pattern( regexp = "[A-Z]{2}") String state,
        @NotBlank @Pattern( regexp = "\\d{5}(-\\d{4})?") String zip
) {
}
