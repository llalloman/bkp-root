package ec.com.smx.bkp.subsidiary.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.subsidiary.repository.IAuthorizedSubsidiaryRepository;
import ec.com.smx.bkp.vo.role.Capability;
import ec.com.smx.bkp.vo.subsidiary.AuthorizedSubsidiaryResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthorizedSubsidiaryService implements IAuthorizedSubsidiaryService {
    private final IAuthorizedSubsidiaryRepository repository;
    public AuthorizedSubsidiaryService(IAuthorizedSubsidiaryRepository repository) { this.repository = repository; }
    @Override public Page<AuthorizedSubsidiaryResponse> list(CatalogContext context, UUID enterpriseId,
            Capability capability, Pageable pageable) {
        if (enterpriseId == null || capability == null) throw new IllegalArgumentException("Enterprise and capability required");
        return repository.findForCapability(context.userId(), enterpriseId, capability, pageable);
    }
}
