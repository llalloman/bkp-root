package ec.com.smx.bkp.country.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.country.entity.CountryEntity;
import ec.com.smx.bkp.country.repository.ICountryRepository;
import ec.com.smx.bkp.vo.country.CountryUpdateRequest;
import ec.com.smx.bkp.vo.country.CountryCreateRequest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class CountryServiceTest {
    @Mock private ICountryRepository repository;
    @Mock private CatalogDependencyGuard dependencyGuard;
    private final CatalogContext context = new CatalogContext(1, "editor", "127.0.0.1");
    private final Instant now = Instant.parse("2026-12-01T12:00:00Z");

    private CountryService service() {
        return new CountryService(repository, dependencyGuard, Clock.fixed(now, ZoneOffset.UTC));
    }

    @Test
    void createUsesGlobalContextAndDoesNotRequireLegacyIdentifier() {
        service().create(context, new CountryCreateRequest("Colombia", "CO", "+57"));

        ArgumentCaptor<CountryEntity> captor = ArgumentCaptor.forClass(CountryEntity.class);
        verify(repository).save(captor.capture());
        verify(repository).flush();
        CountryEntity country = captor.getValue();
        assertNull(country.getCompanyCode());
        assertEquals("editor", country.getCreatedByUser());
        assertEquals(now, country.getCreatedDate());
        assertTrue(country.getStatus());
    }

    @Test
    void deactivateChangesStatusAndAuditWithinCompany() {
        UUID id = UUID.randomUUID();
        CountryEntity country = new CountryEntity();
        country.setCountryId(id);
        country.setStatus(true);
        country.setVersion(2);
        when(repository.findActiveById(id)).thenReturn(Optional.of(country));

        service().deactivate(context, id, 2);

        assertFalse(country.getStatus());
        assertEquals("editor", country.getLastModifiedByUser());
        assertEquals(now, country.getLastModifiedDate());
        verify(repository).update(country);
    }

    @Test
    void deactivateRejectsActiveDependentsWithoutChangingStatus() {
        UUID id = UUID.randomUUID();
        CountryEntity country = new CountryEntity();
        country.setStatus(true);
        country.setVersion(2);
        when(repository.findActiveById(id)).thenReturn(Optional.of(country));
        doThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Active dependent records exist"))
                .when(dependencyGuard).assertNoActiveDependents(country);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service().deactivate(context, id, 2));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertTrue(country.getStatus());
        verify(dependencyGuard).lockParent(country);
        verify(repository, never()).update(country);
    }

    @Test
    void updateRejectsStaleVersionWithoutWriting() {
        UUID id = UUID.randomUUID();
        CountryEntity country = new CountryEntity();
        country.setVersion(2);
        when(repository.findActiveById(id)).thenReturn(Optional.of(country));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service().update(context, id, new CountryUpdateRequest(1, "Name", "CO", "+57")));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(repository, never()).update(country);
        verify(repository, never()).flush();
    }
}
