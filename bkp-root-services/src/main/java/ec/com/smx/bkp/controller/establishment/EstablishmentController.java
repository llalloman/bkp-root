package ec.com.smx.bkp.controller.establishment;

import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.establishment.service.IEstablishmentService;
import ec.com.smx.bkp.vo.establishment.EstablishmentCreateRequest;
import ec.com.smx.bkp.vo.establishment.EstablishmentUpdateRequest;
import ec.com.smx.bkp.vo.establishment.EstablishmentResponse;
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

/** REST operations for establishment. */
@Validated
@Tag(name = "Establishments")
@RestController
@RequestMapping("/api/v1/establishments")
public class EstablishmentController {
    private final IEstablishmentService service;
    private final CatalogAccess access;

    public EstablishmentController(IEstablishmentService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }

    @Operation(operationId = "listEstablishments", summary = "List establishment records")
    @GetMapping
    public PagedModel<EstablishmentResponse> list(Pageable pageable, HttpServletRequest request) {
        return new PagedModel<>(service.list(access.globalContext(request, true), pageable));
    }

    @Operation(operationId = "getEstablishment", summary = "Get a establishment by ID")
    @GetMapping("/{id}")
    public EstablishmentResponse get(@PathVariable UUID id, HttpServletRequest request) {
        return service.get(access.globalContext(request, true), id);
    }

    @Operation(operationId = "createEstablishment", summary = "Create a establishment")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EstablishmentResponse create(@Valid @RequestBody EstablishmentCreateRequest body, HttpServletRequest request) {
        return service.create(access.globalContext(request, true), body);
    }

    @Operation(operationId = "updateEstablishment", summary = "Update a establishment")
    @PutMapping("/{id}")
    public EstablishmentResponse update(@PathVariable UUID id, @Valid @RequestBody EstablishmentUpdateRequest body,
            HttpServletRequest request) {
        return service.update(access.globalContext(request, true), id, body);
    }

    @Operation(operationId = "deactivateEstablishment", summary = "Deactivate a establishment")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id, @RequestParam @PositiveOrZero Integer version, HttpServletRequest request) {
        service.deactivate(access.globalContext(request, true), id, version);
    }
}
