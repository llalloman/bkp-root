package ec.com.smx.bkp.role.entity;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import ec.com.smx.bkp.vo.role.Capability;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serial;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "ssbkptrolcapacidad", indexes = @Index(name = "ix_role_capability_status", columnList = "role_uuid,status"))
public class RoleCapabilityEntity extends BookingAuditableEntity {
    @Serial private static final long serialVersionUID = 1L;
    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "role_capability_uuid", nullable = false, updatable = false)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_uuid", nullable = false, updatable = false)
    private RoleEntity role;
    @Enumerated(EnumType.STRING)
    @Column(name = "capability", nullable = false, updatable = false, length = 64)
    private Capability capability;
    @Override public UUID getId() { return id; }
    public RoleEntity getRole() { return role; }
    public void setRole(RoleEntity role) { this.role = role; }
    public Capability getCapability() { return capability; }
    public void setCapability(Capability capability) { this.capability = capability; }
}
