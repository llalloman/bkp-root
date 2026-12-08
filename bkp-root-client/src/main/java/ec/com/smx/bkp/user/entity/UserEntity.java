package ec.com.smx.bkp.user.entity;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serial;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.UuidGenerator.Style;

/** User profile using the corporate audit, UUID and optimistic-locking model. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ssbkptusuario", uniqueConstraints = {
        @UniqueConstraint(name = "uk_ssbkptusuario_1", columnNames = "username"),
        @UniqueConstraint(name = "uk_ssbkptusuario_2", columnNames = "email")}, indexes = {
        @Index(name = "ix_user_company_status", columnList = "COMPANY_CODE, STATUS"),
        @Index(name = "uk_user_identity_subject", columnList = "identity_subject", unique = true)})
public class UserEntity extends BookingAuditableEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @UuidGenerator(style = Style.VERSION_7)
    @Column(name = "user_uuid", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "username", nullable = false, columnDefinition = "text")
    private String username;

    @Column(name = "email", nullable = false, columnDefinition = "text")
    private String email;

    @Column(name = "name", nullable = false, columnDefinition = "text")
    private String name;

    /** Keycloak subject for this application profile, when linked. */
    @Column(name = "identity_subject", length = 255)
    private String identitySubject;

    @ColumnDefault("false")
    @Column(name = "busy", nullable = false)
    private Boolean busy;

    @Override
    public UUID getId() {
        return id;
    }
}
