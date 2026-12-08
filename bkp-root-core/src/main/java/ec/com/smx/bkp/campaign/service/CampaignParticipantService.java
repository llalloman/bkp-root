package ec.com.smx.bkp.campaign.service;

import ec.com.smx.bkp.campaign.entity.CampaignEntity;
import ec.com.smx.bkp.campaign.entity.CampaignParticipantEntity;
import ec.com.smx.bkp.campaign.repository.ICampaignParticipantRepository;
import ec.com.smx.bkp.campaign.repository.ICampaignRepository;
import ec.com.smx.bkp.campaign.repository.IEligibleCampaignUserRepository;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.user.entity.UserEntity;
import ec.com.smx.bkp.user.repository.IUserRepository;
import ec.com.smx.bkp.vo.campaign.CampaignParticipantCreateRequest;
import ec.com.smx.bkp.vo.campaign.CampaignParticipantResponse;
import ec.com.smx.bkp.vo.campaign.CampaignParticipantUpdateRequest;
import ec.com.smx.bkp.vo.role.Capability;
import ec.com.smx.bkp.role.service.ICapabilityAuthorizationService;
import ec.com.smx.bkp.vo.campaign.EligibleCampaignUserResponse;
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
public class CampaignParticipantService implements ICampaignParticipantService {
    private final ICampaignRepository campaigns;
    private final ICampaignParticipantRepository participants;
    private final IUserRepository users;
    private final CatalogDependencyGuard guard;
    private final CampaignAccessPolicy accessPolicy;
    private final IEligibleCampaignUserRepository eligibleUsers;
    private final ICapabilityAuthorizationService authorization;

    public CampaignParticipantService(ICampaignRepository campaigns, ICampaignParticipantRepository participants,
            IUserRepository users, CatalogDependencyGuard guard, CampaignAccessPolicy accessPolicy,
            IEligibleCampaignUserRepository eligibleUsers, ICapabilityAuthorizationService authorization) {
        this.campaigns = campaigns;
        this.participants = participants;
        this.users = users;
        this.guard = guard;
        this.accessPolicy = accessPolicy;
        this.eligibleUsers = eligibleUsers;
        this.authorization = authorization;
    }
    @Override public Page<EligibleCampaignUserResponse> eligible(CatalogContext context, UUID campaignId, String search, Pageable pageable) {
        if (search != null && search.length() > 100) throw new IllegalArgumentException("Invalid search");
        CampaignEntity campaign = findCampaign(context, campaignId, Capability.CAMPAIGN_UPDATE);
        return eligibleUsers.findEligible(campaign.getEnterprise().getId(),
                campaign.getSubsidiary() == null ? null : campaign.getSubsidiary().getId(), search, pageable);
    }
    @Override public Page<CampaignParticipantResponse> list(CatalogContext context, UUID campaignId, Pageable pageable) {
        return participants.findActive(findCampaign(context, campaignId, Capability.CAMPAIGN_READ), pageable).map(this::response);
    }
    @Override public CampaignParticipantResponse get(CatalogContext context, UUID campaignId, UUID id) {
        return response(findParticipant(findCampaign(context, campaignId, Capability.CAMPAIGN_READ), id));
    }
    @Override @Transactional
    public CampaignParticipantResponse create(CatalogContext context, UUID campaignId, CampaignParticipantCreateRequest request) {
        accessPolicy.lockForWrite();
        CampaignEntity campaign = lockCampaign(context, campaignId);
        UserEntity user = users.findActiveById(request.userId(), null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not eligible"));
        guard.lockActiveReferences(user);
        if (!authorization.isAllowed(user.getIdentitySubject(), Capability.CAMPAIGN_READ, campaign.getEnterprise().getId(),
                campaign.getSubsidiary() == null ? null : campaign.getSubsidiary().getId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not eligible");
        if (participants.hasActiveUser(campaign, user.getId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User is already a participant");
        CampaignParticipantEntity participant = new CampaignParticipantEntity();
        participant.setCampaign(campaign);
        participant.setUser(user);
        participant.setParticipantRole(normalize(request.participantRole()));
        CorporateAudit.created(participant, context, Instant.now());
        participants.save(participant);
        participants.flush();
        return response(participant);
    }
    @Override @Transactional
    public CampaignParticipantResponse update(CatalogContext context, UUID campaignId, UUID id, CampaignParticipantUpdateRequest request) {
        accessPolicy.lockForWrite();
        CampaignParticipantEntity participant = findParticipant(lockCampaign(context, campaignId), id);
        checkVersion(participant, request.version());
        participant.setParticipantRole(normalize(request.participantRole()));
        CorporateAudit.modified(participant, context, Instant.now());
        participants.flush();
        return response(participant);
    }
    @Override @Transactional
    public void deactivate(CatalogContext context, UUID campaignId, UUID id, Integer version) {
        accessPolicy.lockForWrite();
        CampaignParticipantEntity participant = findParticipant(lockCampaign(context, campaignId), id);
        checkVersion(participant, version);
        participant.setStatus(false);
        CorporateAudit.modified(participant, context, Instant.now());
        participants.flush();
    }
    private CampaignEntity findCampaign(CatalogContext context, UUID id, Capability capability) {
        return accessPolicy.findAccessible(campaigns, context, id, capability);
    }
    private CampaignEntity lockCampaign(CatalogContext context, UUID id) {
        CampaignEntity campaign = findCampaign(context, id, Capability.CAMPAIGN_UPDATE);
        guard.lockParent(campaign);
        return campaign;
    }
    private CampaignParticipantEntity findParticipant(CampaignEntity campaign, UUID id) {
        return participants.findActiveById(campaign, id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Participant not found"));
    }
    private void checkVersion(CampaignParticipantEntity entity, Integer version) {
        if (version == null || !Objects.equals(entity.getVersion(), version))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Participant was modified; reload and retry");
    }
    private String normalize(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private CampaignParticipantResponse response(CampaignParticipantEntity entity) {
        return new CampaignParticipantResponse(entity.getId(), entity.getCampaign().getId(), entity.getUser().getId(),
                entity.getUser().getUsername(), entity.getUser().getName(), entity.getVersion(), entity.getParticipantRole(),
                CorporateAudit.response(entity));
    }
}
