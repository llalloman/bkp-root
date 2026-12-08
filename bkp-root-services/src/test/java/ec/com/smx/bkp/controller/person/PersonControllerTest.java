package ec.com.smx.bkp.controller.person;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ec.com.kruger.spring.ws.v3.controller.test.MockMvcControllerBaseTest;
import ec.com.smx.bkp.person.service.IPersonService;
import ec.com.smx.bkp.vo.person.PersonVo;
import net.datafaker.Faker;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import java.io.Serial;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith({MockitoExtension.class, SpringExtension.class})
class PersonControllerTest extends MockMvcControllerBaseTest {
    private final Faker faker = new Faker();
    private  static final String UNSUPPORTED_OPERATION = "Operación no soportada";

    @InjectMocks
    private PersonController controller;

    @Mock
    private IPersonService service;

    @BeforeEach
    void setup(RestDocumentationContextProvider provider) throws Exception {
        super.setUpBase(controller, provider);
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    void testFindById() throws Exception {
        PersonVo personEntity = PersonVo.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build();
        when(this.service.findById(any(String.class))).thenReturn(personEntity);

        mockMvc.perform(get("/bkpServices/api/v1/persons/id").contextPath("/bkpServices")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andDo(MockMvcResultHandlers.print());
        verify(service, times(1)).findById("id");
    }

    @Test
    void testSave() throws Exception {
        PersonVo person = PersonVo.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .email("billgates@gmail.com")
            .documentNumber("0916260698")
            .build();
        when(this.service.exist(person.getDocumentNumber())).thenReturn(true);
        mockMvc.perform(post("/bkpServices/api/v1/persons").contextPath("/bkpServices")
                .content(objectMapper.writeValueAsString(person))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andDo(MockMvcResultHandlers.print());
    }

    @Test
    void testUpdate() throws Exception {
        loginKeyCloak();
        PersonVo person = PersonVo.builder()
          .personId("1025")
          .firstName("SANTY")
          .lastName(faker.name().lastName())
          .documentNumber("0930148465")
          .email("pruebaEmail@gmail.com")
          .lastModifiedByUser("FRM0")
          .lastModifiedDate(Instant.now())
          .build();
        when(this.service.update(any(PersonVo.class))).thenReturn(person);

        ObjectMapper serializer = new ObjectMapper();
        serializer.registerModule(new JavaTimeModule());
          mockMvc.perform(post("/bkpServices/api/v1/persons/update").contextPath("/bkpServices")
            .content(serializer.writeValueAsString(person))
            .contentType(MediaType.APPLICATION_JSON))
          .andExpect(status().isOk()).andDo(MockMvcResultHandlers.print());
        ArgumentCaptor<PersonVo> personCaptor = ArgumentCaptor.forClass(PersonVo.class);
        verify(service, times(1)).update(personCaptor.capture());

    }

    @Test
    void testDelete() throws Exception {

        mockMvc.perform(post("/bkpServices/api/v1/persons/delete/id").contextPath("/bkpServices")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andDo(MockMvcResultHandlers.print());
        verify(service, times(1)).delete("id");
    }

    public void loginKeyCloak() {
        final String KEY = "service-account-";
        Authentication auth = new Authentication() {
            /**
             * serialVersionUID.
             */
            @Serial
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
            public @NonNull Collection<? extends GrantedAuthority> getAuthorities() {
                List<GrantedAuthority> authorities = new ArrayList<>();
                authorities.add(new SimpleGrantedAuthority("ADMIN"));
                return authorities;
            }
        };
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

}
