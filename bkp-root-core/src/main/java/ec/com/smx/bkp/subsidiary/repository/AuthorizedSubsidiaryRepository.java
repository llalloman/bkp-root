package ec.com.smx.bkp.subsidiary.repository;

import ec.com.smx.bkp.vo.role.Capability;
import ec.com.smx.bkp.vo.role.RoleScope;
import ec.com.smx.bkp.vo.subsidiary.AuthorizedSubsidiaryResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class AuthorizedSubsidiaryRepository implements IAuthorizedSubsidiaryRepository {
    private static final String FILTER = """
            from SubsidiaryEntity s
            where s.status = true and s.enterprise.status = true and s.enterprise.id = :enterpriseId
              and exists (
                select a.id from UserRoleAssignmentEntity a, RoleCapabilityEntity c
                where c.role = a.role and a.role.enterprise = s.enterprise
                  and a.status = true and c.status = true and a.user.status = true and a.role.status = true
                  and a.user.identitySubject = :subject and c.capability = :capability
                  and ((a.scope = :enterpriseScope and a.subsidiary is null)
                       or (a.scope = :subsidiaryScope and a.subsidiary = s))
              )
            """;
    private final EntityManager entityManager;
    public AuthorizedSubsidiaryRepository(EntityManager entityManager) { this.entityManager = entityManager; }

    @Override
    public Page<AuthorizedSubsidiaryResponse> findForCapability(String subject, UUID enterpriseId,
            Capability capability, Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) throw new IllegalArgumentException("Invalid pagination");
        var query = entityManager.createQuery("select new ec.com.smx.bkp.vo.subsidiary.AuthorizedSubsidiaryResponse(s.id, s.enterprise.id, s.code, s.name) "
                + FILTER + " order by s.id", AuthorizedSubsidiaryResponse.class);
        bind(query, subject, enterpriseId, capability);
        var rows = query.setFirstResult((int) pageable.getOffset()).setMaxResults(pageable.getPageSize()).getResultList();
        var countQuery = entityManager.createQuery("select count(s) " + FILTER, Long.class);
        bind(countQuery, subject, enterpriseId, capability);
        return new PageImpl<>(rows, pageable, countQuery.getSingleResult());
    }

    private void bind(TypedQuery<?> query, String subject, UUID enterpriseId, Capability capability) {
        query.setParameter("subject", subject).setParameter("enterpriseId", enterpriseId)
                .setParameter("capability", capability).setParameter("enterpriseScope", RoleScope.ENTERPRISE)
                .setParameter("subsidiaryScope", RoleScope.SUBSIDIARY);
    }
}
