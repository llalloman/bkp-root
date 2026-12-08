package ec.com.smx.bkp.establishment.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.establishment.EstablishmentCreateRequest;
import ec.com.smx.bkp.vo.establishment.EstablishmentUpdateRequest;
import ec.com.smx.bkp.vo.establishment.EstablishmentResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Application contract for establishment. */
public interface IEstablishmentService {
    Page<EstablishmentResponse> list(CatalogContext context, Pageable pageable);
    EstablishmentResponse get(CatalogContext context, UUID id);
    EstablishmentResponse create(CatalogContext context, EstablishmentCreateRequest request);
    EstablishmentResponse update(CatalogContext context, UUID id, EstablishmentUpdateRequest request);
    void deactivate(CatalogContext context, UUID id, Integer version);
}
