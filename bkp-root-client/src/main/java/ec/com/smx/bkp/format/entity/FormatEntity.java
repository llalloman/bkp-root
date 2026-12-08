package ec.com.smx.bkp.format.entity;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import ec.com.smx.bkp.enterprise.entity.EnterpriseEntity;
import ec.com.smx.bkp.subsidiary.entity.SubsidiaryEntity;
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

/** Format using the corporate audit, UUID and optimistic-locking model. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ssbkptformato", uniqueConstraints =
        @UniqueConstraint(name = "uk_ssbkptformato_1", columnNames = "name"), indexes = {
        @Index(name = "ix_format_company_status", columnList = "COMPANY_CODE, STATUS"),
        @Index(name = "ix_format_enterprise", columnList = "enterprise_uuid"),
        @Index(name = "ix_format_subsidiary", columnList = "subsidiary_uuid")})
public class FormatEntity extends BookingAuditableEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @UuidGenerator(style = Style.VERSION_7)
    @Column(name = "format_uuid", nullable = false, updatable = false)
    private UUID formatId;

    @Column(name = "name", nullable = false, columnDefinition = "text")
    private String name;

    @ColumnDefault("0")
    @Column(name = "\"goalComplaints\"", nullable = false)
    private Integer goalComplaints;

    @ColumnDefault("0")
    @Column(name = "\"goalCongratulations\"", nullable = false)
    private Integer goalCongratulations;

    @ColumnDefault("0")
    @Column(name = "\"goalSurveys\"", nullable = false)
    private Integer goalSurveys;

    @Column(name = "logo")
    private byte[] logo;

    @Column(name = "type", columnDefinition = "text")
    private String type;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enterprise_uuid", nullable = false)
    private EnterpriseEntity enterprise;

    /** Nullable for formats created before the subsidiary catalog was introduced. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subsidiary_uuid", updatable = false)
    private SubsidiaryEntity subsidiary;

    @Override
    public UUID getId() {
        return formatId;
    }
}
