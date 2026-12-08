package ec.com.smx.bkp.controller.campaign;

import ec.com.smx.bkp.campaign.service.ICampaignService;
import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.vo.campaign.CampaignCreateRequest;
import ec.com.smx.bkp.vo.campaign.CampaignResponse;
import ec.com.smx.bkp.vo.campaign.CampaignUpdateRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/** Personal draft API for authenticated users with internal campaign permissions. */
@Validated
@RestController
@Profile("CONSOLA")
@ConditionalOnProperty(name = "bkp.catalog.local-keycloak-enabled", havingValue = "true")
@RequestMapping("/api/v1/campaigns")
public class CampaignController {
    private final ICampaignService service;
    private final CatalogAccess access;
    public CampaignController(ICampaignService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }
    @GetMapping public PagedModel<CampaignResponse> list(Pageable page,
            @RequestParam(required = false) @Size(max = 200) String search, HttpServletRequest request) {
        return new PagedModel<>(service.list(access.globalContext(request, false), search, page));
    }
    @GetMapping("/{id}") public CampaignResponse get(@PathVariable UUID id, HttpServletRequest request) {
        return service.get(access.globalContext(request, false), id);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public CampaignResponse create(@Valid @RequestBody CampaignCreateRequest body, HttpServletRequest request) {
        return service.create(access.globalContext(request, false), body);
    }
    @PutMapping("/{id}") public CampaignResponse update(@PathVariable UUID id,
            @Valid @RequestBody CampaignUpdateRequest body, HttpServletRequest request) {
        return service.update(access.globalContext(request, false), id, body);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id, @RequestParam @PositiveOrZero Integer version, HttpServletRequest request) {
        service.deactivate(access.globalContext(request, false), id, version);
    }
}
