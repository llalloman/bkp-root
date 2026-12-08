package ec.com.smx.bkp.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import java.time.LocalDateTime;
import org.hibernate.annotations.ColumnDefault;

/** Common audit fields for the booking catalog. */
@MappedSuperclass
public abstract class CatalogAuditEntity {
    public abstract Integer getId();
    @ColumnDefault("1")
    @Column(name = "status", nullable = false)
    private Integer status = 1;

    @Column(name = "created_by_user", nullable = false, updatable = false, columnDefinition = "text")
    private String createdByUser;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_date", nullable = false, updatable = false, columnDefinition = "timestamp(3)")
    private LocalDateTime createdDate;

    @Column(name = "last_modified_by_user", nullable = false, columnDefinition = "text")
    private String lastModifiedByUser;

    @Column(name = "last_modified_date", nullable = false, columnDefinition = "timestamp(3)")
    private LocalDateTime lastModifiedDate;

    @Column(name = "created_from_ip", nullable = false, updatable = false, columnDefinition = "text")
    private String createdFromIp;

    @Column(name = "updated_from_ip", nullable = false, columnDefinition = "text")
    private String updatedFromIp;

    @Version
    @ColumnDefault("1")
    @Column(name = "version", nullable = false)
    private Integer version;

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public String getCreatedByUser() { return createdByUser; }
    public void setCreatedByUser(String createdByUser) { this.createdByUser = createdByUser; }

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    public String getLastModifiedByUser() { return lastModifiedByUser; }
    public void setLastModifiedByUser(String lastModifiedByUser) { this.lastModifiedByUser = lastModifiedByUser; }

    public LocalDateTime getLastModifiedDate() { return lastModifiedDate; }
    public void setLastModifiedDate(LocalDateTime lastModifiedDate) { this.lastModifiedDate = lastModifiedDate; }

    public String getCreatedFromIp() { return createdFromIp; }
    public void setCreatedFromIp(String createdFromIp) { this.createdFromIp = createdFromIp; }

    public String getUpdatedFromIp() { return updatedFromIp; }
    public void setUpdatedFromIp(String updatedFromIp) { this.updatedFromIp = updatedFromIp; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }

}
