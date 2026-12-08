package ec.com.smx.bkp.role.repository;

import ec.com.smx.bkp.vo.role.Capability;
import java.util.UUID;
import ec.com.smx.bkp.vo.role.EnterpriseCapabilityPage;

/** Resolves a capability and its enterprise through the same active role. */
public interface ICapabilityAuthorizationRepository {
    boolean hasEnterpriseCapability(String subject, Capability capability, UUID enterpriseId);
    boolean hasSubsidiaryCapability(String subject, Capability capability, UUID enterpriseId, UUID subsidiaryId);
    EnterpriseCapabilityPage findOwnEnterpriseCapabilities(String subject, int page, int size);
}
