package ec.com.smx.bkp.common;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * BkpRoot message test.
 *
 * @author CWC on 05/11/2026.
 */
class BkpRootMessagesTest {

    /**
     * Test.
     */
    @Test
    void initBaseMessages() {
        Assertions.assertNotNull(BkpRootMessages.MESSAGE_RESOLVER);
    }

    /**
     * Test.
     */
    @Test
    void getUrlFindUniqueCompany() {
        Assertions.assertEquals(
            "/admCorporateData/api/v1/functionary/findUniqueCompania",
            BkpRootConstants.URL_GET_COMPANY);
    }
}
