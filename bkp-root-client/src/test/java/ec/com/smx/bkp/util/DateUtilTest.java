package ec.com.smx.bkp.util;

import java.time.Instant;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Date util test.
 *
 * @author CWC on 05/11/2026.
 */
@ExtendWith(MockitoExtension.class)
class DateUtilTest {

    /**
     * Test.
     */
    @Test
    void currentDateTest() {
        Instant date = DateUtil.currentDate();
        Assertions.assertNotNull(date);
    }
}
