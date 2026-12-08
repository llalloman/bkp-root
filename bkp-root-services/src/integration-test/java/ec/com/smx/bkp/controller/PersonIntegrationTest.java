package ec.com.smx.bkp.controller;

import ec.com.smx.bkp.controller.person.PersonController;
import ec.com.smx.frameworkv2.security.view.v3.UserView;
import net.datafaker.Faker;
import ec.com.kruger.spring.ws.v3.controller.test.MockMvcControllerBaseTest;
import ec.com.smx.bkp.TestConfig;
import ec.com.smx.bkp.person.entity.PersonEntity;
import ec.com.smx.bkp.vo.person.PersonVo;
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
import java.util.ArrayList;
import java.util.Collection;
import java.time.Instant;
import java.util.List;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@TestPropertySource("classpath:application.yaml")
@Import(TestConfig.class)
@DataJpaTest
@ExtendWith(SpringExtension.class)
public class PersonIntegrationTest extends MockMvcControllerBaseTest {

    PersonEntity person1;
    PersonEntity person2;
    private final Faker faker = new Faker();
    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private PersonController controller;

    @BeforeEach
    public void setup(RestDocumentationContextProvider provider) throws Exception {
        super.setUpBase(controller, provider);

        // Insert user into KSSEGTUSER table
        UserView user = new UserView();
        user.setUserId("FRM0");
        user.setUserName("TestUser");
        user.setUserCompleteName("Test User Complete");
        user.setUserStatus("ACTIVE");
        user.setUserEmail("billgates@example.com");
        user.setUserPasswordEncrypted("encryptedpassword");
        user.setUserPasswordCaducityDate(Instant.now());
        user.setUserRawPassword("rawpassword");
        entityManager.persist(user);

        person1 = PersonEntity.builder()
            .firstName("Bill")
            .lastName("Gates")
            .documentNumber("0916260698")
            .build();
        person1.setCompanyCode(1);
        person1.setCreatedFromIp("0.0.0.0");
        person1.setCreatedByUser("FRM0");
        person1.setStatus(true);


        person2 = PersonEntity.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build();
        person2.setCompanyCode(1);
        person2.setCreatedFromIp("0.0.0.0");
        person2.setCreatedByUser("FRM0");
        person2.setStatus(true);


        person1 = entityManager.persist(person1);
        person2 = entityManager.persist(person2);

    }


    @Test
    public void testFindById() throws Exception {
        mockMvc.perform(get("/bkpServices/api/v1/persons/" + person1.getPersonId()).contextPath(
                    "/bkpServices")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andDo(MockMvcResultHandlers.print());
    }

    @Test
    public void testSave() throws Exception {
        PersonVo person = PersonVo.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .email("billgates@gmail.com")
            .documentNumber("0916260698")
            .build();

        mockMvc.perform(post("/bkpServices/api/v1/persons").contextPath("/bkpServices")
                .content(objectMapper.writeValueAsString(person))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andDo(MockMvcResultHandlers.print());
    }

    @Test
    public void testUpdate() throws Exception {
        loginKeyCloak();
        PersonVo person = PersonVo.builder()
            .personId(person1.getPersonId())
            .firstName("Bill")
            .lastName(faker.name().lastName())
            .email("billgates@gmail.com")
            .documentNumber("0916260698")
            .build();

        mockMvc.perform(post("/bkpServices/api/v1/persons/update").contextPath("/bkpServices")
                .content(objectMapper.writeValueAsString(person))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andDo(MockMvcResultHandlers.print());
    }

    public void loginKeyCloak() {
        final String KEY = "service-account-";
        Authentication auth = new Authentication() {
            /**
             * serialVersionUID.
             */
            private static final long serialVersionUID = 1L;

            @Override
            public String getName() {
                return KEY.concat("FRM0").concat(KEY).concat("0916260698");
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
