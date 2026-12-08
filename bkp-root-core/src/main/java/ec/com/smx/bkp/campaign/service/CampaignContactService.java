package ec.com.smx.bkp.campaign.service;

import ec.com.smx.bkp.campaign.entity.CampaignContactEntity;
import ec.com.smx.bkp.campaign.entity.CampaignEntity;
import ec.com.smx.bkp.campaign.repository.ICampaignRepository;
import ec.com.smx.bkp.campaign.repository.ICampaignContactRepository;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.vo.campaign.CampaignContactCreateRequest;
import ec.com.smx.bkp.vo.campaign.CampaignContactResponse;
import ec.com.smx.bkp.vo.campaign.CampaignContactUpdateRequest;
import ec.com.smx.bkp.vo.role.Capability;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class CampaignContactService implements ICampaignContactService {
    private final ICampaignRepository campaigns;
    private final ICampaignContactRepository contacts;
    private final CatalogDependencyGuard guard;
    private final CampaignAccessPolicy accessPolicy;

    public CampaignContactService(ICampaignRepository campaigns, ICampaignContactRepository contacts, CatalogDependencyGuard guard,
            CampaignAccessPolicy accessPolicy) {
        this.campaigns = campaigns;
        this.contacts = contacts;
        this.guard = guard;
        this.accessPolicy = accessPolicy;
    }

    @Override
    public Page<CampaignContactResponse> list(CatalogContext context, UUID campaignId, Pageable pageable) {
        CampaignEntity campaign = findCampaign(context, campaignId, Capability.CAMPAIGN_READ);
        return contacts.findActive(campaign, pageable).map(this::response);
    }

    @Override public CampaignContactResponse get(CatalogContext context, UUID campaignId, UUID contactId) {
        return response(findContact(findCampaign(context, campaignId, Capability.CAMPAIGN_READ), contactId));
    }

    @Override @Transactional
    public CampaignContactResponse create(CatalogContext context, UUID campaignId, CampaignContactCreateRequest request) {
        accessPolicy.lockForWrite();
        CampaignEntity campaign = lockCampaign(context, campaignId);
        CampaignContactEntity contact = new CampaignContactEntity();
        contact.setCampaign(campaign);
        apply(contact, request.name(), request.email(), request.phone(), request.quotationRecipient());
        CorporateAudit.created(contact, context, Instant.now());
        contacts.save(contact);
        contacts.flush();
        return response(contact);
    }

    @Override @Transactional
    public CampaignContactResponse update(CatalogContext context, UUID campaignId, UUID contactId, CampaignContactUpdateRequest request) {
        accessPolicy.lockForWrite();
        CampaignContactEntity contact = findContact(lockCampaign(context, campaignId), contactId);
        checkVersion(contact, request.version());
        apply(contact, request.name(), request.email(), request.phone(), request.quotationRecipient());
        CorporateAudit.modified(contact, context, Instant.now());
        contacts.flush();
        return response(contact);
    }

    @Override @Transactional
    public void deactivate(CatalogContext context, UUID campaignId, UUID contactId, Integer version) {
        accessPolicy.lockForWrite();
        CampaignContactEntity contact = findContact(lockCampaign(context, campaignId), contactId);
        checkVersion(contact, version);
        contact.setStatus(false);
        CorporateAudit.modified(contact, context, Instant.now());
        contacts.flush();
    }

    private CampaignEntity findCampaign(CatalogContext context, UUID id, Capability capability) {
        return accessPolicy.findAccessible(campaigns, context, id, capability);
    }
    private CampaignEntity lockCampaign(CatalogContext context, UUID id) {
        CampaignEntity campaign = findCampaign(context, id, Capability.CAMPAIGN_UPDATE);
        guard.lockParent(campaign);
        return campaign;
    }
    private CampaignContactEntity findContact(CampaignEntity campaign, UUID id) {
        return contacts.findActiveById(campaign, id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact not found"));
    }
    private void checkVersion(CampaignContactEntity contact, Integer version) {
        if (version == null || !Objects.equals(version, contact.getVersion()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact was modified; reload and retry");
    }
    private void apply(CampaignContactEntity contact, String name, String email, String phone, Boolean quotationRecipient) {
        if (Boolean.TRUE.equals(quotationRecipient) && (email == null || email.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quotation recipient requires an email address");
        }
        contact.setName(name.trim());
        contact.setEmail(email == null || email.isBlank() ? null : email.trim());
        contact.setPhone(phone == null || phone.isBlank() ? null : phone.trim());
        contact.setQuotationRecipient(Boolean.TRUE.equals(quotationRecipient));
    }
    private CampaignContactResponse response(CampaignContactEntity contact) {
        return new CampaignContactResponse(contact.getId(), contact.getCampaign().getId(), contact.getVersion(),
                contact.getName(), contact.getEmail(), contact.getPhone(), Boolean.TRUE.equals(contact.getQuotationRecipient()),
                CorporateAudit.response(contact));
    }
}
