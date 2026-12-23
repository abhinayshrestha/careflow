package com.careflow.practice.api;

import com.careflow.practice.domain.Address;
import com.careflow.practice.domain.Location;
import com.careflow.practice.domain.LocationStatus;

import java.time.Instant;
import java.util.UUID;

public record LocationResponse(
        UUID id,
        String name,
        AddressResponse address,
        String phone,
        LocationStatus status,
        Instant createdAt,
        Instant updatedAt,
        Long version
) {
    public record AddressResponse(
            String line1,
            String line2,
            String city,
            String state,
            String zip
    ) {

        public static AddressResponse from(Address address) {
            return new AddressResponse(
                    address.line1(),
                    address.line2(),
                    address.city(),
                    address.state(),
                    address.zip()
                );
            }
        }

    public static LocationResponse from(Location location) {
        return new LocationResponse(
                location.getId(),
                location.getName(),
                new AddressResponse(
                        location.getAddress().line1(),
                        location.getAddress().line2(),
                        location.getAddress().city(),
                        location.getAddress().state(),
                        location.getAddress().zip()
                ),
                location.getPhone(),
                location.getStatus(),
                location.getCreatedAt(),
                location.getUpdatedAt(),
                location.getVersion()
        );
    }

}
