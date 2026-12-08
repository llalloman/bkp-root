package ec.com.smx.bkp.enterprise.repository;

import ec.com.smx.bkp.vo.enterprise.AuthorizedEnterpriseResponse;
import ec.com.smx.bkp.vo.role.Capability;
import ec.com.smx.bkp.vo.role.RoleScope;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class AuthorizedEnterpriseRepository implements IAuthorizedEnterpriseRepository {
    private static final String FILTER = """
            from EnterpriseEntity e
            where e.status = true and exists (
                select a.id from UserRoleAssignmentEntity a, RoleCapabilityEntity c
                where c.role = a.role and a.role.enterprise = e
                  and a.status = true and c.status = true and a.user.status = true and a.role.status = true
                  and a.user.identitySubject = :subject and c.capability = :capability
                  and ((a.scope = :enterpriseScope and a.subsidiary is null)
                    or (a.scope = :subsidiaryScope and exists (
                        select s.id from SubsidiaryEntity s where s = a.subsidiary
                          and s.status = true and s.enterprise = e)))
            )
            """;
    private final EntityManager entityManager;
    public AuthorizedEnterpriseRepository(EntityManager entityManager) { this.entityManager = entityManager; }

    @Override public Page<AuthorizedEnterpriseResponse> findForCapability(String subject, Capability capability, Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) throw new IllegalArgumentException("Invalid pagination");
        var query = entityManager.createQuery("select new ec.com.smx.bkp.vo.enterprise.AuthorizedEnterpriseResponse(e.id, e.companyName) "
                + FILTER + " order by e.id", AuthorizedEnterpriseResponse.class);
        bind(query, subject, capability);
        var rows = query.setFirstResult((int) pageable.getOffset()).setMaxResults(pageable.getPageSize()).getResultList();
        var count = entityManager.createQuery("select count(e) " + FILTER, Long.class);
        bind(count, subject, capability);
        return new PageImpl<>(rows, pageable, count.getSingleResult());
    }
    private void bind(TypedQuery<?> query, String subject, Capability capability) {
        query.setParameter("subject", subject).setParameter("capability", capability)
                .setParameter("enterpriseScope", RoleScope.ENTERPRISE)
                .setParameter("subsidiaryScope", RoleScope.SUBSIDIARY);
    }
}
