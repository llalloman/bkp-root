package ec.com.smx.bkp.role.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.role.UserRoleAssignmentCreateRequest;
import ec.com.smx.bkp.vo.role.UserRoleAssignmentResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IUserRoleAssignmentService {
    Page<UserRoleAssignmentResponse> list(CatalogContext context, UUID userId, Pageable pageable);
    UserRoleAssignmentResponse create(CatalogContext context, UUID userId, UserRoleAssignmentCreateRequest request);
    void deactivate(CatalogContext context, UUID userId, UUID id, Integer version);
}
