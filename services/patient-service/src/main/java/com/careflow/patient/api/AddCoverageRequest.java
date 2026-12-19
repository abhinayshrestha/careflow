package com.careflow.patient.api;


import com.careflow.patient.domain.CoveragePriority;
import com.careflow.patient.domain.RelationshipToSubscriber;
import com.careflow.patient.domain.Subscriber;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AddCoverageRequest(
        @NotBlank @Size(max = 32) String payerId,
        @NotBlank @Size(max = 64) String memberId,
        @Size(max = 64) String groupNumber,
        @NotNull CoveragePriority priority,
        @NotNull RelationshipToSubscriber relationshipToSubscriber,
        @Valid SubscriberRequest subscriber,
        @NotNull LocalDate effectiveFrom,
        LocalDate effectiveTo
) {
    public record SubscriberRequest(
            @NotBlank @Size(max = 100) String firstName,
            @NotBlank @Size(max = 100) String lastName,
            @NotNull @Past LocalDate dateOfBirth) {

        public Subscriber toDomain() {
            return new Subscriber(firstName.trim(), lastName.trim(), dateOfBirth);
        }
    }
}


