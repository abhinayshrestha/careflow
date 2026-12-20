package com.careflow.patient.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
class PersistenceConfig {

    @Bean
    PlatformTransactionManager transactionManager(EntityManagerFactory em) {
        return new TenantAwareJpaTransactionManager(em);
    }

}
