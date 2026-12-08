package ec.com.smx.bkp.vo.common;

import java.time.Instant;

/** Read-only audit information shared by resource responses. */
public record AuditInfo(Boolean status, String createdByUser, Instant createdDate,
        String lastModifiedByUser, Instant lastModifiedDate) { }
