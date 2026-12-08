package ec.com.smx.bkp.subsidiary.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.subsidiary.SubsidiaryCreateRequest;
import ec.com.smx.bkp.vo.subsidiary.SubsidiaryUpdateRequest;
import ec.com.smx.bkp.vo.subsidiary.SubsidiaryResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ISubsidiaryService {
    Page<SubsidiaryResponse> list(CatalogContext context, UUID enterpriseId, Pageable pageable);
    SubsidiaryResponse get(CatalogContext context, UUID id);
    SubsidiaryResponse create(CatalogContext context, SubsidiaryCreateRequest request);
    SubsidiaryResponse update(CatalogContext context, UUID id, SubsidiaryUpdateRequest request);
    void deactivate(CatalogContext context, UUID id, Integer version);
}
