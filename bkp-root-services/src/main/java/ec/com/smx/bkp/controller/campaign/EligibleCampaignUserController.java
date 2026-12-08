package ec.com.smx.bkp.controller.campaign;

import ec.com.smx.bkp.campaign.service.ICampaignParticipantService;
import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.vo.campaign.EligibleCampaignUserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@Profile("CONSOLA")
@ConditionalOnProperty(name = "bkp.catalog.local-keycloak-enabled", havingValue = "true")
@RequestMapping("/api/v1/campaigns/{campaignId}/eligible-participants")
public class EligibleCampaignUserController {
    private final ICampaignParticipantService service;
    private final CatalogAccess access;
    public EligibleCampaignUserController(ICampaignParticipantService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }
    @GetMapping
    public ResponseEntity<PagedModel<EligibleCampaignUserResponse>> list(@PathVariable UUID campaignId,
            Pageable pageable, @RequestParam(required = false) @Size(max = 100) String search, HttpServletRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new PagedModel<>(
                service.eligible(access.globalContext(request, false), campaignId, search, pageable)));
    }
}
