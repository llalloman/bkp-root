package ec.com.smx.bkp.controller.campaign;

import ec.com.smx.bkp.campaign.service.ICampaignParticipantService;
import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.vo.campaign.CampaignParticipantCreateRequest;
import ec.com.smx.bkp.vo.campaign.CampaignParticipantResponse;
import ec.com.smx.bkp.vo.campaign.CampaignParticipantUpdateRequest;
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

@Validated
@RestController
@Profile("CONSOLA")
@ConditionalOnProperty(name = "bkp.catalog.local-keycloak-enabled", havingValue = "true")
@RequestMapping("/api/v1/campaigns/{campaignId}/participants")
public class CampaignParticipantController {
    private final ICampaignParticipantService service;
    private final CatalogAccess access;
    public CampaignParticipantController(ICampaignParticipantService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }
    @GetMapping public PagedModel<CampaignParticipantResponse> list(@PathVariable UUID campaignId,
            Pageable page, HttpServletRequest request) {
        return new PagedModel<>(service.list(access.globalContext(request, false), campaignId, page));
    }
    @GetMapping("/{id}") public CampaignParticipantResponse get(@PathVariable UUID campaignId,
            @PathVariable UUID id, HttpServletRequest request) {
        return service.get(access.globalContext(request, false), campaignId, id);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public CampaignParticipantResponse create(@PathVariable UUID campaignId,
            @Valid @RequestBody CampaignParticipantCreateRequest body, HttpServletRequest request) {
        return service.create(access.globalContext(request, false), campaignId, body);
    }
    @PutMapping("/{id}") public CampaignParticipantResponse update(@PathVariable UUID campaignId,
            @PathVariable UUID id, @Valid @RequestBody CampaignParticipantUpdateRequest body, HttpServletRequest request) {
        return service.update(access.globalContext(request, false), campaignId, id, body);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID campaignId, @PathVariable UUID id,
            @RequestParam @PositiveOrZero Integer version, HttpServletRequest request) {
        service.deactivate(access.globalContext(request, false), campaignId, id, version);
    }
}
