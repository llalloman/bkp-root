package ec.com.smx.bkp.controller.person.v2;

import ec.com.kruger.spring.ws.v3.controller.test.MockMvcControllerBaseTest;
import ec.com.smx.bkp.person.service.IPersonService;
import ec.com.smx.bkp.vo.person.PersonVo;
import ec.com.smx.bkp.vo.common.FilterVo;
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
class PersonControllerV2Test extends MockMvcControllerBaseTest {

    @InjectMocks
    private PersonControllerV2 controller;

    @Mock
    private IPersonService service;

    @BeforeEach
    void setup(RestDocumentationContextProvider provider) throws Exception {
        loginKeyCloak();
        super.setUpBase(controller, provider);
    }


    @Test
    void tesFindByFilter() throws Exception {
        FilterVo filter = FilterVo.builder()
                .filters(null)
                .page(1)
                .size(2)
                .build();

        Pageable pageable = PageRequest.of(0, 2);
        Page<PersonVo> response = Page.empty(pageable);
        when(this.service.findByFilter(filter, 1)).thenReturn(response);
        mockMvc.perform(post("/baseServices/api/v2/persons").contextPath("/baseServices")
                        .content(objectMapper.writeValueAsString(filter))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(MockMvcResultHandlers.print());
        verify(service, times(1)).findByFilter(filter, 1);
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
