package ec.com.smx.bkp.controller.preferences;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

class PreferencesServiceTest {
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final PreferencesService service = new PreferencesService(jdbc);
    private final PreferencesIdentity.Identity identity = new PreferencesIdentity.Identity(12, "user-1");

    @AfterEach
    void clearSecurity() { SecurityContextHolder.clearContext(); }

    @Test
    void deniesAnonymousAccess() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> new PreferencesIdentity().current());
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void defaultsToDisabledForCurrentUserAndCompany() {
        when(jdbc.query(anyString(), org.mockito.ArgumentMatchers.<RowMapper<PreferencesResponse>>any(),
                eq(12), eq("user-1"))).thenReturn(List.of());
        assertEquals(new PreferencesResponse(false, false, false, null), service.get(identity));
        verify(jdbc).query(contains("company_code = ? and user_id = ?"),
                org.mockito.ArgumentMatchers.<RowMapper<PreferencesResponse>>any(), eq(12), eq("user-1"));
    }

    @Test
    void createsOnlyForResolvedIdentity() {
        PreferencesRequest request = new PreferencesRequest(true, false, true, null);
        assertEquals(new PreferencesResponse(true, false, true, 0), service.save(identity, request));
        verify(jdbc).update(contains("insert into bkp_user_preferences"), eq(12), eq("user-1"),
                eq(true), eq(false), eq(true));
    }

    @Test
    void rejectsDuplicateCreation() {
        doThrow(new DuplicateKeyException("duplicate")).when(jdbc).update(anyString(),
                eq(12), eq("user-1"), eq(true), eq(false), eq(true));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.save(identity, new PreferencesRequest(true, false, true, null)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void rejectsStaleVersionWithoutOverwriting() {
        when(jdbc.update(anyString(), eq(true), eq(false), eq(true), eq(12), eq("user-1"), eq(3))).thenReturn(0);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.save(identity, new PreferencesRequest(true, false, true, 3)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void updatesOnlyMatchingVersionAndIdentity() {
        when(jdbc.update(anyString(), eq(true), eq(false), eq(true), eq(12), eq("user-1"), eq(3))).thenReturn(1);
        assertEquals(new PreferencesResponse(true, false, true, 4),
                service.save(identity, new PreferencesRequest(true, false, true, 3)));
        verify(jdbc).update(contains("company_code = ? and user_id = ? and version = ?"),
                eq(true), eq(false), eq(true), eq(12), eq("user-1"), eq(3));
    }
}
