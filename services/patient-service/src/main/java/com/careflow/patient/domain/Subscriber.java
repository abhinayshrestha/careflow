package com.careflow.patient.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;

@Embeddable
public record Subscriber(
        @Column(name = "subscriber_first_name") String firstName,
        @Column(name = "subscriber_last_name") String lastName,
        @Column(name = "subscriber_date_of_birth") LocalDate dateOfBirth) {
}
