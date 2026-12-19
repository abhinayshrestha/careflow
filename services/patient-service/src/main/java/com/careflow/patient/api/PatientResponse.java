package com.careflow.patient.api;

import com.careflow.patient.domain.Patient;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PatientResponse(UUID id, String firstName, String lastName, LocalDate dateOfBirth,
                              Instant createdAt, List<CoverageResponse> coverages) {

    public static PatientResponse from(Patient patient) {
        return new PatientResponse(patient.getId(), patient.getFirstName(), patient.getLastName(),
                patient.getDateOfBirth(), patient.getCreatedAt(),
                patient.getCoverages().stream().map(CoverageResponse::from).toList());
    }
}
