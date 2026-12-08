package ec.com.smx.bkp.enterprise.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.enterprise.AuthorizedEnterpriseResponse;
import ec.com.smx.bkp.vo.role.Capability;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IAuthorizedEnterpriseService {
    Page<AuthorizedEnterpriseResponse> list(CatalogContext context, Capability capability, Pageable pageable);
}
