package ec.com.smx.bkp.role.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.role.RoleCreateRequest;
import ec.com.smx.bkp.vo.role.RoleResponse;
import ec.com.smx.bkp.vo.role.RoleUpdateRequest;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Application contract for UUID based role operations. */
public interface IRoleService {
    Page<RoleResponse> list(CatalogContext context, Pageable pageable);
    RoleResponse get(CatalogContext context, UUID id);
    RoleResponse create(CatalogContext context, RoleCreateRequest request);
    RoleResponse update(CatalogContext context, UUID id, RoleUpdateRequest request);
    void deactivate(CatalogContext context, UUID id, Integer version);
}
