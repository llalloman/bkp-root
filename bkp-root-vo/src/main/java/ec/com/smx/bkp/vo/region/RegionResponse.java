package ec.com.smx.bkp.vo.region;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.util.UUID;

/** Public representation of region. */
public record RegionResponse(UUID id, Integer version, String name, Integer zoneId, UUID countryId, AuditInfo audit) { }
