package ec.com.smx.bkp.role.service;

import ec.com.smx.bkp.role.repository.ICapabilityAuthorizationRepository;
import ec.com.smx.bkp.vo.role.Capability;
import java.util.UUID;
import ec.com.smx.bkp.vo.role.EnterpriseCapabilityPage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Evaluates each grant for the requested enterprise and optional subsidiary. */
@Service
@Transactional(readOnly = true)
public class CapabilityAuthorizationService implements ICapabilityAuthorizationService {
    private final ICapabilityAuthorizationRepository repository;

    public CapabilityAuthorizationService(ICapabilityAuthorizationRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean isAllowed(String subject, Capability capability, UUID enterpriseId, UUID subsidiaryId) {
        if (subject == null || subject.isBlank() || capability == null || enterpriseId == null) {
            return false;
        }
        return subsidiaryId == null ? repository.hasEnterpriseCapability(subject, capability, enterpriseId)
                : repository.hasSubsidiaryCapability(subject, capability, enterpriseId, subsidiaryId);
    }

    @Override
    public EnterpriseCapabilityPage listOwn(String subject, int page, int size) {
        if (subject == null || subject.isBlank() || subject.length() > 255 || page < 0 || size < 1 || size > 100
                || (long) page * size > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Invalid identity or pagination");
        }
        return repository.findOwnEnterpriseCapabilities(subject, page, size);
    }
}
