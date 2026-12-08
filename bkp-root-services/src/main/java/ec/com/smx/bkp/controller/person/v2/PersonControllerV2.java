package ec.com.smx.bkp.controller.person.v2;

import ec.com.kruger.security.sso.spring.v3.util.KeycloakUserDTO;
import ec.com.kruger.security.sso.spring.v3.util.SecurityKeycloakUtil;
import ec.com.kruger.spring.vo.v3.common.BaseResponseVo;
import ec.com.kruger.spring.ws.v3.controller.BaseController;
import ec.com.smx.bkp.person.service.IPersonService;
import ec.com.smx.bkp.vo.common.FilterVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class to controller person rest services.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v2/persons")
@Lazy
@Slf4j
@Tag(name = "Person", description = "The Persons API v2")
public class PersonControllerV2 extends BaseController {

    @Lazy
    @Autowired
    private IPersonService service;

    /**
     * Get a list of persons by filter and paginated.
     *
     * @param request FilterVo
     * @return BaseResponseVo
     * @author CWC on 05/11/2026.
     */
    @PostMapping(path = "")
    @Operation(summary = "Get list of persons by filter and paginated")
    public ResponseEntity<BaseResponseVo<Object>> findByFilter(
        @RequestBody FilterVo request) {
        KeycloakUserDTO userDTO = SecurityKeycloakUtil.getCurrentUserLogin();
        return ResponseEntity.ok(BaseResponseVo.builder()
            .data(this.service.findByFilter(request, userDTO.getCompanyID())).build());
    }
}
