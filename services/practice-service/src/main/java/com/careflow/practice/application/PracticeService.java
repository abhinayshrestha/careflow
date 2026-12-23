package com.careflow.practice.application;

import com.careflow.common.web.error.NotFoundException;
import com.careflow.common.web.tenant.TenantContext;
import com.careflow.practice.api.OnboardPracticeRequest;
import com.careflow.practice.api.PracticeResponse;
import com.careflow.practice.domain.Practice;
import com.careflow.practice.domain.PracticeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.ZoneId;

@Service
public class PracticeService {

    private final PracticeRepository practiceRepository;
    private final TransactionTemplate transactionTemplate;

    public PracticeService(PracticeRepository practiceRepository, TransactionTemplate transactionTemplate) {
        this.transactionTemplate = transactionTemplate;
        this.practiceRepository = practiceRepository;
    }

    public PracticeResponse onboard(OnboardPracticeRequest body) {
        return TenantContext.callAs(body.id(), () -> transactionTemplate.execute(status -> {
                    Practice practice = Practice.onboard(
                            body.id(),
                            body.name().trim(),
                            body.taxId().trim(),
                            ZoneId.of(body.timeZone()));
                    return PracticeResponse.from(practiceRepository.save(practice));
                })
        );
    }

    @Transactional(readOnly = true)
    public PracticeResponse getCurrent() {
        String tenantId = TenantContext.require();
        Practice practice = practiceRepository.findById(tenantId)
                .orElseThrow(() -> new NotFoundException("Practice", tenantId));
        return PracticeResponse.from(practice);
    }

}
