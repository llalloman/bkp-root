package ec.com.smx.bkp.format.service;

import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.vo.format.FormatCreateRequest;
import ec.com.smx.bkp.vo.format.FormatResponse;
import ec.com.smx.bkp.vo.format.FormatUpdateRequest;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Application contract for UUID based format operations. */
public interface IFormatService {
    Page<FormatResponse> list(CatalogContext context, Pageable pageable);
    FormatResponse get(CatalogContext context, UUID id);
    FormatResponse create(CatalogContext context, FormatCreateRequest request);
    FormatResponse update(CatalogContext context, UUID id, FormatUpdateRequest request);
    void deactivate(CatalogContext context, UUID id, Integer version);
}
