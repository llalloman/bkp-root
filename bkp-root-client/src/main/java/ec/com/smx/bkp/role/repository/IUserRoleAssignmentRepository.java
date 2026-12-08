package ec.com.smx.bkp.role.repository;

import ec.com.smx.bkp.role.entity.UserRoleAssignmentEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ec.com.smx.bkp.vo.role.RoleScope;

public interface IUserRoleAssignmentRepository {
    Page<UserRoleAssignmentEntity> findActiveByUser(UUID userId, Pageable pageable);
    Optional<UserRoleAssignmentEntity> findActive(UUID userId, UUID id);
    boolean existsActive(UUID userId, UUID roleId, RoleScope scope, UUID subsidiaryId);
    void save(UserRoleAssignmentEntity entity);
    void flush();
}
