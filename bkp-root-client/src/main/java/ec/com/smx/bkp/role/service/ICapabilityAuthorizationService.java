package ec.com.smx.bkp.role.service;

import ec.com.smx.bkp.vo.role.Capability;
import java.util.UUID;
import ec.com.smx.bkp.vo.role.EnterpriseCapabilityPage;

/** Internal decision only. The subject must come from an already validated token. */
public interface ICapabilityAuthorizationService {
    boolean isAllowed(String subject, Capability capability, UUID enterpriseId, UUID subsidiaryId);
    EnterpriseCapabilityPage listOwn(String subject, int page, int size);
}
