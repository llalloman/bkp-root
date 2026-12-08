package ec.com.smx.bkp.controller.country;

import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.country.service.ICountryService;
import ec.com.smx.bkp.vo.country.CountryCreateRequest;
import ec.com.smx.bkp.vo.country.CountryUpdateRequest;
import ec.com.smx.bkp.vo.country.CountryResponse;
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

/** REST operations for country. */
@Validated
@Tag(name = "Countries")
@RestController
@RequestMapping("/api/v1/countries")
public class CountryController {
    private final ICountryService service;
    private final CatalogAccess access;

    public CountryController(ICountryService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }

    @Operation(operationId = "listCountries", summary = "List country records")
    @GetMapping
    public PagedModel<CountryResponse> list(Pageable pageable, HttpServletRequest request) {
        return new PagedModel<>(service.list(access.globalContext(request, false), pageable));
    }

    @Operation(operationId = "getCountry", summary = "Get a country by ID")
    @GetMapping("/{id}")
    public CountryResponse get(@PathVariable UUID id, HttpServletRequest request) {
        return service.get(access.globalContext(request, false), id);
    }

    @Operation(operationId = "createCountry", summary = "Create a country")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CountryResponse create(@Valid @RequestBody CountryCreateRequest body, HttpServletRequest request) {
        return service.create(access.globalContext(request, true), body);
    }

    @Operation(operationId = "updateCountry", summary = "Update a country")
    @PutMapping("/{id}")
    public CountryResponse update(@PathVariable UUID id, @Valid @RequestBody CountryUpdateRequest body,
            HttpServletRequest request) {
        return service.update(access.globalContext(request, true), id, body);
    }

    @Operation(operationId = "deactivateCountry", summary = "Deactivate a country")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id, @RequestParam @PositiveOrZero Integer version, HttpServletRequest request) {
        service.deactivate(access.globalContext(request, true), id, version);
    }
}
