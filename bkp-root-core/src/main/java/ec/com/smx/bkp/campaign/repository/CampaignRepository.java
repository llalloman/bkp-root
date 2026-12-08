package ec.com.smx.bkp.campaign.repository;

import static ec.com.smx.bkp.campaign.entity.QCampaignEntity.campaignEntity;
import static ec.com.smx.bkp.campaign.entity.QCampaignParticipantEntity.campaignParticipantEntity;
import static ec.com.smx.bkp.role.entity.QUserRoleAssignmentEntity.userRoleAssignmentEntity;
import static ec.com.smx.bkp.role.entity.QRoleCapabilityEntity.roleCapabilityEntity;
import static ec.com.smx.bkp.subsidiary.entity.QSubsidiaryEntity.subsidiaryEntity;

import com.querydsl.jpa.JPAExpressions;
import com.querydsl.core.types.dsl.BooleanExpression;
import ec.com.kruger.spring.orm.jpa.v3.repository.JPAQueryDslBaseRepository;
import ec.com.smx.bkp.campaign.entity.CampaignEntity;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.UUID;
import ec.com.smx.bkp.vo.role.Capability;
import ec.com.smx.bkp.vo.role.RoleScope;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class CampaignRepository extends JPAQueryDslBaseRepository<CampaignEntity> implements ICampaignRepository {
    private final EntityManager entityManager;

    public CampaignRepository(EntityManager entityManager) {
        super(CampaignEntity.class);
        this.entityManager = entityManager;
    }

    @Override public void flush() { entityManager.flush(); }

    @Override
    public Optional<CampaignEntity> findActiveByIdAndOwner(UUID id, String owner) {
        return Optional.ofNullable(from(campaignEntity).where(campaignEntity.id.eq(id),
                campaignEntity.status.isTrue(), campaignEntity.createdByUser.eq(owner)).fetchFirst());
    }

    @Override
    public Optional<CampaignEntity> findActiveVisibleById(UUID id, String subject) {
        return Optional.ofNullable(from(campaignEntity).where(campaignEntity.id.eq(id),
                campaignEntity.status.isTrue(), visibleTo(subject)).fetchFirst());
    }

    @Override
    public Page<CampaignEntity> findActiveVisible(String subject, String search, Pageable pageable) {
        if (pageable.isUnpaged() || pageable.getPageSize() > 100 || pageable.getSort().isSorted()
                || pageable.getOffset() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Invalid pagination");
        }
        var query = from(campaignEntity).leftJoin(campaignEntity.subsidiary, subsidiaryEntity)
                .where(campaignEntity.status.isTrue(), visibleTo(subject));
        var assignment = userRoleAssignmentEntity;
        var grant = roleCapabilityEntity;
        var enterpriseGrant = JPAExpressions.selectOne().from(assignment, grant)
                .where(assignment.role.eq(grant.role), assignment.status.isTrue(), grant.status.isTrue(),
                        assignment.user.status.isTrue(), assignment.role.status.isTrue(),
                        assignment.role.enterprise.status.isTrue(), assignment.user.identitySubject.eq(subject),
                        assignment.scope.eq(RoleScope.ENTERPRISE), assignment.subsidiary.isNull(),
                        assignment.role.enterprise.id.eq(campaignEntity.enterprise.id),
                        grant.capability.eq(Capability.CAMPAIGN_READ)).exists();
        var subsidiaryGrant = JPAExpressions.selectOne().from(assignment, grant)
                .where(assignment.role.eq(grant.role), assignment.status.isTrue(), grant.status.isTrue(),
                        assignment.user.status.isTrue(), assignment.role.status.isTrue(),
                        assignment.role.enterprise.status.isTrue(), assignment.user.identitySubject.eq(subject),
                        assignment.scope.eq(RoleScope.SUBSIDIARY),
                        assignment.subsidiary.id.eq(subsidiaryEntity.id),
                        assignment.role.enterprise.id.eq(campaignEntity.enterprise.id),
                        grant.capability.eq(Capability.CAMPAIGN_READ)).exists();
        query.where(campaignEntity.subsidiary.isNull().or(subsidiaryEntity.status.isTrue()
                .and(subsidiaryEntity.enterprise.eq(campaignEntity.enterprise))));
        query.where(enterpriseGrant.or(subsidiaryGrant));
        if (search != null && !search.isBlank()) {
            query.where(campaignEntity.name.containsIgnoreCase(search.trim()));
        }
        return findPagedData(query.orderBy(campaignEntity.id.asc()), pageable);
    }

    private BooleanExpression visibleTo(String subject) {
        var participant = JPAExpressions.selectOne().from(campaignParticipantEntity)
                .where(campaignParticipantEntity.campaign.eq(campaignEntity),
                        campaignParticipantEntity.status.isTrue(), campaignParticipantEntity.user.status.isTrue(),
                        campaignParticipantEntity.user.identitySubject.eq(subject)).exists();
        return campaignEntity.createdByUser.eq(subject).or(participant);
    }
}
