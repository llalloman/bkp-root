package ec.com.smx.bkp.campaign.service;

import ec.com.kruger.spring.service.jpa.v3.BaseService;
import ec.com.smx.bkp.campaign.entity.CampaignEntity;
import ec.com.smx.bkp.campaign.repository.ICampaignRepository;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CorporateAudit;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.campaign.repository.ICampaignContactRepository;
import ec.com.smx.bkp.campaign.repository.ICampaignParticipantRepository;
import ec.com.smx.bkp.enterprise.repository.IEnterpriseRepository;
import ec.com.smx.bkp.subsidiary.repository.ISubsidiaryRepository;
import ec.com.smx.bkp.vo.role.Capability;
import ec.com.smx.bkp.vo.campaign.CampaignCreateRequest;
import ec.com.smx.bkp.vo.campaign.CampaignResponse;
import ec.com.smx.bkp.vo.campaign.CampaignUpdateRequest;
import java.time.Instant;
import java.time.LocalDate;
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
public class CampaignService extends BaseService<CampaignEntity, ICampaignRepository> implements ICampaignService {
    private final CatalogDependencyGuard guard;
    private final ICampaignContactRepository contacts;
    private final ICampaignParticipantRepository participants;
    private final IEnterpriseRepository enterprises;
    private final ISubsidiaryRepository subsidiaries;
    private final CampaignAccessPolicy accessPolicy;
    public CampaignService(ICampaignRepository repository, CatalogDependencyGuard guard, ICampaignContactRepository contacts,
            ICampaignParticipantRepository participants, IEnterpriseRepository enterprises, ISubsidiaryRepository subsidiaries,
            CampaignAccessPolicy accessPolicy) {
        super(repository);
        this.guard = guard;
        this.contacts = contacts;
        this.participants = participants;
        this.enterprises = enterprises;
        this.subsidiaries = subsidiaries;
        this.accessPolicy = accessPolicy;
    }

    @Override public Page<CampaignResponse> list(CatalogContext context, String search, Pageable pageable) {
        return repository.findActiveVisible(context.userId(), search, pageable).map(this::response);
    }
    @Override public CampaignResponse get(CatalogContext context, UUID id) { return response(find(context, id, Capability.CAMPAIGN_READ)); }

    @Override @Transactional
    public CampaignResponse create(CatalogContext context, CampaignCreateRequest request) {
        accessPolicy.lockForWrite();
        validateDates(request.periodStart(), request.periodEnd());
        accessPolicy.requireCreate(context, request.enterpriseId(), request.subsidiaryId());
        var enterprise = enterprises.findGlobalActiveById(request.enterpriseId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid enterprise reference"));
        var subsidiary = request.subsidiaryId() == null ? null : subsidiaries.findActive(request.subsidiaryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid subsidiary reference"));
        guard.lockActiveReferences(enterprise, subsidiary);
        if (subsidiary != null && !subsidiary.getEnterprise().getId().equals(enterprise.getId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Subsidiary does not belong to enterprise");
        CampaignEntity entity = new CampaignEntity();
        entity.setEnterprise(enterprise);
        entity.setSubsidiary(subsidiary);
        apply(entity, request.name(), request.objective(), request.periodStart(), request.periodEnd(),
                request.brand(), request.product());
        CorporateAudit.created(entity, context, Instant.now());
        repository.save(entity);
        repository.flush();
        return response(entity);
    }

    @Override @Transactional
    public CampaignResponse update(CatalogContext context, UUID id, CampaignUpdateRequest request) {
        accessPolicy.lockForWrite();
        CampaignEntity entity = find(context, id, Capability.CAMPAIGN_UPDATE);
        checkVersion(entity, request.version());
        validateDates(request.periodStart(), request.periodEnd());
        apply(entity, request.name(), request.objective(), request.periodStart(), request.periodEnd(),
                request.brand(), request.product());
        CorporateAudit.modified(entity, context, Instant.now());
        repository.update(entity);
        repository.flush();
        return response(entity);
    }

    @Override @Transactional
    public void deactivate(CatalogContext context, UUID id, Integer version) {
        accessPolicy.lockForWrite();
        CampaignEntity entity = find(context, id, Capability.CAMPAIGN_DEACTIVATE);
        guard.lockParent(entity);
        checkVersion(entity, version);
        if (contacts.hasActive(entity)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Campaign has active contacts");
        }
        if (participants.hasActive(entity)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Campaign has active participants");
        }
        entity.setStatus(false);
        CorporateAudit.modified(entity, context, Instant.now());
        repository.update(entity);
        repository.flush();
    }

    private CampaignEntity find(CatalogContext context, UUID id, Capability capability) {
        return accessPolicy.findAccessible(repository, context, id, capability);
    }
    private void checkVersion(CampaignEntity entity, Integer version) {
        if (!Objects.equals(entity.getVersion(), version)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Campaign was modified; reload and retry");
        }
    }
    private void validateDates(LocalDate start, LocalDate end) {
        if (start != null && end != null && end.isBefore(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must not precede start date");
        }
    }
    private void apply(CampaignEntity entity, String name, String objective, LocalDate start, LocalDate end,
            String brand, String product) {
        entity.setName(name.trim());
        entity.setObjective(objective);
        entity.setPeriodStart(start);
        entity.setPeriodEnd(end);
        entity.setBrand(normalize(brand));
        entity.setProduct(normalize(product));
    }
    private String normalize(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private CampaignResponse response(CampaignEntity entity) {
        return new CampaignResponse(entity.getId(), entity.getEnterprise().getId(),
                entity.getSubsidiary() == null ? null : entity.getSubsidiary().getId(), entity.getVersion(), entity.getName(), entity.getObjective(),
                entity.getPeriodStart(), entity.getPeriodEnd(), entity.getBrand(), entity.getProduct(),
                "DRAFT", CorporateAudit.response(entity));
    }
}
