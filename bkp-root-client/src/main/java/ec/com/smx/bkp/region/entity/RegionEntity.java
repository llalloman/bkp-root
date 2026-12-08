package ec.com.smx.bkp.region.entity;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import ec.com.smx.bkp.country.entity.CountryEntity;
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

/** Region using the corporate audit, UUID and optimistic-locking model. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ssbkptregion", uniqueConstraints =
        @UniqueConstraint(name = "uk_ssbkptregion_1", columnNames = "name"), indexes = {
        @Index(name = "ix_region_company_status", columnList = "COMPANY_CODE, STATUS"),
        @Index(name = "ix_region_country", columnList = "country_uuid")})
public class RegionEntity extends BookingAuditableEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @UuidGenerator(style = Style.VERSION_7)
    @Column(name = "region_uuid", nullable = false, updatable = false)
    private UUID regionId;

    @Column(name = "name", nullable = false, columnDefinition = "text")
    private String name;

    @Column(name = "id_zona")
    private Integer zoneId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_uuid", nullable = false)
    private CountryEntity country;

    @Override
    public UUID getId() {
        return regionId;
    }
}
