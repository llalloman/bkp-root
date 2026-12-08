package ec.com.smx.bkp.role.repository;

import ec.com.smx.bkp.vo.role.Capability;
import jakarta.persistence.EntityManager;
import java.util.UUID;
import ec.com.smx.bkp.vo.role.EnterpriseCapabilityPage;
import ec.com.smx.bkp.vo.role.EnterpriseCapabilityResponse;
import ec.com.smx.bkp.vo.role.RoleScope;
import org.springframework.stereotype.Repository;

@Repository
public class CapabilityAuthorizationRepository implements ICapabilityAuthorizationRepository {
    private final EntityManager entityManager;

    public CapabilityAuthorizationRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public boolean hasEnterpriseCapability(String subject, Capability capability, UUID enterpriseId) {
        return !entityManager.createQuery("""
                select a.id from UserRoleAssignmentEntity a, RoleCapabilityEntity c
                where c.role = a.role
                  and a.status = true and c.status = true
                  and a.user.status = true and a.role.status = true
                  and a.role.enterprise.status = true
                  and a.scope = :scope and a.subsidiary is null
                  and a.user.identitySubject = :subject
                  and c.capability = :capability
                  and a.role.enterprise.id = :enterpriseId
                """, UUID.class)
                .setParameter("subject", subject)
                .setParameter("capability", capability)
                .setParameter("enterpriseId", enterpriseId)
                .setParameter("scope", RoleScope.ENTERPRISE)
                .setMaxResults(1)
                .getResultList().isEmpty();
    }

    @Override
    public boolean hasSubsidiaryCapability(String subject, Capability capability, UUID enterpriseId, UUID subsidiaryId) {
        return !entityManager.createQuery("""
                select a.id from UserRoleAssignmentEntity a, RoleCapabilityEntity c, SubsidiaryEntity s
                where c.role = a.role and s.enterprise = a.role.enterprise
                  and a.status = true and c.status = true and a.user.status = true
                  and a.role.status = true and a.role.enterprise.status = true and s.status = true
                  and a.user.identitySubject = :subject and c.capability = :capability
                  and a.role.enterprise.id = :enterpriseId and s.id = :subsidiaryId
                  and ((a.scope = :enterpriseScope and a.subsidiary is null)
                       or (a.scope = :subsidiaryScope and a.subsidiary = s))
                """, UUID.class)
                .setParameter("subject", subject).setParameter("capability", capability)
                .setParameter("enterpriseId", enterpriseId).setParameter("subsidiaryId", subsidiaryId)
                .setParameter("enterpriseScope", RoleScope.ENTERPRISE)
                .setParameter("subsidiaryScope", RoleScope.SUBSIDIARY)
                .setMaxResults(1).getResultList().isEmpty();
    }

    @Override
    public EnterpriseCapabilityPage findOwnEnterpriseCapabilities(String subject, int page, int size) {
        var rows = entityManager.createQuery("""
                select distinct new ec.com.smx.bkp.vo.role.EnterpriseCapabilityResponse(a.role.enterprise.id, c.capability, a.scope, s.id)
                from UserRoleAssignmentEntity a left join a.subsidiary s, RoleCapabilityEntity c
                where c.role = a.role
                  and a.status = true and c.status = true
                  and a.user.status = true and a.role.status = true
                  and a.role.enterprise.status = true
                  and a.user.identitySubject = :subject
                  and ((a.scope = :enterpriseScope and a.subsidiary is null)
                       or (a.scope = :subsidiaryScope and s.status = true and s.enterprise = a.role.enterprise))
                order by a.role.enterprise.id, c.capability, a.scope, s.id
                """, EnterpriseCapabilityResponse.class)
                .setParameter("subject", subject)
                .setParameter("enterpriseScope", RoleScope.ENTERPRISE)
                .setParameter("subsidiaryScope", RoleScope.SUBSIDIARY)
                .setFirstResult(Math.multiplyExact(page, size))
                .setMaxResults(size + 1)
                .getResultList();
        boolean hasNext = rows.size() > size;
        return new EnterpriseCapabilityPage(hasNext ? rows.subList(0, size) : rows, page, size, hasNext);
    }
}
