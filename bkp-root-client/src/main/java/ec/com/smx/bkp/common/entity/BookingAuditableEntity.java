package ec.com.smx.bkp.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/** Shared audit state for booking records, independent of the corporate user table. */
@MappedSuperclass
public abstract class BookingAuditableEntity implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    @Column(name = "COMPANY_CODE")
    private Integer companyCode;
    @Column(name = "STATUS", nullable = false)
    private Boolean status;
    @Column(name = "CREATED_BY_USER", nullable = false, updatable = false, length = 255)
    private String createdByUser;
    @Column(name = "CREATED_DATE", nullable = false, updatable = false)
    private Instant createdDate;
    @Column(name = "LAST_MODIFIED_BY_USER", length = 255)
    private String lastModifiedByUser;
    @Column(name = "LAST_MODIFIED_DATE")
    private Instant lastModifiedDate;
    @Column(name = "CREATED_FROM_IP", updatable = false, length = 45)
    private String createdFromIp;
    @Column(name = "UPDATED_FROM_IP", length = 45)
    private String updatedFromIp;
    @Version
    @Column(name = "VERSION", nullable = false)
    private Integer version;

    public abstract UUID getId();
    public Integer getCompanyCode() { return companyCode; }
    public void setCompanyCode(Integer value) { companyCode = value; }
    public Boolean getStatus() { return status; }
    public void setStatus(Boolean value) { status = value; }
    public String getCreatedByUser() { return createdByUser; }
    public void setCreatedByUser(String value) { createdByUser = value; }
    public Instant getCreatedDate() { return createdDate; }
    public void setCreatedDate(Instant value) { createdDate = value; }
    public String getLastModifiedByUser() { return lastModifiedByUser; }
    public void setLastModifiedByUser(String value) { lastModifiedByUser = value; }
    public Instant getLastModifiedDate() { return lastModifiedDate; }
    public void setLastModifiedDate(Instant value) { lastModifiedDate = value; }
    public String getCreatedFromIp() { return createdFromIp; }
    public void setCreatedFromIp(String value) { createdFromIp = value; }
    public String getUpdatedFromIp() { return updatedFromIp; }
    public void setUpdatedFromIp(String value) { updatedFromIp = value; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer value) { version = value; }
}
