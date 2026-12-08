package ec.com.smx.bkp.subsidiary.repository;

import ec.com.smx.bkp.vo.role.Capability;
import ec.com.smx.bkp.vo.subsidiary.AuthorizedSubsidiaryResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IAuthorizedSubsidiaryRepository {
    Page<AuthorizedSubsidiaryResponse> findForCapability(String subject, UUID enterpriseId,
            Capability capability, Pageable pageable);
}
