package ec.com.smx.bkp.subsidiary.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.role.Capability;
import ec.com.smx.bkp.vo.subsidiary.AuthorizedSubsidiaryResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IAuthorizedSubsidiaryService {
    Page<AuthorizedSubsidiaryResponse> list(CatalogContext context, UUID enterpriseId,
            Capability capability, Pageable pageable);
}
