package ec.com.smx.bkp.user.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.user.UserCreateRequest;
import ec.com.smx.bkp.vo.user.UserResponse;
import ec.com.smx.bkp.vo.user.UserUpdateRequest;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Application contract for UUID based user profile operations. */
public interface IUserService {
    Page<UserResponse> list(CatalogContext context, Pageable pageable);
    UserResponse get(CatalogContext context, UUID id);
    UserResponse create(CatalogContext context, UserCreateRequest request);
    UserResponse update(CatalogContext context, UUID id, UserUpdateRequest request);
    void deactivate(CatalogContext context, UUID id, Integer version);
}
