package com.careflow.patient.api;

import com.careflow.patient.domain.Coverage;
import com.careflow.patient.domain.CoveragePriority;
import com.careflow.patient.domain.RelationshipToSubscriber;

import java.time.LocalDate;
import java.util.UUID;

public record CoverageResponse(UUID id, String payerId, String memberId, String groupNumber,
                               CoveragePriority priority, RelationshipToSubscriber relationshipToSubscriber,
                               SubscriberResponse subscriber, LocalDate effectiveFrom, LocalDate effectiveTo) {
    public record SubscriberResponse(String firstName, String lastName, LocalDate dateOfBirth) {
    }

    public static CoverageResponse from(Coverage coverage) {
        SubscriberResponse subscriberResponse = coverage.getSubscriber() == null ? null :
                new SubscriberResponse(coverage.getSubscriber().firstName(),
                        coverage.getSubscriber().lastName(), coverage.getSubscriber().dateOfBirth());
        return new CoverageResponse(coverage.getId(), coverage.getPayerId(), coverage.getMemberId(),
                coverage.getGroupNumber(), coverage.getPriority(), coverage.getRelationshipToSubscriber(),
                subscriberResponse, coverage.getEffectiveFrom(), coverage.getEffectiveTo());
    }

}
