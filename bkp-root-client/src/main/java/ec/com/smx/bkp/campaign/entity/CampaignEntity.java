package ec.com.smx.bkp.campaign.entity;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
import ec.com.smx.bkp.enterprise.entity.EnterpriseEntity;
import ec.com.smx.bkp.subsidiary.entity.SubsidiaryEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serial;
import java.time.LocalDate;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

/** Campaign draft scoped to an enterprise and, optionally, a subsidiary. */
@Entity
@Table(name = "ssbkptcampania", indexes = {
        @Index(name = "ix_campaign_owner_status", columnList = "created_by_user,status,campaign_uuid"),
        @Index(name = "ix_campaign_enterprise", columnList = "enterprise_uuid"),
        @Index(name = "ix_campaign_subsidiary", columnList = "subsidiary_uuid")})
public class CampaignEntity extends BookingAuditableEntity {
    @Serial private static final long serialVersionUID = 1L;

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "campaign_uuid", nullable = false, updatable = false)
    private UUID id;
    /** Nullable for previous local drafts; new drafts require a verified enterprise. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enterprise_uuid", updatable = false)
    private EnterpriseEntity enterprise;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subsidiary_uuid", updatable = false)
    private SubsidiaryEntity subsidiary;
    @Column(name = "name", nullable = false, length = 200)
    private String name;
    @Column(name = "objective", length = 2000)
    private String objective;
    @Column(name = "brand", length = 200)
    private String brand;
    @Column(name = "product", length = 200)
    private String product;
    @Column(name = "period_start")
    private LocalDate periodStart;
    @Column(name = "period_end")
    private LocalDate periodEnd;

    @Override public UUID getId() { return id; }
    public EnterpriseEntity getEnterprise() { return enterprise; }
    public void setEnterprise(EnterpriseEntity enterprise) { this.enterprise = enterprise; }
    public SubsidiaryEntity getSubsidiary() { return subsidiary; }
    public void setSubsidiary(SubsidiaryEntity subsidiary) { this.subsidiary = subsidiary; }
    public String getName() { return name; }
    public void setName(String value) { name = value; }
    public String getObjective() { return objective; }
    public void setObjective(String value) { objective = value; }
    public String getBrand() { return brand; }
    public void setBrand(String value) { brand = value; }
    public String getProduct() { return product; }
    public void setProduct(String value) { product = value; }
    public LocalDate getPeriodStart() { return periodStart; }
    public void setPeriodStart(LocalDate value) { periodStart = value; }
    public LocalDate getPeriodEnd() { return periodEnd; }
    public void setPeriodEnd(LocalDate value) { periodEnd = value; }
}
