package ec.com.smx.bkp.campaign.repository;

import ec.com.smx.bkp.vo.campaign.EligibleCampaignUserResponse;
import ec.com.smx.bkp.vo.role.Capability;
import ec.com.smx.bkp.vo.role.RoleScope;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class EligibleCampaignUserRepository implements IEligibleCampaignUserRepository {
    private static final String FILTER = """
            from UserEntity u
            where u.status = true and u.identitySubject is not null and length(trim(u.identitySubject)) > 0
              and exists (
                select a.id from UserRoleAssignmentEntity a, RoleCapabilityEntity c
                where a.user = u and c.role = a.role and a.status = true and c.status = true
                  and a.role.status = true and a.role.enterprise.status = true
                  and a.role.enterprise.id = :enterpriseId and c.capability = :capability
                  and (
            """;
    private static final String ENTERPRISE_SCOPE = "(a.scope = :enterpriseScope and a.subsidiary is null)";
    private static final String SUBSIDIARY_SCOPE = """
             or (a.scope = :subsidiaryScope and exists (
                 select s.id from SubsidiaryEntity s where s = a.subsidiary and s.id = :subsidiaryId
                   and s.status = true and s.enterprise.id = :enterpriseId))
            """;
    private final EntityManager entityManager;
    public EligibleCampaignUserRepository(EntityManager entityManager) { this.entityManager = entityManager; }

    @Override public Page<EligibleCampaignUserResponse> findEligible(UUID enterpriseId, UUID subsidiaryId, String search, Pageable pageable) {
        if (enterpriseId == null || pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) throw new IllegalArgumentException("Invalid scope or pagination");
        String term = search == null || search.isBlank() ? null : search.trim();
        String filter = FILTER + ENTERPRISE_SCOPE + (subsidiaryId == null ? "" : SUBSIDIARY_SCOPE) + "))"
                + (term == null ? "" : " and (lower(u.username) like lower(:search) escape '!' or lower(u.name) like lower(:search) escape '!')");
        var query = entityManager.createQuery("select new ec.com.smx.bkp.vo.campaign.EligibleCampaignUserResponse(u.id, u.username, u.name) "
                + filter + " order by u.id", EligibleCampaignUserResponse.class);
        bind(query, enterpriseId, subsidiaryId, term);
        var users = query.setFirstResult((int) pageable.getOffset()).setMaxResults(pageable.getPageSize()).getResultList();
        var count = entityManager.createQuery("select count(u) " + filter, Long.class);
        bind(count, enterpriseId, subsidiaryId, term);
        return new PageImpl<>(users, pageable, count.getSingleResult());
    }
    private void bind(TypedQuery<?> query, UUID enterpriseId, UUID subsidiaryId, String search) {
        query.setParameter("enterpriseId", enterpriseId).setParameter("capability", Capability.CAMPAIGN_READ)
                .setParameter("enterpriseScope", RoleScope.ENTERPRISE);
        if (subsidiaryId != null) query.setParameter("subsidiaryScope", RoleScope.SUBSIDIARY)
                .setParameter("subsidiaryId", subsidiaryId);
        if (search != null) query.setParameter("search", "%" + search.replace("!", "!!")
                .replace("%", "!%").replace("_", "!_") + "%");
    }
}
