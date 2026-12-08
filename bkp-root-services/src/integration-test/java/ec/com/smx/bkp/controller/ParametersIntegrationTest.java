package ec.com.smx.bkp.controller;

import ec.com.kruger.spring.ws.v3.controller.test.MockMvcControllerBaseTest;
import ec.com.smx.bkp.TestConfig;
import ec.com.smx.bkp.controller.parameter.ParametersController;
import ec.com.smx.bkp.parameter.entity.ParametersEntity;
import ec.com.smx.bkp.vo.parameter.ParameterVo;
import ec.com.smx.bkp.vo.common.FilterVo;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import java.io.Serial;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestPropertySource("classpath:application.yaml")
@Import(TestConfig.class)
@DataJpaTest
@ExtendWith(SpringExtension.class)
public class ParametersIntegrationTest extends MockMvcControllerBaseTest {

    ParametersEntity parameter1;
    ParametersEntity parameter2;
    ParameterVo parameter;
    private final Faker faker = new Faker();
    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private ParametersController controller;

    @BeforeEach
    public void setUp(RestDocumentationContextProvider provider) throws Exception {
        super.setUpBase(controller, provider);
        loginKeyCloak();

        parameter2 = entityManager.persist(ParametersEntity.builder()
                .companyCode(1)
                .parameterCode("PRUB035")
                .parameterDescription(faker.numerify("PRU#B####"))
                .parameterValue(faker.numerify("####=######:####"))
                .systemGroup("KBASE")
                .parameterStatus("ACT")
                .registerUser("FRM0")
                .build());

        parameter1 = entityManager.persist(ParametersEntity.builder()
                .companyCode(1)
                .parameterCode(faker.numerify("PRU##"))
                .parameterDescription(faker.numerify("PRU#B####"))
                .parameterValue(faker.numerify("####=######:####"))
                .systemGroup("KBASE")
                .parameterStatus("ACT")
                .registerUser("FRM0")
                .build());

        parameter = ParameterVo.builder()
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
    public void testFindList() throws Exception {
        FilterVo filter = FilterVo.builder()
                .filters(null)
                .page(1)
                .size(2)
                .build();
        mockMvc.perform(post("/bkpServices/api/v1/parameters/filter").contextPath("/bkpServices")
                        .content(objectMapper.writeValueAsString(filter))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(MockMvcResultHandlers.print());
    }

    @Test
    public void testCreateParameter() throws Exception {
        mockMvc.perform(post("/bkpServices/api/v1/parameters").contextPath("/bkpServices")
                        .content(objectMapper.writeValueAsString(parameter))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(MockMvcResultHandlers.print());

    }

    @Test
    public void testUpdate() throws Exception {
        mockMvc.perform(post("/bkpServices/api/v1/parameters/update").contextPath("/bkpServices")
                        .content(objectMapper.writeValueAsString(parameter))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(MockMvcResultHandlers.print());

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
