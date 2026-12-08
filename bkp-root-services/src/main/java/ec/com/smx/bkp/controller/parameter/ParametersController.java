package ec.com.smx.bkp.controller.parameter;

import ec.com.kruger.security.sso.spring.v3.util.KeycloakUserDTO;
import ec.com.kruger.security.sso.spring.v3.util.SecurityKeycloakUtil;
import ec.com.kruger.spring.vo.v3.common.BaseResponseVo;
import ec.com.kruger.spring.ws.v3.controller.BaseController;
import ec.com.kruger.validation.v3.javax.constraint.NotBlankConstraint;
import ec.com.smx.bkp.parameter.service.IParametersService;
import ec.com.smx.bkp.vo.parameter.ParameterVo;
import ec.com.smx.bkp.vo.common.FilterVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * Class to controller parameters rest services.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */

@Validated
@RestController
@RequestMapping("/api/v1/parameters")
@Lazy
@Slf4j
@Tag(name = "Parameters", description = "The Parameters API")
public class ParametersController extends BaseController {

    @Lazy
    @Autowired
    private IParametersService parametersService;

    /**
     * Get a list of parameters by filter and paginated.
     *
     * @param request FilterVo
     * @return BaseResponseVo
     * @author CWC on 05/11/2026.
     */
    @PostMapping(path = "/filter")
    @Operation(summary = "Get list of catalogType by filter and paginated")
    public ResponseEntity<BaseResponseVo<Object>> findByFilter(@RequestBody FilterVo request) {
        return ResponseEntity.ok(BaseResponseVo.builder()
            .data(this.parametersService.findByFilter(request, 1)).build());
    }

    /**
     * Save parameter.
     *
     * @param parameterVo ParameterVo
     * @return BaseResponseVo
     * @author CWC on 05/11/2026.
     */

    @PostMapping(path = "")
    @Operation(summary = "Save Parameter")
    public ResponseEntity<BaseResponseVo<Object>> createParameter(
        @Valid @RequestBody ParameterVo parameterVo) {
        KeycloakUserDTO userDTO = SecurityKeycloakUtil.getCurrentUserLogin();
        if (Boolean.TRUE.equals(
            parametersService.exist(parameterVo.getParameterCode(), userDTO.getCompanyID()))) {
            return ResponseEntity.ok(BaseResponseVo.builder().code(1).build());
        } else {
            parameterVo.setCompanyCode(userDTO.getCompanyID());
            parameterVo.setRegisterUser(userDTO.getUserID());
            this.parametersService.createParameter(parameterVo);
            return ResponseEntity.ok(BaseResponseVo.builder().data(parameterVo).build());
        }
    }

    /**
     * Update parameter.
     *
     * @param parameterVo ParameterVo
     * @return BaseResponseVo
     * @author CWC on 05/11/2026.
     */
    @PostMapping(path = "/update")
    @Operation(summary = "Update parameter")
    public ResponseEntity<BaseResponseVo<Object>> update(@Valid @RequestBody ParameterVo parameterVo) {
        KeycloakUserDTO userDTO = SecurityKeycloakUtil.getCurrentUserLogin();
        parameterVo.setModifiedUser(userDTO.getUserID());
        parameterVo.setCompanyCode(userDTO.getCompanyID());
        this.parametersService.update(parameterVo);
        return ResponseEntity.ok(BaseResponseVo.builder().data(parameterVo).build());
    }

    /**
     * Delete parameter.
     *
     * @param id parameter id
     * @return BaseResponseVo
     * @author CWC on 05/11/2026.
     */
    @PostMapping(path = "/delete/{id}")
    @Operation(summary = "Delete Parameters")
    public ResponseEntity<BaseResponseVo<Object>> delete(@PathVariable @NotBlankConstraint String id) {
        KeycloakUserDTO userDTO = SecurityKeycloakUtil.getCurrentUserLogin();
        this.parametersService.delete(id, userDTO.getCompanyID());
        return ResponseEntity.ok(BaseResponseVo.builder().build());
    }

    /**
     * List
     * @return BaseResponseVo
     * @author CWC on 05/11/2026.
     **/
    @GetMapping
    @Operation(summary = "Get Parameter by id")
    public ResponseEntity<BaseResponseVo<Object>> getList() {
        return ResponseEntity.ok(
                BaseResponseVo.builder().data( this.parametersService.list()).build());
    }
}
