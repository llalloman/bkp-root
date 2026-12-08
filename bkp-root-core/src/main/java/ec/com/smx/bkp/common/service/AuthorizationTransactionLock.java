package ec.com.smx.bkp.common.service;

import jakarta.persistence.EntityManager;
import java.sql.Connection;
import org.hibernate.Session;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** PostgreSQL transaction-level coordination between authorization changes and campaign writes. */
@Component
public class AuthorizationTransactionLock {
    private final EntityManager entityManager;
    public AuthorizationTransactionLock(EntityManager entityManager) { this.entityManager = entityManager; }

    public void lockForCampaignWrite() { lock(true); }
    public void lockForAuthorizationChange() { lock(false); }

    private void lock(boolean shared) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("Authorization lock requires a transaction");
        }
        int isolation = entityManager.unwrap(Session.class).doReturningWork(Connection::getTransactionIsolation);
        if (isolation != Connection.TRANSACTION_READ_COMMITTED) {
            throw new IllegalStateException("Authorization coordination requires READ COMMITTED isolation");
        }
        String sql = shared
                ? "SELECT 1 FROM (SELECT pg_advisory_xact_lock_shared(1112233424, 1096111176)) AS locked"
                : "SELECT 1 FROM (SELECT pg_advisory_xact_lock(1112233424, 1096111176)) AS locked";
        entityManager.createNativeQuery(sql).getSingleResult();
    }
}
