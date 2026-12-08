package ec.com.smx.bkp.controller.company;

import ec.com.kruger.spring.vo.v3.common.BaseResponseVo;
import ec.com.kruger.spring.ws.v3.controller.BaseController;
import ec.com.smx.bkp.company.service.ICompanyService;
import ec.com.smx.bkp.vo.company.CompanyVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class to controller companies external rest services.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/inet/companies")
@Lazy
@Tag(name = "Company", description = "The Companies API")
public class CompanyController extends BaseController {

    @Lazy
    @Autowired
    private ICompanyService companyService;

    /**
     * Find company.
     *
     * @return BaseResponseVo
     * @author CWC on 05/11/2026.
     */
    @GetMapping(path = "")
    @Operation(summary = "Get company object")
    public ResponseEntity<BaseResponseVo<CompanyVo>> findUniqueCompany(@RequestParam("companyCode") Integer companyCode) {
        return ResponseEntity.ok(
            BaseResponseVo.<CompanyVo>builder().data(this.companyService.findUniqueCompany(companyCode))
                .build());
    }

}
