package com.careflow.practice.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

public record AssignLocationsRequest(
        @NotNull @Size(max = 50) Set<@NotNull UUID> locationIds
) {
}
