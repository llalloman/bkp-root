package ec.com.smx.bkp.vo.common;

/** Version supplied by a client when changing an existing record. */
public interface VersionedRequest {
    Integer version();
}
