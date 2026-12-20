package com.careflow.common.data;

import com.careflow.common.web.tenant.TenantContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.orm.jpa.EntityManagerHolder;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class TenantAwareJpaTransactionManager extends JpaTransactionManager {

    TenantAwareJpaTransactionManager(EntityManagerFactory emf) {
        super(emf);
    }

    @Override
    protected void doBegin(Object transaction, TransactionDefinition definition) {
        super.doBegin(transaction, definition);
        TenantContext.current().ifPresent(tenant -> {
            EntityManagerHolder holder = (EntityManagerHolder) TransactionSynchronizationManager.getResource(obtainEntityManagerFactory());
            EntityManager entityManager = holder.getEntityManager();
            entityManager.createNativeQuery("SELECT set_config('app.tenant_id', :tenant, true)").setParameter("tenant", tenant).getSingleResult();
        });
    }

}
