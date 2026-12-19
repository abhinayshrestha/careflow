package com.careflow.patient;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import com.careflow.patient.domain.Coverage;
import com.careflow.patient.domain.CoveragePriority;
import com.careflow.patient.domain.Patient;
import com.careflow.patient.domain.RelationshipToSubscriber;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoverageOverlapTest {

    private final Patient patient = Patient.register("prc_demo1", "Maria", "Lopez", LocalDate.of(1985, 4, 12));

    @ParameterizedTest(name = "existing {0}..{1} vs new {2}..{3} -> overlaps={4}")
    @CsvSource(nullValues = "open", value = {
            "2025-01-01, 2025-12-31, 2026-01-01, open,       false",
            "2025-01-01, 2025-12-31, 2025-12-31, open,       true",
            "2025-01-01, 2025-12-31, 2024-01-01, 2024-12-31, false",
            "2025-01-01, 2025-12-31, 2024-06-01, 2025-01-01, true",
            "2025-01-01, 2025-12-31, 2025-03-01, 2025-04-30, true",
            "2025-01-01, 2025-12-31, 2024-01-01, open,       true",
            "2025-01-01, open,       2030-01-01, open,       true",
            "2025-01-01, open,       2023-01-01, 2024-12-31, false"
    })
    void detectsOverlapForSamePriority(LocalDate existingFrom, LocalDate existingTo,
                                       LocalDate newFrom, LocalDate newTo, boolean expected) {
        Coverage existing = patient.addCoverage("SUNSMILE", "SS1", null, CoveragePriority.PRIMARY,
                RelationshipToSubscriber.SELF, null, existingFrom, existingTo);

        assertThat(existing.overlaps(CoveragePriority.PRIMARY, newFrom, newTo)).isEqualTo(expected);
    }

    @Test
    void differentPriorityNeverOverlaps() {
        Coverage primary = patient.addCoverage("SUNSMILE", "SS1", null, CoveragePriority.PRIMARY,
                RelationshipToSubscriber.SELF, null, LocalDate.parse("2025-01-01"), null);

        assertThat(primary.overlaps(CoveragePriority.SECONDARY, LocalDate.parse("2025-01-01"), null)).isFalse();
    }
}