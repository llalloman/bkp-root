package ec.com.smx.bkp.catalog.connector;

import ec.com.smx.bkp.vo.catalog.CatalogVo;
import java.util.List;

/**
 * Catalog Service specification.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@FunctionalInterface
public interface ICatalogConnector {

    /**
     * Find the list catalog by Type.
     *
     * @return An array of CatalogVo
     */
    List<CatalogVo> getCatalogs(String catalogType);

}
