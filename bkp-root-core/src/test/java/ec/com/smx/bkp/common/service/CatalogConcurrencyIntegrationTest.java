package ec.com.smx.bkp.common.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.com.smx.bkp.AppBkpRootTestSpringBoot;
import ec.com.smx.bkp.country.entity.CountryEntity;
import ec.com.smx.bkp.country.service.ICountryService;
import ec.com.smx.bkp.city.entity.CityEntity;
import ec.com.smx.bkp.enterprise.entity.EnterpriseEntity;
import ec.com.smx.bkp.establishment.entity.EstablishmentEntity;
import ec.com.smx.bkp.format.entity.FormatEntity;
import ec.com.smx.bkp.region.entity.RegionEntity;
import ec.com.smx.bkp.role.entity.RoleEntity;
import ec.com.smx.bkp.user.entity.UserEntity;
import ec.com.smx.bkp.vo.country.CountryUpdateRequest;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.sql.SQLException;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import javax.sql.DataSource;

/** Exercises real JPA locks against an isolated in-memory database. */
@SpringBootTest(classes = AppBkpRootTestSpringBoot.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:catalog_concurrency;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=5000",
        "spring.jpa.properties.hibernate.hbm2ddl.auto=create-drop",
        "spring.jpa.properties.hibernate.hbm2ddl.halt_on_error=true"
})
class CatalogConcurrencyIntegrationTest {
    @Autowired private EntityManager entityManager;
    @Autowired private PlatformTransactionManager transactionManager;
    @Autowired private CatalogDependencyGuard guard;
    @Autowired private ICountryService countryService;
    @Autowired private DataSource dataSource;

    private final CatalogContext context = new CatalogContext(1, "lock-test", "127.0.0.1");

    @Test
    void catalogForeignKeysDoNotDependOnCorporateUsers() throws SQLException {
        try (var connection = dataSource.getConnection()) {
            for (String table : new String[] {"SSBKPTPAIS", "SSBKPTEMPRESA", "SSBKPTREGION", "SSBKPTCIUDAD",
                    "SSBKPTFORMATO", "SSBKPTUSUARIO", "SSBKPTROL", "SSBKPTESTABLECIMIENTO"}) {
                try (var tables = connection.getMetaData().getTables(null, "PUBLIC", table, new String[] {"BASE TABLE", "TABLE"})) {
                    assertTrue(tables.next(), () -> table + " was not created");
                }
                try (var foreignKeys = connection.getMetaData().getImportedKeys(null, "PUBLIC", table)) {
                    while (foreignKeys.next()) {
                        assertTrue(!"KSSEGTUSER".equalsIgnoreCase(foreignKeys.getString("PKTABLE_NAME")),
                                () -> table + " still references KSSEGTUSER");
                    }
                }
            }
        }
    }

