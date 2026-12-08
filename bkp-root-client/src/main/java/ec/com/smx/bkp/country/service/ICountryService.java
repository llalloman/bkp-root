package ec.com.smx.bkp.country.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.country.CountryCreateRequest;
import ec.com.smx.bkp.vo.country.CountryUpdateRequest;
import ec.com.smx.bkp.vo.country.CountryResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Application contract for country. */
public interface ICountryService {
    Page<CountryResponse> list(CatalogContext context, Pageable pageable);
    CountryResponse get(CatalogContext context, UUID id);
    CountryResponse create(CatalogContext context, CountryCreateRequest request);
    CountryResponse update(CatalogContext context, UUID id, CountryUpdateRequest request);
    void deactivate(CatalogContext context, UUID id, Integer version);
}
