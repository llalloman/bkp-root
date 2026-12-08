package ec.com.smx.bkp.vo.establishment;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.util.UUID;

/** Public representation of establishment. */
public record EstablishmentResponse(UUID id, Integer version, String name, String address, String code,
        String regionName, UUID cityId, UUID formatId, UUID enterpriseId, UUID managerId, UUID regionId,
        AuditInfo audit) { }