    @Test
    void committedActiveChildPreventsConcurrentParentDeactivation() throws Exception {
        UUID countryId = newCountry();
        CountDownLatch childHasLock = new CountDownLatch(1);
        CountDownLatch releaseChild = new CountDownLatch(1);
        CountDownLatch parentAttemptingLock = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<?> child = executor.submit(() -> tx().executeWithoutResult(status -> {
                CountryEntity country = entityManager.find(CountryEntity.class, countryId);
                guard.lockActiveReferences(country);
                RegionEntity region = new RegionEntity();
                region.setName("region-" + UUID.randomUUID());
                region.setCountry(country);
                CorporateAudit.created(region, context, Instant.now());
                entityManager.persist(region);
                entityManager.flush();
                childHasLock.countDown();
                await(releaseChild);
            }));
            assertTrue(childHasLock.await(10, TimeUnit.SECONDS));
            Future<HttpStatus> parent = executor.submit(() -> {
                try {
                    tx().executeWithoutResult(status -> {
                        CountryEntity country = entityManager.find(CountryEntity.class, countryId);
                        parentAttemptingLock.countDown();
                        guard.lockParent(country);
                        guard.assertNoActiveDependents(country);
                        country.setStatus(false);
                    });
                    return HttpStatus.NO_CONTENT;
                } catch (ResponseStatusException ex) {
                    return HttpStatus.valueOf(ex.getStatusCode().value());
                }
            });
            assertTrue(parentAttemptingLock.await(10, TimeUnit.SECONDS));
            try {
                assertThrows(TimeoutException.class, () -> parent.get(200, TimeUnit.MILLISECONDS));
            } finally {
                releaseChild.countDown();
            }
            child.get(10, TimeUnit.SECONDS);
            assertEquals(HttpStatus.CONFLICT, parent.get(10, TimeUnit.SECONDS));
        }
    }

    @Test
    void inactiveParentCannotBeUsedForANewChild() {
        UUID countryId = newCountry();
        tx().executeWithoutResult(status -> entityManager.find(CountryEntity.class, countryId).setStatus(false));
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> tx().executeWithoutResult(status -> {
            CountryEntity country = entityManager.find(CountryEntity.class, countryId);
            guard.lockActiveReferences(country);
        }));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void concurrentChildIsRejectedAfterParentDeactivationCommits() throws Exception {
        UUID countryId = newCountry();
        CountDownLatch parentHasLock = new CountDownLatch(1);
        CountDownLatch childAttemptingLock = new CountDownLatch(1);
        CountDownLatch releaseParent = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<?> parent = executor.submit(() -> tx().executeWithoutResult(status -> {
                CountryEntity country = entityManager.find(CountryEntity.class, countryId);
                guard.lockParent(country);
                country.setStatus(false);
                parentHasLock.countDown();
                await(releaseParent);
            }));
            assertTrue(parentHasLock.await(10, TimeUnit.SECONDS));
            Future<HttpStatus> child = executor.submit(() -> {
                try {
                    tx().executeWithoutResult(status -> {
                        CountryEntity country = entityManager.find(CountryEntity.class, countryId);
                        childAttemptingLock.countDown();
                        guard.lockActiveReferences(country);
                    });
                    return HttpStatus.CREATED;
                } catch (ResponseStatusException ex) {
                    return HttpStatus.valueOf(ex.getStatusCode().value());
                }
            });
            assertTrue(childAttemptingLock.await(10, TimeUnit.SECONDS));
            try {
                assertThrows(TimeoutException.class, () -> child.get(200, TimeUnit.MILLISECONDS));
            } finally {
                releaseParent.countDown();
            }
            parent.get(10, TimeUnit.SECONDS);
            assertEquals(HttpStatus.BAD_REQUEST, child.get(10, TimeUnit.SECONDS));
        }
    }

    @Test
    void staleVersionIsRejectedAfterAnotherUpdate() {
        UUID id = newCountry();
        int version = tx().execute(status -> entityManager.find(CountryEntity.class, id).getVersion());
        var request = new CountryUpdateRequest(version, "Updated", "CO", "+57");
        countryService.update(context, id, request);
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> countryService.update(context, id, request));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void allEightEntitiesPersistWithUuidAndActiveDependentsBlockParents() {
        UUID countryId = newCountry();
        tx().executeWithoutResult(status -> {
            CountryEntity country = entityManager.find(CountryEntity.class, countryId);
            RegionEntity region = new RegionEntity();
            region.setName("region-" + UUID.randomUUID());
            region.setCountry(country);
            persist(region);
            CityEntity city = new CityEntity();
            city.setName("city");
            city.setCountry(country);
            city.setRegion(region);
            persist(city);
            EnterpriseEntity enterprise = new EnterpriseEntity();
            enterprise.setCompanyName("enterprise-" + UUID.randomUUID());
            enterprise.setCountry(country);
            enterprise.setPhone("123");
            enterprise.setComplaintsLimitAnswerTime(1);
            enterprise.setGoalSurveys(1);
            enterprise.setNpsGoalEnterprise(1);
            enterprise.setNpsGoalEstablishment(1);
            persist(enterprise);
            FormatEntity format = new FormatEntity();
            format.setName("format-" + UUID.randomUUID());
            format.setEnterprise(enterprise);
            format.setGoalComplaints(1);
            format.setGoalCongratulations(1);
            format.setGoalSurveys(1);
            persist(format);
            RoleEntity role = new RoleEntity();
            role.setRoleName("role");
            role.setEnterprise(enterprise);
            persist(role);
            UserEntity user = new UserEntity();
            user.setUsername("user-" + UUID.randomUUID());
            user.setEmail(UUID.randomUUID() + "@example.test");
            user.setName("User");
            user.setBusy(false);
            user.setIdentitySubject("keycloak-test-" + UUID.randomUUID());
            persist(user);
            EstablishmentEntity establishment = new EstablishmentEntity();
            establishment.setName("establishment-" + UUID.randomUUID());
            establishment.setCode(UUID.randomUUID().toString());
            establishment.setAddress("address");
            establishment.setRegionName("region");
            establishment.setCity(city);
            establishment.setRegion(region);
            establishment.setEnterprise(enterprise);
            establishment.setFormat(format);
            establishment.setManager(user);
            persist(establishment);
            entityManager.flush();

            assertTrue(Stream.of(country, region, city, enterprise, format, role, user, establishment)
                    .allMatch(entity -> entity.getId() != null && entity.getId().version() == 7));
            for (var parent : new ec.com.smx.bkp.common.entity.BookingAuditableEntity[]
                    {country, region, city, enterprise, format, user}) {
                assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                        () -> guard.assertNoActiveDependents(parent)).getStatusCode());
            }
        });
    }

    private void persist(ec.com.smx.bkp.common.entity.BookingAuditableEntity entity) {
        CorporateAudit.created(entity, context, Instant.now());
        entityManager.persist(entity);
    }

    private UUID newCountry() {
        return tx().execute(status -> {
            CountryEntity country = CountryEntity.builder().name("country-" + UUID.randomUUID())
                    .code("CO").phoneCode("+57").build();
            CorporateAudit.created(country, context, Instant.now());
            entityManager.persist(country);
            entityManager.flush();
            return country.getId();
        });
    }

    private TransactionTemplate tx() {
        return new TransactionTemplate(transactionManager);
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting for the other transaction");
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(ex);
        }
    }
}
