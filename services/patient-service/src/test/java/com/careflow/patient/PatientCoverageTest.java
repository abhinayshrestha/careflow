package com.careflow.patient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.UUID;

import com.careflow.patient.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.careflow.common.web.error.BusinessRuleException;
import com.careflow.common.web.error.NotFoundException;

class PatientCoverageTest {

    private Patient patient;

    @BeforeEach
    void setUp() {
        patient = Patient.register("prc_demo1", "Maria", "Lopez", LocalDate.of(1985, 4, 12));
    }

    private static LocalDate d(String date) {
        return LocalDate.parse(date);
    }

    private Coverage addSelf(CoveragePriority priority, LocalDate from, LocalDate to) {
        return patient.addCoverage("SUNSMILE", "SS100", null, priority,
                RelationshipToSubscriber.SELF, null, from, to);
    }

    @Nested
    class AddingCoverage {

        @Test
        void addsFirstPrimaryCoverage() {
            Coverage coverage = addSelf(CoveragePriority.PRIMARY, d("2026-01-01"), null);

            assertThat(patient.getCoverages()).containsExactly(coverage);
            assertThat(coverage.getEffectiveTo()).isNull();
        }

        @Test
        void allowsNextPrimaryAfterPreviousEnds() {
            addSelf(CoveragePriority.PRIMARY, d("2025-01-01"), d("2025-12-31"));
            addSelf(CoveragePriority.PRIMARY, d("2026-01-01"), null);

            assertThat(patient.getCoverages()).hasSize(2);
        }

        @Test
        void rejectsOverlappingCoverageOfSamePriority() {
            addSelf(CoveragePriority.PRIMARY, d("2025-01-01"), null);

            assertThatThrownBy(() -> addSelf(CoveragePriority.PRIMARY, d("2026-06-01"), null))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("PRIMARY");
            assertThat(patient.getCoverages()).hasSize(1);
        }

        @Test
        void sharedBoundaryDayCountsAsOverlap() {
            addSelf(CoveragePriority.PRIMARY, d("2025-01-01"), d("2025-12-31"));

            assertThatThrownBy(() -> addSelf(CoveragePriority.PRIMARY, d("2025-12-31"), null))
                    .isInstanceOf(BusinessRuleException.class);
        }

        @Test
        void allowsEarlierHistoricalCoverage() {
            addSelf(CoveragePriority.PRIMARY, d("2025-01-01"), null);
            addSelf(CoveragePriority.PRIMARY, d("2023-01-01"), d("2024-12-31"));

            assertThat(patient.getCoverages()).hasSize(2);
        }

        @Test
        void allowsPrimaryAndSecondaryAtSameTime() {
            addSelf(CoveragePriority.PRIMARY, d("2026-01-01"), null);
            patient.addCoverage("BRIGHTBITE", "BB200", null, CoveragePriority.SECONDARY,
                    RelationshipToSubscriber.SPOUSE, new Subscriber("Carlos", "Lopez", d("1983-09-02")),
                    d("2026-01-01"), null);

            assertThat(patient.getCoverages()).hasSize(2);
        }

        @Test
        void requiresSubscriberWhenPatientIsNotPlanHolder() {
            assertThatThrownBy(() -> patient.addCoverage("SUNSMILE", "SS900", null, CoveragePriority.SECONDARY,
                    RelationshipToSubscriber.SPOUSE, null, d("2026-01-01"), null))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("Subscriber");
            assertThat(patient.getCoverages()).isEmpty();
        }

        @Test
        void ignoresSubscriberWhenPatientIsPlanHolder() {
            Coverage coverage = patient.addCoverage("SUNSMILE", "SS100", null, CoveragePriority.PRIMARY,
                    RelationshipToSubscriber.SELF, new Subscriber("Someone", "Else", d("1980-01-01")),
                    d("2026-01-01"), null);

            assertThat(coverage.getSubscriber()).isNull();
        }

        @Test
        void rejectsEndDateBeforeStartDate() {
            assertThatThrownBy(() -> addSelf(CoveragePriority.PRIMARY, d("2026-06-01"), d("2026-01-01")))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessageContaining("effectiveTo");
        }

        @Test
        void coveragesCannotBeModifiedFromOutside() {
            addSelf(CoveragePriority.PRIMARY, d("2026-01-01"), null);

            assertThatThrownBy(() -> patient.getCoverages().clear())
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    class EndingCoverage {

        @Test
        void endsOpenCoverage() {
            Coverage coverage = addSelf(CoveragePriority.PRIMARY, d("2025-01-01"), null);

            patient.endCoverage(coverage.getId(), d("2025-12-31"));

            assertThat(coverage.getEffectiveTo()).isEqualTo(d("2025-12-31"));
        }

        @Test
        void allowsShorteningAnEndedCoverage() {
            Coverage coverage = addSelf(CoveragePriority.PRIMARY, d("2025-01-01"), d("2025-12-31"));

            patient.endCoverage(coverage.getId(), d("2025-06-30"));

            assertThat(coverage.getEffectiveTo()).isEqualTo(d("2025-06-30"));
        }

        @Test
        void rejectsExtendingAnEndedCoverage() {
            Coverage coverage = addSelf(CoveragePriority.PRIMARY, d("2025-01-01"), d("2025-12-31"));

            assertThatThrownBy(() -> patient.endCoverage(coverage.getId(), d("2026-03-31")))
                    .isInstanceOf(BusinessRuleException.class);
            assertThat(coverage.getEffectiveTo()).isEqualTo(d("2025-12-31"));
        }

        @Test
        void rejectsEndBeforeStart() {
            Coverage coverage = addSelf(CoveragePriority.PRIMARY, d("2025-01-01"), null);

            assertThatThrownBy(() -> patient.endCoverage(coverage.getId(), d("2024-12-31")))
                    .isInstanceOf(BusinessRuleException.class);
        }

        @Test
        void unknownCoverageIsNotFound() {
            assertThatThrownBy(() -> patient.endCoverage(UUID.randomUUID(), d("2025-12-31")))
                    .isInstanceOf(NotFoundException.class);
        }

        @Test
        void endingOldPlanMakesRoomForNewOne() {
            Coverage oldPlan = addSelf(CoveragePriority.PRIMARY, d("2025-01-01"), null);
            assertThatThrownBy(() -> addSelf(CoveragePriority.PRIMARY, d("2026-01-01"), null))
                    .isInstanceOf(BusinessRuleException.class);

            patient.endCoverage(oldPlan.getId(), d("2025-12-31"));
            addSelf(CoveragePriority.PRIMARY, d("2026-01-01"), null);

            assertThat(patient.getCoverages()).hasSize(2);
        }
    }
}