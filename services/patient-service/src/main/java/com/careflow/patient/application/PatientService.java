package com.careflow.patient.application;

import com.careflow.common.web.PageResponse;
import com.careflow.common.web.error.NotFoundException;
import com.careflow.common.web.tenant.TenantContext;
import com.careflow.patient.api.PatientResponse;
import com.careflow.patient.api.RegisterPatientRequest;
import com.careflow.patient.domain.Patient;
import com.careflow.patient.domain.PatientRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        return patientRepository.findByIdAndTenantId(id, TenantContext.require())
                .map(PatientResponse::from)
                .orElseThrow(() -> new NotFoundException("Patient", id));
    }

    @Transactional(readOnly = true)
    public PageResponse<PatientResponse> list(Pageable page) {
        return PageResponse.from(patientRepository.findByTenantId(TenantContext.require(), page),
                PatientResponse::from);
    }
}
