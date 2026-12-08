package ec.com.smx.bkp.enterprise.repository;

import ec.com.smx.bkp.vo.enterprise.AuthorizedEnterpriseResponse;
import ec.com.smx.bkp.vo.role.Capability;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IAuthorizedEnterpriseRepository {
    Page<AuthorizedEnterpriseResponse> findForCapability(String subject, Capability capability, Pageable pageable);
}
