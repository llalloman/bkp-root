package ec.com.smx.bkp.common.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import ec.com.smx.bkp.city.entity.CityEntity;
import ec.com.smx.bkp.country.entity.CountryEntity;
import ec.com.smx.bkp.enterprise.entity.EnterpriseEntity;
import ec.com.smx.bkp.format.entity.FormatEntity;
import ec.com.smx.bkp.region.entity.RegionEntity;
import ec.com.smx.bkp.user.entity.UserEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class CatalogDependencyGuardTest {
    @Mock private EntityManager entityManager;
    @Mock private TypedQuery<Integer> query;

    static Stream<Arguments> parentsAndDependencies() {
        return Stream.of(
                Arguments.of(new CountryEntity(), List.of("EnterpriseEntity.country", "RegionEntity.country", "CityEntity.country")),
                Arguments.of(new EnterpriseEntity(), List.of("FormatEntity.enterprise", "RoleEntity.enterprise", "EstablishmentEntity.enterprise")),
                Arguments.of(new RegionEntity(), List.of("CityEntity.region", "EstablishmentEntity.region")),
                Arguments.of(new CityEntity(), List.of("EstablishmentEntity.city")),
                Arguments.of(new FormatEntity(), List.of("EstablishmentEntity.format")),
                Arguments.of(new UserEntity(), List.of("EstablishmentEntity.manager")));
    }

    @ParameterizedTest
    @MethodSource("parentsAndDependencies")
    void checksEveryDirectRelationship(BookingAuditableEntity parent, List<String> dependencies) {
        when(entityManager.createQuery(anyString(), eq(Integer.class))).thenReturn(query);
        when(query.setParameter("parent", parent)).thenReturn(query);
        when(query.setMaxResults(1)).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        new CatalogDependencyGuard(entityManager).assertNoActiveDependents(parent);

        for (String dependency : dependencies) {
            String[] parts = dependency.split("\\.");
            verify(entityManager).createQuery("select 1 from " + parts[0]
                    + " child where child.status = true and child." + parts[1] + " = :parent", Integer.class);
        }
    }

    @Test
    void rejectsDeactivationWhenAnActiveDependentExists() {
        CountryEntity parent = new CountryEntity();
        when(entityManager.createQuery(anyString(), eq(Integer.class))).thenReturn(query);
        when(query.setParameter("parent", parent)).thenReturn(query);
        when(query.setMaxResults(1)).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of(1));

        var error = assertThrows(ResponseStatusException.class,
                () -> new CatalogDependencyGuard(entityManager).assertNoActiveDependents(parent));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void refreshesAndLocksParentBeforeCheckingItsState() {
        CountryEntity parent = new CountryEntity();
        parent.setStatus(true);
        new CatalogDependencyGuard(entityManager).lockParent(parent);
        verify(entityManager).refresh(parent, LockModeType.PESSIMISTIC_WRITE);
    }
}
