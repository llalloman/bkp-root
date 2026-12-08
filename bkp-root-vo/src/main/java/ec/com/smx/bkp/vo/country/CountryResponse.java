package ec.com.smx.bkp.vo.country;

import ec.com.smx.bkp.vo.common.AuditInfo;
import java.util.UUID;

/** Public representation of country. */
public record CountryResponse(UUID id, Integer version, String name, String code, String phoneCode, AuditInfo audit) { }
