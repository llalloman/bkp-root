package ec.com.smx.bkp.controller.city;

import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.city.service.ICityService;
import ec.com.smx.bkp.vo.city.CityCreateRequest;
import ec.com.smx.bkp.vo.city.CityUpdateRequest;
import ec.com.smx.bkp.vo.city.CityResponse;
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

/** REST operations for city. */
@Validated
@Tag(name = "Cities")
@RestController
@RequestMapping("/api/v1/cities")
public class CityController {
    private final ICityService service;
    private final CatalogAccess access;

    public CityController(ICityService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }

    @Operation(operationId = "listCities", summary = "List city records")
    @GetMapping
    public PagedModel<CityResponse> list(Pageable pageable, HttpServletRequest request) {
        return new PagedModel<>(service.list(access.globalContext(request, true), pageable));
    }

    @Operation(operationId = "getCity", summary = "Get a city by ID")
    @GetMapping("/{id}")
    public CityResponse get(@PathVariable UUID id, HttpServletRequest request) {
        return service.get(access.globalContext(request, true), id);
    }

    @Operation(operationId = "createCity", summary = "Create a city")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CityResponse create(@Valid @RequestBody CityCreateRequest body, HttpServletRequest request) {
        return service.create(access.globalContext(request, true), body);
    }

    @Operation(operationId = "updateCity", summary = "Update a city")
    @PutMapping("/{id}")
    public CityResponse update(@PathVariable UUID id, @Valid @RequestBody CityUpdateRequest body,
            HttpServletRequest request) {
        return service.update(access.globalContext(request, true), id, body);
    }

    @Operation(operationId = "deactivateCity", summary = "Deactivate a city")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id, @RequestParam @PositiveOrZero Integer version, HttpServletRequest request) {
        service.deactivate(access.globalContext(request, true), id, version);
    }
}
