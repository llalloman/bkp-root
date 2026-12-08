package ec.com.smx.bkp.controller.role;

import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.role.service.IRoleService;
import ec.com.smx.bkp.vo.role.RoleCreateRequest;
import ec.com.smx.bkp.vo.role.RoleUpdateRequest;
import ec.com.smx.bkp.vo.role.RoleResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST operations for role. */
@Validated
@Tag(name = "Roles")
@RestController
@RequestMapping("/api/v1/roles")
public class RoleController {
    private final IRoleService service;
    private final CatalogAccess access;

    public RoleController(IRoleService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }

    @Operation(operationId = "listRoles", summary = "List role records")
    @GetMapping
    public PagedModel<RoleResponse> list(Pageable pageable, HttpServletRequest request) {
        return new PagedModel<>(service.list(access.globalContext(request, true), pageable));
    }

    @Operation(operationId = "getRole", summary = "Get a role by ID")
    @GetMapping("/{id}")
    public RoleResponse get(@PathVariable UUID id, HttpServletRequest request) {
        return service.get(access.globalContext(request, true), id);
    }

    @Operation(operationId = "createRole", summary = "Create a role")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoleResponse create(@Valid @RequestBody RoleCreateRequest body, HttpServletRequest request) {
        return service.create(access.globalContext(request, true), body);
    }

    @Operation(operationId = "updateRole", summary = "Update a role")
    @PutMapping("/{id}")
    public RoleResponse update(@PathVariable UUID id, @Valid @RequestBody RoleUpdateRequest body,
            HttpServletRequest request) {
        return service.update(access.globalContext(request, true), id, body);
    }

    @Operation(operationId = "deactivateRole", summary = "Deactivate a role")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id, @RequestParam @PositiveOrZero Integer version, HttpServletRequest request) {
        service.deactivate(access.globalContext(request, true), id, version);
    }
}
