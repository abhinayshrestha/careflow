package com.careflow.practice.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record Address(
        @Column(name = "line1") String address_line1,
        @Column(name = "line2") String address_line2,
        @Column(name = "city") String city,
        @Column(name = "state") String state,
        @Column(name = "zip") String zip
) {
}
