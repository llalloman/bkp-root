package ec.com.smx.bkp.common.service;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import ec.com.smx.bkp.city.entity.CityEntity;
import ec.com.smx.bkp.country.entity.CountryEntity;
import ec.com.smx.bkp.enterprise.entity.EnterpriseEntity;
import ec.com.smx.bkp.format.entity.FormatEntity;
import ec.com.smx.bkp.region.entity.RegionEntity;
import ec.com.smx.bkp.user.entity.UserEntity;
import ec.com.smx.bkp.role.entity.RoleEntity;
import ec.com.smx.bkp.subsidiary.entity.SubsidiaryEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Coordinates parent deactivation and writes that create active references. */
@Component
public class CatalogDependencyGuard {
    private final EntityManager entityManager;

    public CatalogDependencyGuard(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /** Lock the parent before checking its version and active dependents. */
    public void lockParent(BookingAuditableEntity parent) {
        entityManager.refresh(parent, LockModeType.PESSIMISTIC_WRITE);
        if (!Boolean.TRUE.equals(parent.getStatus())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalog record not found");
        }
    }

    /** Lock referenced parents in a stable order and recheck their state after acquiring the lock. */
    public void lockActiveReferences(BookingAuditableEntity... references) {
        Arrays.stream(references).filter(Objects::nonNull)
                .sorted(Comparator.comparing((BookingAuditableEntity e) ->
                        entityManager.getEntityManagerFactory().getPersistenceUnitUtil().getIdentifier(e).toString())
                        .thenComparing(e -> e.getClass().getName()))
                .forEach(reference -> {
                    entityManager.refresh(reference, LockModeType.PESSIMISTIC_WRITE);
                    if (!Boolean.TRUE.equals(reference.getStatus())) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Inactive catalog reference");
                    }
                });
    }

    /** The UUID is globally unique; checking every company also protects against inconsistent data. */
    public void assertNoActiveDependents(BookingAuditableEntity parent) {
        for (String query : dependentQueries(parent)) {
            if (!entityManager.createQuery(query, Integer.class).setParameter("parent", parent)
                    .setMaxResults(1).getResultList().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Active dependent records exist");
            }
        }
    }

    private List<String> dependentQueries(BookingAuditableEntity parent) {
        if (parent instanceof CountryEntity) {
            return List.of(query("EnterpriseEntity", "country"), query("RegionEntity", "country"),
                    query("CityEntity", "country"));
        }
        if (parent instanceof EnterpriseEntity) {
            return List.of(query("FormatEntity", "enterprise"), query("RoleEntity", "enterprise"),
                    query("EstablishmentEntity", "enterprise"), query("CampaignEntity", "enterprise"),
                    query("SubsidiaryEntity", "enterprise"));
        }
        if (parent instanceof RegionEntity) {
            return List.of(query("CityEntity", "region"), query("EstablishmentEntity", "region"));
        }
        if (parent instanceof CityEntity) {
            return List.of(query("EstablishmentEntity", "city"));
        }
        if (parent instanceof FormatEntity) {
            return List.of(query("EstablishmentEntity", "format"));
        }
        if (parent instanceof SubsidiaryEntity) return List.of(query("FormatEntity", "subsidiary"), query("CampaignEntity", "subsidiary"),
                query("UserRoleAssignmentEntity", "subsidiary"));
        if (parent instanceof UserEntity) {
            return List.of(query("EstablishmentEntity", "manager"), query("CampaignParticipantEntity", "user"),
                    query("UserRoleAssignmentEntity", "user"));
        }
        if (parent instanceof RoleEntity) return List.of(query("UserRoleAssignmentEntity", "role"),
                query("RoleCapabilityEntity", "role"));
        throw new IllegalArgumentException("Unsupported catalog parent type");
    }

    private String query(String entity, String reference) {
        return "select 1 from " + entity + " child where child.status = true and child." + reference + " = :parent";
    }
}
