package ec.com.smx.bkp.vo.city;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.util.UUID;

/** Public representation of city. */
public record CityResponse(UUID id, Integer version, String name, UUID countryId, UUID regionId, AuditInfo audit) { }
