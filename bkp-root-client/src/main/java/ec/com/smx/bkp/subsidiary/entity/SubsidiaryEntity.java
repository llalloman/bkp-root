package ec.com.smx.bkp.subsidiary.entity;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import ec.com.smx.bkp.enterprise.entity.EnterpriseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serial;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

/** Organization branch belonging to one enterprise. */
@Entity
@Table(name = "ssbkptsucursal", indexes = @Index(name = "ix_subsidiary_enterprise_status", columnList = "enterprise_uuid,status"))
public class SubsidiaryEntity extends BookingAuditableEntity {
    @Serial private static final long serialVersionUID = 1L;
    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "subsidiary_uuid", nullable = false, updatable = false)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enterprise_uuid", nullable = false, updatable = false)
    private EnterpriseEntity enterprise;
    @Column(name = "code", nullable = false, length = 100)
    private String code;
    @Column(name = "name", nullable = false, length = 200)
    private String name;
    @Override public UUID getId() { return id; }
    public EnterpriseEntity getEnterprise() { return enterprise; }
    public void setEnterprise(EnterpriseEntity enterprise) { this.enterprise = enterprise; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
