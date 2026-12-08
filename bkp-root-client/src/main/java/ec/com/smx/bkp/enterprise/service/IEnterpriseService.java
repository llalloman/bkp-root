package ec.com.smx.bkp.enterprise.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.enterprise.EnterpriseCreateRequest;
import ec.com.smx.bkp.vo.enterprise.EnterpriseResponse;
import ec.com.smx.bkp.vo.enterprise.EnterpriseUpdateRequest;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Application contract for UUID based enterprise operations. */
public interface IEnterpriseService {
    Page<EnterpriseResponse> list(CatalogContext context, Pageable pageable);
    EnterpriseResponse get(CatalogContext context, UUID id);
    EnterpriseResponse create(CatalogContext context, EnterpriseCreateRequest request);
    EnterpriseResponse update(CatalogContext context, UUID id, EnterpriseUpdateRequest request);
    void deactivate(CatalogContext context, UUID id, Integer version);
}
