package ec.com.smx.bkp.user.service;

import ec.com.kruger.spring.service.jpa.v3.BaseService;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.user.entity.UserEntity;
import ec.com.smx.bkp.user.repository.IUserRepository;
import ec.com.smx.bkp.vo.user.UserCreateRequest;
import ec.com.smx.bkp.vo.user.UserResponse;
import ec.com.smx.bkp.vo.user.UserUpdateRequest;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** User profile use cases with corporate auditing and UUID identifiers. */
@Service
@Transactional(readOnly = true)
public class UserService extends BaseService<UserEntity, IUserRepository> implements IUserService {
    private final CatalogDependencyGuard dependencyGuard;
    private final Clock clock;

    @Autowired
    public UserService(IUserRepository repository, CatalogDependencyGuard dependencyGuard) {
        this(repository, dependencyGuard, Clock.systemUTC());
    }

    UserService(IUserRepository repository, CatalogDependencyGuard dependencyGuard, Clock clock) {
        super(repository);
        this.dependencyGuard = dependencyGuard;
        this.clock = clock;
    }

    @Override
    public Page<UserResponse> list(CatalogContext context, Pageable pageable) {
        return repository.findActive(context.companyCode(), pageable).map(this::toResponse);
    }

    @Override
    public UserResponse get(CatalogContext context, UUID id) {
        return toResponse(find(context, id));
    }

    @Override
    @Transactional
    public UserResponse create(CatalogContext context, UserCreateRequest request) {
        if (request.identitySubject() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identity is assigned only from a verified login");
        }
        UserEntity entity = new UserEntity();
        entity.setUsername(request.username());
        entity.setEmail(request.email());
        entity.setName(request.name());
        entity.setBusy(request.busy());
        CorporateAudit.created(entity, context, Instant.now(clock));
        repository.save(entity);
        return toResponse(entity);
    }

    @Override
    @Transactional
    public UserResponse update(CatalogContext context, UUID id, UserUpdateRequest request) {
        UserEntity entity = find(context, id);
        checkVersion(entity, request.version());
        entity.setUsername(request.username());
        entity.setEmail(request.email());
        entity.setName(request.name());
        entity.setBusy(request.busy());
        if (request.identitySubject() != null && !Objects.equals(entity.getIdentitySubject(), request.identitySubject())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identity cannot be changed through user update");
        }
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
        repository.flush();
        return toResponse(entity);
    }

    @Override
    @Transactional
    public void deactivate(CatalogContext context, UUID id, Integer version) {
        UserEntity entity = find(context, id);
        dependencyGuard.lockParent(entity);
        checkVersion(entity, version);
        dependencyGuard.assertNoActiveDependents(entity);
        entity.setStatus(false);
        CorporateAudit.modified(entity, context, Instant.now(clock));
        repository.update(entity);
    }

    private UserEntity find(CatalogContext context, UUID id) {
        return repository.findActiveById(id, context.companyCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private void checkVersion(UserEntity entity, Integer requestedVersion) {
        if (requestedVersion == null || !Objects.equals(entity.getVersion(), requestedVersion)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User was modified; reload and retry");
        }
    }

    private UserResponse toResponse(UserEntity entity) {
        return new UserResponse(entity.getId(), entity.getVersion(), entity.getUsername(), entity.getEmail(),
                entity.getName(), entity.getBusy(), entity.getIdentitySubject(), CorporateAudit.response(entity));
    }
}
