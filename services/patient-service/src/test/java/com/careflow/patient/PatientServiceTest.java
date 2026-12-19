package com.careflow.patient  ;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import com.careflow.patient.application.PatientService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.careflow.common.web.error.NotFoundException;
import com.careflow.common.web.tenant.TenantContext;
import com.careflow.patient.api.AddCoverageRequest;
import com.careflow.patient.api.CoverageResponse;
import com.careflow.patient.api.PatientResponse;
import com.careflow.patient.api.RegisterPatientRequest;
import com.careflow.patient.domain.CoveragePriority;
import com.careflow.patient.domain.Patient;
import com.careflow.patient.domain.PatientRepository;
import com.careflow.patient.domain.RelationshipToSubscriber;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    private static final String TENANT = "prc_demo1";

    @Mock
    PatientRepository patientRepository;

    @InjectMocks
    PatientService patientService;

    @BeforeEach
    void setTenant() {
        TenantContext.set(TENANT);
    }

    @AfterEach
    void clearTenant() {
        TenantContext.clear();
    }

    private static Patient maria() {
        return Patient.register(TENANT, "Maria", "Lopez", LocalDate.of(1985, 4, 12));
    }

    @Test
    void registerUsesPracticeFromContextAndTrimsNames() {
        given(patientRepository.save(any(Patient.class))).willAnswer(returnsFirstArg());

        PatientResponse response = patientService.register(
                new RegisterPatientRequest("  Maria ", " Lopez ", LocalDate.of(1985, 4, 12)));

        ArgumentCaptor<Patient> saved = ArgumentCaptor.forClass(Patient.class);
        then(patientRepository).should().save(saved.capture());
        assertThat(saved.getValue().getTenantId()).isEqualTo(TENANT);
        assertThat(response.firstName()).isEqualTo("Maria");
        assertThat(response.lastName()).isEqualTo("Lopez");
    }

    @Test
    void getLooksUpWithinCurrentPractice() {
        Patient patient = maria();
        given(patientRepository.findByIdAndTenantId(patient.getId(), TENANT)).willReturn(Optional.of(patient));

        assertThat(patientService.get(patient.getId()).id()).isEqualTo(patient.getId());
    }

    @Test
    void patientOfAnotherPracticeIsNotFound() {
        UUID id = UUID.randomUUID();
        given(patientRepository.findByIdAndTenantId(id, TENANT)).willReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.get(id)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void addCoverageTrimsInputConvertsSubscriberAndDoesNotCallSave() {
        Patient patient = maria();
        given(patientRepository.findByIdAndTenantId(patient.getId(), TENANT)).willReturn(Optional.of(patient));

        AddCoverageRequest request = new AddCoverageRequest(
                " SUNSMILE ", " SS900 ", "GRP-1",
                CoveragePriority.SECONDARY, RelationshipToSubscriber.SPOUSE,
                new AddCoverageRequest.SubscriberRequest(" Carlos ", "Lopez", LocalDate.of(1983, 9, 2)),
                LocalDate.of(2026, 1, 1), null);

        CoverageResponse response = patientService.addCoverage(patient.getId(), request);

        assertThat(response.payerId()).isEqualTo("SUNSMILE");
        assertThat(response.memberId()).isEqualTo("SS900");
        assertThat(response.subscriber().firstName()).isEqualTo("Carlos");
        assertThat(patient.getCoverages()).hasSize(1);
        then(patientRepository).should(never()).save(any());
    }

    @Test
    void missingPracticeFailsLoudly() {
        TenantContext.clear();

        assertThatThrownBy(() -> patientService.get(UUID.randomUUID()))
                .isInstanceOf(IllegalStateException.class);
        then(patientRepository).shouldHaveNoInteractions();
    }
}