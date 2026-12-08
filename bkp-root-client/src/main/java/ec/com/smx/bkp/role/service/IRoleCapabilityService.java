package ec.com.smx.bkp.role.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.role.RoleCapabilityCreateRequest;
import ec.com.smx.bkp.vo.role.RoleCapabilityResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRoleCapabilityService {
    Page<RoleCapabilityResponse> list(CatalogContext context, UUID roleId, Pageable pageable);
    RoleCapabilityResponse create(CatalogContext context, UUID roleId, RoleCapabilityCreateRequest request);
    void deactivate(CatalogContext context, UUID roleId, UUID id, Integer version);
}
