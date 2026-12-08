package ec.com.smx.bkp.common.service;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import ec.com.smx.bkp.vo.common.AuditInfo;
import java.time.Instant;

/** Explicit audit operations for booking entities. */
public final class CorporateAudit {
    private CorporateAudit() { }

    public static void created(
            BookingAuditableEntity entity, CatalogContext context, Instant now) {
        entity.setCompanyCode(context.companyCode());
        entity.setStatus(true);
        entity.setCreatedByUser(context.userId());
        entity.setCreatedFromIp(context.remoteAddress());
        entity.setCreatedDate(now);
        modified(entity, context, now);
    }

    public static void modified(
            BookingAuditableEntity entity, CatalogContext context, Instant now) {
        entity.setLastModifiedByUser(context.userId());
        entity.setUpdatedFromIp(context.remoteAddress());
        entity.setLastModifiedDate(now);
    }

    public static AuditInfo response(BookingAuditableEntity entity) {
        return new AuditInfo(entity.getStatus(), entity.getCreatedByUser(), entity.getCreatedDate(),
                entity.getLastModifiedByUser(), entity.getLastModifiedDate());
    }
}
