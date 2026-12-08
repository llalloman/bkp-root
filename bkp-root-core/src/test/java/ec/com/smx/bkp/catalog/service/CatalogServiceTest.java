package ec.com.smx.bkp.catalog.service;

import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import ec.com.smx.bkp.catalog.connector.ICatalogConnector;
import ec.com.smx.bkp.vo.catalog.CatalogVo;
import ec.com.smx.bkp.vo.catalog.CatalogId;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Catalog service test.
 *
 * @author CWC on 05/11/2026.
 */
@ExtendWith(MockitoExtension.class)
@Slf4j
class CatalogServiceTest {


    @InjectMocks
    private CatalogService catalogService;

    @Mock
    private ICatalogConnector catalogConnector;

    /**
     * Test.
     */
    @Test
    void testGetCatalogList() {
        List<CatalogVo> catalogs = new ArrayList<>();
        CatalogId id = new CatalogId("1",1);
        catalogs.add(CatalogVo.builder().id(id).build());
        when(this.catalogConnector.getCatalogs("1")).thenReturn(catalogs);
        List<CatalogVo> catalogVoList = this.catalogService.getCatalogs("1");
        log.info("CatalogVo list {}", catalogVoList);
        Assertions.assertEquals(1, catalogVoList.size());
    }
}
