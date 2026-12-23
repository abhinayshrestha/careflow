package com.careflow.practice.api;

import com.careflow.practice.domain.Address;
import com.careflow.practice.domain.Location;
import com.careflow.practice.domain.LocationStatus;

import java.time.Instant;
import java.util.UUID;

public record LocationResponse(
        UUID id,
        String name,
        Address address,
        String phone,
        LocationStatus status,
        Instant createdAt,
        Instant updatedAt,
        Long version
) {

    public static LocationResponse from(Location location) {
        return new LocationResponse(
                location.getId(),
                location.getName(),
                location.getAddress(),
                location.getPhone(),
                location.getStatus(),
                location.getCreatedAt(),
                location.getUpdatedAt(),
                location.getVersion()
        );
    }

}
