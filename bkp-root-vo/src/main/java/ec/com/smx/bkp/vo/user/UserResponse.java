package ec.com.smx.bkp.vo.user;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.util.UUID;

/** Public representation of user. */
public record UserResponse(UUID id, Integer version, String username, String email, String name, Boolean busy, String identitySubject,
        AuditInfo audit) { }
