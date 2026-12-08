package ec.com.smx.bkp.controller.role;

import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.role.service.IRoleCapabilityService;
import ec.com.smx.bkp.vo.role.RoleCapabilityCreateRequest;
import ec.com.smx.bkp.vo.role.RoleCapabilityResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated @RestController @Profile("CONSOLA")
@ConditionalOnProperty(name = "bkp.catalog.local-keycloak-enabled", havingValue = "true")
@RequestMapping("/api/v1/roles/{roleId}/capabilities")
public class RoleCapabilityController {
    private final IRoleCapabilityService service;
    private final CatalogAccess access;
    public RoleCapabilityController(IRoleCapabilityService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }
    @GetMapping public PagedModel<RoleCapabilityResponse> list(@PathVariable UUID roleId, Pageable page, HttpServletRequest request) {
        return new PagedModel<>(service.list(access.globalContext(request, true), roleId, page));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public RoleCapabilityResponse create(@PathVariable UUID roleId, @Valid @RequestBody RoleCapabilityCreateRequest body,
            HttpServletRequest request) {
        return service.create(access.globalContext(request, true), roleId, body);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID roleId, @PathVariable UUID id, @RequestParam @PositiveOrZero Integer version,
            HttpServletRequest request) {
        service.deactivate(access.globalContext(request, true), roleId, id, version);
    }
}
