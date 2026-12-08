package ec.com.smx.bkp.common.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.com.smx.bkp.country.entity.CountryEntity;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class CorporateAuditTest {
    @Test
    void creationAndModificationUseTrustedContextAndPreserveCreation() {
        CountryEntity country = new CountryEntity();
        Instant created = Instant.parse("2026-01-01T00:00:00Z");
        Instant modified = Instant.parse("2026-01-02T00:00:00Z");
        CorporateAudit.created(country, new CatalogContext(1, "creator", "127.0.0.1"), created);
        CorporateAudit.modified(country, new CatalogContext(1, "editor", "127.0.0.2"), modified);

        assertEquals(1, country.getCompanyCode());
        assertTrue(country.getStatus());
        assertEquals("creator", country.getCreatedByUser());
        assertEquals("127.0.0.1", country.getCreatedFromIp());
        assertEquals(created, country.getCreatedDate());
        assertEquals("editor", country.getLastModifiedByUser());
        assertEquals("127.0.0.2", country.getUpdatedFromIp());
        assertEquals(modified, CorporateAudit.response(country).lastModifiedDate());
    }
}
