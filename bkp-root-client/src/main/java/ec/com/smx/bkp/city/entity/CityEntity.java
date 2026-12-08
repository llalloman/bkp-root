package ec.com.smx.bkp.city.entity;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import ec.com.smx.bkp.country.entity.CountryEntity;
import ec.com.smx.bkp.region.entity.RegionEntity;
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

/** City using the corporate audit, UUID and optimistic-locking model. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ssbkptciudad", indexes = {
        @Index(name = "ix_city_company_status", columnList = "COMPANY_CODE, STATUS"),
        @Index(name = "ix_city_country", columnList = "country_uuid"),
        @Index(name = "ix_city_region", columnList = "region_uuid")})
public class CityEntity extends BookingAuditableEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @UuidGenerator(style = Style.VERSION_7)
    @Column(name = "city_uuid", nullable = false, updatable = false)
    private UUID cityId;

    @Column(name = "name", nullable = false, columnDefinition = "text")
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_uuid", nullable = false)
    private CountryEntity country;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_uuid")
    private RegionEntity region;

    @Override
    public UUID getId() {
        return cityId;
    }
}
