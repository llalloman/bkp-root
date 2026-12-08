package ec.com.smx.bkp.controller.company;

import ec.com.kruger.spring.ws.v3.controller.test.MockMvcControllerBaseTest;
import ec.com.smx.bkp.company.service.ICompanyService;
import ec.com.smx.bkp.vo.company.CompanyVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({MockitoExtension.class, SpringExtension.class})
class CompanyControllerTest extends MockMvcControllerBaseTest {

    @InjectMocks
    private CompanyController controller;

    @Mock
    private ICompanyService companyService;

    @BeforeEach
    void setup(RestDocumentationContextProvider provider) throws Exception {
        super.setUpBase(controller, provider);
    }

    @Test
    void testFindUniqueCompany() throws Exception {
      mockMvc.perform(get("/bkpServices/api/v1/inet/companies").contextPath("/bkpServices")
          .param("companyCode", "1")
          .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk()).andDo(MockMvcResultHandlers.print());

      verify(companyService, times(1)).findUniqueCompany(1);
    }
}
