package ec.com.smx.bkp.controller.user;

import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.subsidiary.service.IAuthorizedSubsidiaryService;
import ec.com.smx.bkp.vo.role.Capability;
import ec.com.smx.bkp.vo.subsidiary.AuthorizedSubsidiaryResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("CONSOLA")
@ConditionalOnProperty(name = "bkp.catalog.local-keycloak-enabled", havingValue = "true")
@RequestMapping("/api/v1/me/subsidiaries")
public class CurrentUserSubsidiaryController {
    private final IAuthorizedSubsidiaryService service;
    private final CatalogAccess access;
    public CurrentUserSubsidiaryController(IAuthorizedSubsidiaryService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }
    @GetMapping
    public ResponseEntity<PagedModel<AuthorizedSubsidiaryResponse>> list(@RequestParam UUID enterpriseId,
            @RequestParam Capability capability, Pageable pageable, HttpServletRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new PagedModel<>(
                service.list(access.globalContext(request, false), enterpriseId, capability, pageable)));
    }
}
