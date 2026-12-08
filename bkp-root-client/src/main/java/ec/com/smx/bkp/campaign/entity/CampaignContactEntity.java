package ec.com.smx.bkp.campaign.entity;

import ec.com.smx.bkp.common.entity.BookingAuditableEntity;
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
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "ssbkptcontactocampania", indexes = @Index(name = "ix_campaign_contact_parent_status", columnList = "campaign_uuid,status"))
public class CampaignContactEntity extends BookingAuditableEntity {
    @Serial private static final long serialVersionUID = 1L;
    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "contact_uuid", nullable = false, updatable = false)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "campaign_uuid", nullable = false, updatable = false)
    private CampaignEntity campaign;
    @Column(name = "name", nullable = false, length = 200)
    private String name;
    @Column(name = "email", length = 254)
    private String email;
    @Column(name = "phone", length = 40)
    private String phone;
    /** Null is treated as false for contacts created before this field existed. */
    @Column(name = "quotation_recipient")
    private Boolean quotationRecipient;

    @Override public UUID getId() { return id; }
    public CampaignEntity getCampaign() { return campaign; }
    public void setCampaign(CampaignEntity value) { campaign = value; }
    public String getName() { return name; }
    public void setName(String value) { name = value; }
    public String getEmail() { return email; }
    public void setEmail(String value) { email = value; }
    public String getPhone() { return phone; }
    public void setPhone(String value) { phone = value; }
    public Boolean getQuotationRecipient() { return quotationRecipient; }
    public void setQuotationRecipient(Boolean value) { quotationRecipient = value; }
}
