package com.careflow.patient.api;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record EndCoverageRequest(@NotNull LocalDate effectiveTo) {
}