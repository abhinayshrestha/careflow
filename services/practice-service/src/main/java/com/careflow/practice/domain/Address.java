package com.careflow.practice.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record Address(
        @Column(name = "address_line1") String line1,
        @Column(name = "address_line2") String line2,
        @Column(name = "city") String city,
        @Column(name = "state") String state,
        @Column(name = "zip") String zip
) {
}
