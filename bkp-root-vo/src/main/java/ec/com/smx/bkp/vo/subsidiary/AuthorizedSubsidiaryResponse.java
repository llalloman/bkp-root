package ec.com.smx.bkp.vo.subsidiary;

import java.util.UUID;

/** Minimum details needed for an authorized subsidiary selector. */
public record AuthorizedSubsidiaryResponse(UUID id, UUID enterpriseId, String code, String name) { }
