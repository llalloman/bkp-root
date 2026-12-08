package ec.com.smx.bkp.role.repository;

import ec.com.smx.bkp.role.entity.RoleCapabilityEntity;
import ec.com.smx.bkp.vo.role.Capability;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRoleCapabilityRepository {
    Page<RoleCapabilityEntity> findActiveByRole(UUID roleId, Pageable pageable);
    Optional<RoleCapabilityEntity> findActive(UUID roleId, UUID id);
    boolean existsActive(UUID roleId, Capability capability);
    void save(RoleCapabilityEntity entity);
    void flush();
}
