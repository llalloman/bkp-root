package ec.com.smx.bkp.city.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.city.CityCreateRequest;
import ec.com.smx.bkp.vo.city.CityResponse;
import ec.com.smx.bkp.vo.city.CityUpdateRequest;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Application contract for UUID based city operations. */
public interface ICityService {
    Page<CityResponse> list(CatalogContext context, Pageable pageable);
    CityResponse get(CatalogContext context, UUID id);
    CityResponse create(CatalogContext context, CityCreateRequest request);
    CityResponse update(CatalogContext context, UUID id, CityUpdateRequest request);
    void deactivate(CatalogContext context, UUID id, Integer version);
}
