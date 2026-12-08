package ec.com.smx.bkp.company.service;

import ec.com.smx.bkp.company.connector.ICompanyConnector;
import ec.com.smx.bkp.vo.company.CompanyVo;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Company service test.
 *
 * @author CWC on 05/11/2026.
 */
@ExtendWith(MockitoExtension.class)
@Slf4j
class CompanyServiceTest {


    @InjectMocks
    private CompanyService companyService;

    @Mock
    private ICompanyConnector companyConnector;

    /**
     * Test.
     */
    @Test
    void testFindUniqueCompany() {
        CompanyVo request = new CompanyVo();
        request.setCodigoCompania(1);
        request.setNumeroRuc("1790016919001");
        request.setCodigoCiudad("ECU.UIO");
        Assertions.assertNull(companyService.findUniqueCompany(request.getCodigoCompania()));
    }
}
