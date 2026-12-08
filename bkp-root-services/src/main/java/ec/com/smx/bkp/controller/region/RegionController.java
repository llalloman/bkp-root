package ec.com.smx.bkp.controller.region;

import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.region.service.IRegionService;
import ec.com.smx.bkp.vo.region.RegionCreateRequest;
import ec.com.smx.bkp.vo.region.RegionUpdateRequest;
import ec.com.smx.bkp.vo.region.RegionResponse;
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

/** REST operations for region. */
@Validated
@Tag(name = "Regions")
@RestController
@RequestMapping("/api/v1/regions")
public class RegionController {
    private final IRegionService service;
    private final CatalogAccess access;

    public RegionController(IRegionService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }

    @Operation(operationId = "listRegions", summary = "List region records")
    @GetMapping
    public PagedModel<RegionResponse> list(Pageable pageable, HttpServletRequest request) {
        return new PagedModel<>(service.list(access.globalContext(request, true), pageable));
    }

    @Operation(operationId = "getRegion", summary = "Get a region by ID")
    @GetMapping("/{id}")
    public RegionResponse get(@PathVariable UUID id, HttpServletRequest request) {
        return service.get(access.globalContext(request, true), id);
    }

    @Operation(operationId = "createRegion", summary = "Create a region")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegionResponse create(@Valid @RequestBody RegionCreateRequest body, HttpServletRequest request) {
        return service.create(access.globalContext(request, true), body);
    }

    @Operation(operationId = "updateRegion", summary = "Update a region")
    @PutMapping("/{id}")
    public RegionResponse update(@PathVariable UUID id, @Valid @RequestBody RegionUpdateRequest body,
            HttpServletRequest request) {
        return service.update(access.globalContext(request, true), id, body);
    }

    @Operation(operationId = "deactivateRegion", summary = "Deactivate a region")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id, @RequestParam @PositiveOrZero Integer version, HttpServletRequest request) {
        service.deactivate(access.globalContext(request, true), id, version);
    }
}
