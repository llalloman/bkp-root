package ec.com.smx.bkp.role.entity;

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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.UuidGenerator.Style;

/** Role using the corporate audit, UUID and optimistic-locking model. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ssbkptrol", indexes = {
        @Index(name = "ix_role_company_status", columnList = "COMPANY_CODE, STATUS"),
        @Index(name = "ix_role_enterprise", columnList = "enterprise_uuid")})
public class RoleEntity extends BookingAuditableEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @UuidGenerator(style = Style.VERSION_7)
    @Column(name = "role_uuid", nullable = false, updatable = false)
    private UUID roleId;

    @Column(name = "role_name", nullable = false, columnDefinition = "text")
    private String roleName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enterprise_uuid", nullable = false)
    private EnterpriseEntity enterprise;

    @Override
    public UUID getId() {
        return roleId;
    }
}
