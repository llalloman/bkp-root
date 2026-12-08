package ec.com.smx.bkp.vo.enterprise;

import java.util.UUID;

/** Minimal data for an enterprise selector scoped to one requested capability. */
public record AuthorizedEnterpriseResponse(UUID id, String name) { }
