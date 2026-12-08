package ec.com.smx.bkp.controller.parameter;

import ec.com.kruger.spring.ws.v3.controller.test.MockMvcControllerBaseTest;
import ec.com.smx.bkp.parameter.entity.ParametersEntity;
import ec.com.smx.bkp.parameter.service.IParametersService;
import ec.com.smx.bkp.vo.parameter.ParameterVo;
import ec.com.smx.bkp.vo.common.FilterVo;
import net.datafaker.Faker;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;

import java.io.Serial;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({MockitoExtension.class, SpringExtension.class})
class ParametersControllerTest extends MockMvcControllerBaseTest {

    ParameterVo parameter1;
    ParameterVo parameter2;
    private final Faker faker = new Faker();
    private  static final String UNSUPPORTED_OPERATION = "Operación no soportada";
    @InjectMocks
    private ParametersController controller;
    @Mock
    private IParametersService service;

    @BeforeEach
    void setup(RestDocumentationContextProvider provider) throws Exception {
        super.setUpBase(controller, provider);
        loginKeyCloak();

        parameter1 = ParameterVo.builder()
                .companyCode(1)
                .parameterCode(faker.numerify("PRU##"))
                .parameterDescription(faker.numerify("PRU#B####"))
                .parameterValue(faker.numerify("####=######:####"))
                .systemGroup("KBASE")
                .parameterStatus("ACT")
                .registerUser("FRM0")
                .build();

        parameter2 = ParameterVo.builder()
                .companyCode(1)
                .parameterCode(faker.numerify("PRU##"))
                .parameterDescription(faker.numerify("PRU#B####"))
                .parameterValue(faker.numerify("####=######:####"))
                .systemGroup("KBASE")
                .parameterStatus("ACT")
                .registerUser("FRM0")
                .build();
    }

    @Test
    void testFindList() throws Exception {
        FilterVo filter = FilterVo.builder()
                .filters(null)
                .page(1)
                .size(2)
                .build();

        Pageable pageable = PageRequest.of(0, 2);
        Page<ParametersEntity> response = Page.empty(pageable);
        when(this.service.findByFilter(filter, 1)).thenReturn(response);
        mockMvc.perform(post("/bkpServices/api/v1/parameters/filter").contextPath("/bkpServices")
                        .content(objectMapper.writeValueAsString(filter))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(MockMvcResultHandlers.print());
        verify(service, times(1)).findByFilter(filter, 1);

    }

    @Test
    void testCreateParameter() throws Exception {
        ParameterVo parameter = ParameterVo.builder()
                .companyCode(1)
                .parameterCode(faker.numerify("PRU##"))
                .parameterDescription(faker.numerify("PRU#B####"))
                .parameterValue(faker.numerify("####=######:####"))
                .systemGroup("KBASE")
                .parameterStatus("ACT")
                .registerUser("FRM0")
                .build();
        when(this.service.exist(parameter.getParameterCode(),
                parameter.getCompanyCode())).thenReturn(true);
        mockMvc.perform(post("/bkpServices/api/v1/parameters").contextPath("/bkpServices")
                        .content(objectMapper.writeValueAsString(parameter))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(MockMvcResultHandlers.print());
        Assertions.assertNotNull(parameter.getParameterCode());
    }

    @Test
    void testCreateExistsParameter() throws Exception {
        ParameterVo parameter = ParameterVo.builder()
                .companyCode(1)
                .parameterCode(faker.numerify("PRU##"))
                .parameterDescription(faker.numerify("PRU#B####"))
                .parameterValue(faker.numerify("####=######:####"))
                .systemGroup("KBASE")
                .parameterStatus("ACT")
                .registerUser("FRM0")
                .build();
        when(this.service.exist(parameter.getParameterCode(),
                parameter.getCompanyCode())).thenReturn(false);
        mockMvc.perform(post("/bkpServices/api/v1/parameters").contextPath("/bkpServices")
                        .content(objectMapper.writeValueAsString(parameter))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(MockMvcResultHandlers.print());
        Assertions.assertNotNull(parameter.getParameterCode());
    }

    @Test
    void testUpdate() throws Exception {
        ParameterVo parameter = ParameterVo.builder()
                .companyCode(1)
                .parameterCode(faker.numerify("PRU##"))
                .parameterDescription(faker.numerify("PRU#B####"))
                .parameterValue(faker.numerify("####=######:####"))
                .systemGroup("KBASE")
                .parameterStatus("ACT")
                .registerUser("FRM0")
                .build();
        mockMvc.perform(post("/bkpServices/api/v1/parameters/update").contextPath("/bkpServices")
                        .content(objectMapper.writeValueAsString(parameter))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(MockMvcResultHandlers.print());
        Assertions.assertNotNull(parameter.getParameterCode());
    }

    @Test
    void testDelete() throws Exception {
        mockMvc.perform(
                        post("/bkpServices/api/v1/parameters/delete/id").contextPath("/bkpServices")
                                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(MockMvcResultHandlers.print());
        verify(service, times(1)).delete("id", 1);
    }

    public void loginKeyCloak() {
        final String KEY = "service-account-";
        Authentication auth = new Authentication() {
            @Serial
            private static final long serialVersionUID = 1L;

            @Override
            public String getName() {
                return KEY.concat("FRM0").concat(KEY).concat("0919546150");
            }

            @Override
            public boolean isAuthenticated() {
                return true;
            }

            @Override
            public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
                throw new UnsupportedOperationException(UNSUPPORTED_OPERATION);
            }

            @Override
            public Object getPrincipal() {
                return null;
            }

            @Override
            public Object getDetails() {
                return null;
            }

            @Override
            public Object getCredentials() {
                return null;
            }

            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                List<GrantedAuthority> authorities = new ArrayList<>();
                authorities.add(new SimpleGrantedAuthority("ADMIN"));
                return authorities;
            }
        };
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
