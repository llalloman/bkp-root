package ec.com.smx.bkp.controller.subsidiary;

import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.subsidiary.service.ISubsidiaryService;
import ec.com.smx.bkp.vo.subsidiary.SubsidiaryCreateRequest;
import ec.com.smx.bkp.vo.subsidiary.SubsidiaryResponse;
import ec.com.smx.bkp.vo.subsidiary.SubsidiaryUpdateRequest;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated @RestController @Profile("CONSOLA")
@ConditionalOnProperty(name = "bkp.catalog.local-keycloak-enabled", havingValue = "true")
@RequestMapping("/api/v1/subsidiaries")
public class SubsidiaryController {
    private final ISubsidiaryService service;
    private final CatalogAccess access;
    public SubsidiaryController(ISubsidiaryService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }
    @GetMapping public PagedModel<SubsidiaryResponse> list(@RequestParam UUID enterpriseId, Pageable page, HttpServletRequest request) {
        return new PagedModel<>(service.list(access.globalContext(request, true), enterpriseId, page));
    }
    @GetMapping("/{id}") public SubsidiaryResponse get(@PathVariable UUID id, HttpServletRequest request) {
        return service.get(access.globalContext(request, true), id);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public SubsidiaryResponse create(@Valid @RequestBody SubsidiaryCreateRequest body, HttpServletRequest request) {
        return service.create(access.globalContext(request, true), body);
    }
    @PutMapping("/{id}") public SubsidiaryResponse update(@PathVariable UUID id,
            @Valid @RequestBody SubsidiaryUpdateRequest body, HttpServletRequest request) {
        return service.update(access.globalContext(request, true), id, body);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id, @RequestParam @PositiveOrZero Integer version, HttpServletRequest request) {
        service.deactivate(access.globalContext(request, true), id, version);
    }
}
