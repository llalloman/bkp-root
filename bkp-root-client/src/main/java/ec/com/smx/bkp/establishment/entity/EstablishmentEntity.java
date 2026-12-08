package ec.com.smx.bkp.establishment.entity;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import ec.com.smx.bkp.city.entity.CityEntity;
import ec.com.smx.bkp.enterprise.entity.EnterpriseEntity;
import ec.com.smx.bkp.format.entity.FormatEntity;
import ec.com.smx.bkp.region.entity.RegionEntity;
import ec.com.smx.bkp.user.entity.UserEntity;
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
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.UuidGenerator.Style;

/** Establishment using the corporate audit, UUID and optimistic-locking model. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ssbkptestablecimiento", uniqueConstraints = {
        @UniqueConstraint(name = "uk_ssbkptestablecimiento_1", columnNames = "name"),
        @UniqueConstraint(name = "uk_ssbkptestablecimiento_2", columnNames = "code")}, indexes = {
        @Index(name = "ix_estab_company_status", columnList = "COMPANY_CODE, STATUS"),
        @Index(name = "ix_estab_city", columnList = "city_uuid"),
        @Index(name = "ix_estab_format", columnList = "format_uuid"),
        @Index(name = "ix_estab_enterprise", columnList = "enterprise_uuid"),
        @Index(name = "ix_estab_manager", columnList = "manager_uuid"),
        @Index(name = "ix_estab_region", columnList = "region_uuid")})
public class EstablishmentEntity extends BookingAuditableEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @UuidGenerator(style = Style.VERSION_7)
    @Column(name = "establishment_uuid", nullable = false, updatable = false)
    private UUID establishmentId;

    @Column(name = "name", nullable = false, columnDefinition = "text")
    private String name;

    @Column(name = "address", nullable = false, columnDefinition = "text")
    private String address;

    @Column(name = "code", nullable = false, columnDefinition = "text")
    private String code;

    @Column(name = "region", nullable = false, columnDefinition = "text")
    private String regionName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "city_uuid", nullable = false)
    private CityEntity city;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "format_uuid", nullable = false)
    private FormatEntity format;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enterprise_uuid", nullable = false)
    private EnterpriseEntity enterprise;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_uuid")
    private UserEntity manager;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "region_uuid", nullable = false)
    private RegionEntity region;

    @Override
    public UUID getId() {
        return establishmentId;
    }
}
