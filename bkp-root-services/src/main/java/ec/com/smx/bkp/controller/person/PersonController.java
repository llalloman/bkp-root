package ec.com.smx.bkp.controller.person;

import ec.com.kruger.security.sso.spring.v3.util.KeycloakUserDTO;
import ec.com.kruger.security.sso.spring.v3.util.SecurityKeycloakUtil;
import ec.com.kruger.spring.vo.v3.common.BaseResponseVo;
import ec.com.kruger.spring.ws.v3.controller.BaseController;
import ec.com.kruger.validation.v3.javax.constraint.NotBlankConstraint;
import ec.com.smx.bkp.person.service.IPersonService;
import ec.com.smx.bkp.vo.person.PersonVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * Class to controller person rest services.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@Validated
@RestController
@RequestMapping("/api/v1/persons")
@Lazy
@Slf4j
@Tag(name = "Person", description = "The Persons API")
public class PersonController extends BaseController {

    @Lazy
    @Autowired
    private IPersonService service;

    /**
     * Find a person by id.
     *
     * @param personId Person id
     * @return PersonVo
     * @author CWC on 05/11/2026.
     */
    @GetMapping(path = "/{personId}")
    @Operation(summary = "Get Person by id")
    public ResponseEntity<BaseResponseVo<Object>> getById(
              @PathVariable @NotBlankConstraint String personId) {
        return ResponseEntity.ok(BaseResponseVo.builder().data(this.service.findById(personId)).build());
    }

    /**
     * List
     *
     * @return PersonVo
     * @author CWC on 05/11/2026.
     */
    @GetMapping
    @Operation(summary = "Get Persons")
    public ResponseEntity<BaseResponseVo<Object>> getList() {
        return ResponseEntity.ok(BaseResponseVo.builder().data(this.service.list()).build());
    }

    /**
     * Save Person.
     *
     * @param personVo Person Object
     * @return PersonVo
     * @author CWC on 05/11/2026.
     */
    @PostMapping(path = "")
    @Operation(summary = "Save Person")
    public ResponseEntity<BaseResponseVo<Object>> save(@Valid @RequestBody PersonVo personVo) {
        if (this.service.exist(personVo.getDocumentNumber())) {
            return ResponseEntity.ok()
                .body(BaseResponseVo.builder().code(1).build());
        }
        this.service.save(personVo);
        return ResponseEntity.ok(BaseResponseVo.builder().data(personVo).build());
    }

    /**
     * Update Person.
     *
     * @param personVo person Object
     * @return PersonVo
     * @author CWC on 05/11/2026.
     */
    @PostMapping(path = "/update")
    @Operation(summary = "Update Person")
    public ResponseEntity<BaseResponseVo<Object>> update(@Valid @RequestBody PersonVo personVo) {
        KeycloakUserDTO userDTO = SecurityKeycloakUtil.getCurrentUserLogin();
        personVo.setCompanyCode(userDTO.getCompanyID());
        return ResponseEntity.ok(BaseResponseVo.builder().data(this.service.update(personVo)).build());
    }

    /**
     * Delete Person.
     *
     * @param personId person id
     * @return BaseResponseVo
     * @author CWC on 05/11/2026.
     */
    @PostMapping(path = "/delete/{personId}")
    @Operation(summary = "Delete Person")
    public ResponseEntity<BaseResponseVo<Object>> delete(@PathVariable @NotBlankConstraint String personId) {
        this.service.delete(personId);
        return ResponseEntity.ok(BaseResponseVo.builder().build());
    }
}
