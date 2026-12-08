package ec.com.smx.bkp.enterprise.entity;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import ec.com.smx.bkp.country.entity.CountryEntity;
import jakarta.persistence.Column;
import jakarta.persistence.AttributeOverride;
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

/** Enterprise entity using the corporate audit, UUID and optimistic-locking model. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@AttributeOverride(name = "companyCode", column = @Column(name = "COMPANY_CODE"))
@Table(name = "ssbkptempresa", uniqueConstraints =
        @UniqueConstraint(name = "uk_ssbkptempresa_1", columnNames = "company_name"), indexes = {
        @Index(name = "ix_enterprise_company_status", columnList = "COMPANY_CODE, STATUS"),
        @Index(name = "ix_enterprise_country", columnList = "country_uuid")})
public class EnterpriseEntity extends BookingAuditableEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @UuidGenerator(style = Style.VERSION_7)
    @Column(name = "enterprise_uuid", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "company_name", nullable = false, columnDefinition = "text")
    private String companyName;

    @Column(name = "\"complaintsLimitAnswerTime\"", nullable = false)
    private Integer complaintsLimitAnswerTime;

    @Column(name = "\"goalSurveys\"", nullable = false)
    private Integer goalSurveys;

    @Column(name = "\"npsGoalEnterprise\"", nullable = false)
    private Integer npsGoalEnterprise;

    @Column(name = "\"npsGoalEstablishment\"", nullable = false)
    private Integer npsGoalEstablishment;

    @Column(name = "phone", nullable = false, columnDefinition = "text")
    private String phone;

    @Column(name = "\"logoPath\"", columnDefinition = "text")
    private String logoPath;

    @Column(name = "\"logoMime\"", columnDefinition = "text")
    private String logoMime;

    @Column(name = "\"logoBase64\"", columnDefinition = "text")
    private String logoBase64;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_uuid", nullable = false)
    private CountryEntity country;

    @Override
    public UUID getId() {
        return id;
    }
}
