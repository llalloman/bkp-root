package ec.com.smx.bkp.enterprise.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.enterprise.repository.IAuthorizedEnterpriseRepository;
import ec.com.smx.bkp.vo.enterprise.AuthorizedEnterpriseResponse;
import ec.com.smx.bkp.vo.role.Capability;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthorizedEnterpriseService implements IAuthorizedEnterpriseService {
    private final IAuthorizedEnterpriseRepository repository;
    public AuthorizedEnterpriseService(IAuthorizedEnterpriseRepository repository) { this.repository = repository; }
    @Override public Page<AuthorizedEnterpriseResponse> list(CatalogContext context, Capability capability, Pageable pageable) {
        if (capability == null) throw new IllegalArgumentException("Capability required");
        return repository.findForCapability(context.userId(), capability, pageable);
    }
}
