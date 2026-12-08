package ec.com.smx.bkp.controller.enterprise;

import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.enterprise.service.IEnterpriseService;
import ec.com.smx.bkp.vo.enterprise.EnterpriseCreateRequest;
import ec.com.smx.bkp.vo.enterprise.EnterpriseUpdateRequest;
import ec.com.smx.bkp.vo.enterprise.EnterpriseResponse;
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

/** REST operations for enterprise. */
@Validated
@Tag(name = "Enterprises")
@RestController
@RequestMapping("/api/v1/enterprises")
public class EnterpriseController {
    private final IEnterpriseService service;
    private final CatalogAccess access;

    public EnterpriseController(IEnterpriseService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }

    @Operation(operationId = "listEnterprises", summary = "List enterprise records")
    @GetMapping
    public PagedModel<EnterpriseResponse> list(Pageable pageable, HttpServletRequest request) {
        return new PagedModel<>(service.list(access.globalContext(request, true), pageable));
    }

    @Operation(operationId = "getEnterprise", summary = "Get a enterprise by ID")
    @GetMapping("/{id}")
    public EnterpriseResponse get(@PathVariable UUID id, HttpServletRequest request) {
        return service.get(access.globalContext(request, true), id);
    }

    @Operation(operationId = "createEnterprise", summary = "Create a enterprise")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnterpriseResponse create(@Valid @RequestBody EnterpriseCreateRequest body, HttpServletRequest request) {
        return service.create(access.globalContext(request, true), body);
    }

    @Operation(operationId = "updateEnterprise", summary = "Update a enterprise")
    @PutMapping("/{id}")
    public EnterpriseResponse update(@PathVariable UUID id, @Valid @RequestBody EnterpriseUpdateRequest body,
            HttpServletRequest request) {
        return service.update(access.globalContext(request, true), id, body);
    }

    @Operation(operationId = "deactivateEnterprise", summary = "Deactivate a enterprise")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id, @RequestParam @PositiveOrZero Integer version, HttpServletRequest request) {
        service.deactivate(access.globalContext(request, true), id, version);
    }
}
