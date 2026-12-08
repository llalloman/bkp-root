package ec.com.smx.bkp.common;


import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * BkpRoot constants test.
 *
 * @author CWC on 05/11/2026.
 */
class BkpRootConstantsTest {

    /**
     * Test.
     */
    @Test
    void concatTest() {
        Assertions.assertEquals("/admProcess/api/v1/server/getCatalogList/",
            BkpRootConstants.URL_GET_CATALOG_LIST);
    }
}
