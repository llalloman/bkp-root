package ec.com.smx.bkp.region.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.region.RegionCreateRequest;
import ec.com.smx.bkp.vo.region.RegionResponse;
import ec.com.smx.bkp.vo.region.RegionUpdateRequest;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Application contract for UUID based region operations. */
public interface IRegionService {
    Page<RegionResponse> list(CatalogContext context, Pageable pageable);
    RegionResponse get(CatalogContext context, UUID id);
    RegionResponse create(CatalogContext context, RegionCreateRequest request);
    RegionResponse update(CatalogContext context, UUID id, RegionUpdateRequest request);
    void deactivate(CatalogContext context, UUID id, Integer version);
}
