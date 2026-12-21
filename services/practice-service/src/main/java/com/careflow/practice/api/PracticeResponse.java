package com.careflow.practice.api;

import com.careflow.practice.domain.Practice;
import com.careflow.practice.domain.PracticeStatus;

import java.time.Instant;

public record PracticeResponse(
        String id,
        String name,
        String taxId,
        String timeZone,
        PracticeStatus status,
        Instant createdAt
) {
    public static PracticeResponse from(Practice practice) {
        return new PracticeResponse(
                practice.getId(),
                practice.getName(),
                practice.getTaxId(),
                practice.getTimeZone(),
                practice.getStatus(),
                practice.getCreatedAt()
        );
    }
}
