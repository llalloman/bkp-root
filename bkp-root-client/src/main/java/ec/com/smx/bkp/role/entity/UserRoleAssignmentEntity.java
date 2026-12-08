package ec.com.smx.bkp.role.entity;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import ec.com.smx.bkp.user.entity.UserEntity;
import ec.com.smx.bkp.subsidiary.entity.SubsidiaryEntity;
import ec.com.smx.bkp.vo.role.RoleScope;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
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
@Table(name = "ssbkptusuariorol", indexes = {
        @Index(name = "ix_user_role_user_status", columnList = "user_uuid,status"),
        @Index(name = "ix_user_role_role_status", columnList = "role_uuid,status"),
        @Index(name = "ix_user_role_subsidiary", columnList = "subsidiary_uuid,status")})
public class UserRoleAssignmentEntity extends BookingAuditableEntity {
    @Serial private static final long serialVersionUID = 1L;
    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "assignment_uuid", nullable = false, updatable = false)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_uuid", nullable = false, updatable = false)
    private UserEntity user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_uuid", nullable = false, updatable = false)
    private RoleEntity role;
    /** Null on pre-existing grants; those grants do not authorize access. */
    @Enumerated(EnumType.STRING)
    @Column(name = "scope_type", length = 20, updatable = false)
    private RoleScope scope;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subsidiary_uuid", updatable = false)
    private SubsidiaryEntity subsidiary;
    @Override public UUID getId() { return id; }
    public UserEntity getUser() { return user; }
    public void setUser(UserEntity user) { this.user = user; }
    public RoleEntity getRole() { return role; }
    public void setRole(RoleEntity role) { this.role = role; }
    public RoleScope getScope() { return scope; }
    public void setScope(RoleScope scope) { this.scope = scope; }
    public SubsidiaryEntity getSubsidiary() { return subsidiary; }
    public void setSubsidiary(SubsidiaryEntity subsidiary) { this.subsidiary = subsidiary; }
}
