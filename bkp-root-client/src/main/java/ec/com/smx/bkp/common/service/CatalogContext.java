package ec.com.smx.bkp.common.service;

/** Trusted request identity passed to catalog services. */
public record CatalogContext(Integer companyCode, String userId, String remoteAddress) {
    public CatalogContext {
        if (userId == null || userId.isBlank() || remoteAddress == null || remoteAddress.isBlank()) {
            throw new IllegalArgumentException("Authenticated user and remote address are required");
        }
    }
}
