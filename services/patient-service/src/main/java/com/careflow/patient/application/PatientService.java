package com.careflow.patient.application;

import com.careflow.common.web.PageResponse;
import com.careflow.common.web.error.NotFoundException;
import com.careflow.common.web.tenant.TenantContext;
import com.careflow.patient.api.AddCoverageRequest;
import com.careflow.patient.api.CoverageResponse;
import com.careflow.patient.api.PatientResponse;
import com.careflow.patient.api.RegisterPatientRequest;
import com.careflow.patient.domain.Coverage;
import com.careflow.patient.domain.Patient;
import com.careflow.patient.domain.PatientRepository;
import com.careflow.patient.domain.Subscriber;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Transactional
    public PatientResponse register(RegisterPatientRequest request) {
        Patient patient = Patient.register(
                TenantContext.require(),
                request.firstName().trim(),
                request.lastName().trim(),
                request.dateOfBirth()
        );
        return PatientResponse.from(patientRepository.save(patient));
    }

    @Transactional(readOnly = true)
    public PatientResponse get(UUID id) {
        return PatientResponse.from(findPatient(id));
    }


    @Transactional
    public CoverageResponse addCoverage(UUID patientId, AddCoverageRequest request) {
        Patient patient = findPatient(patientId);
        Subscriber subscriber = request.subscriber() == null ? null : request.subscriber().toDomain();
        Coverage coverage = patient.addCoverage(
                request.payerId().trim(),
                request.memberId().trim(),
                request.groupNumber(),
                request.priority(),
                request.relationshipToSubscriber(),
                subscriber,
                request.effectiveFrom(),
                request.effectiveTo());
        return CoverageResponse.from(coverage);
    }

    @Transactional(readOnly = true)
    public PageResponse<PatientResponse> list(Pageable page) {
        return PageResponse.from(patientRepository.findByTenantId(TenantContext.require(), page),
                PatientResponse::from);
    }

    @Transactional
    public CoverageResponse endCoverage(UUID patientId, UUID coverageId, LocalDate effectiveTo) {
        return CoverageResponse.from(findPatient(patientId).endCoverage(coverageId, effectiveTo));
    }

    private Patient findPatient(UUID id) {
        return patientRepository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> new NotFoundException("Patient", id));
    }
}
