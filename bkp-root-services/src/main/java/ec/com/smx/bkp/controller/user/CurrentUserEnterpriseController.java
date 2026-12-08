package ec.com.smx.bkp.controller.user;

import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.enterprise.service.IAuthorizedEnterpriseService;
import ec.com.smx.bkp.vo.enterprise.AuthorizedEnterpriseResponse;
import ec.com.smx.bkp.vo.role.Capability;
import jakarta.servlet.http.HttpServletRequest;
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
@RequestMapping("/api/v1/me/enterprises")
public class CurrentUserEnterpriseController {
    private final IAuthorizedEnterpriseService service;
    private final CatalogAccess access;
    public CurrentUserEnterpriseController(IAuthorizedEnterpriseService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }
    @GetMapping
    public ResponseEntity<PagedModel<AuthorizedEnterpriseResponse>> list(@RequestParam Capability capability,
            Pageable pageable, HttpServletRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new PagedModel<>(
                service.list(access.globalContext(request, false), capability, pageable)));
    }
}
