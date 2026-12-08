package ec.com.smx.bkp.country.entity;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.io.Serial;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.UuidGenerator.Style;

/** Persistent country record using the corporate audit and optimistic-locking model. */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "ssbkptpais")
@AttributeOverride(name = "companyCode", column = @Column(name = "COMPANY_CODE"))
@Table(name = "ssbkptpais", indexes = {
        @Index(name = "ix_country_company_status", columnList = "COMPANY_CODE, STATUS")})
public class CountryEntity extends BookingAuditableEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @UuidGenerator(style = Style.VERSION_7)
    @Column(name = "country_uuid", nullable = false, updatable = false)
    private UUID countryId;

    @Column(name = "name", nullable = false, columnDefinition = "text")
    private String name;

    @Column(name = "code", nullable = false, columnDefinition = "text")
    private String code;

    @Column(name = "\"phoneCode\"", nullable = false, columnDefinition = "text")
    private String phoneCode;

    @Override
    public UUID getId() {
        return countryId;
    }
}
