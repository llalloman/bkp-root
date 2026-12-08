package ec.com.smx.bkp.util;

import java.time.Instant;
import java.time.ZoneId;

/**
 * DateUtil.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 * @since 1.0.0
 */
public final class DateUtil {

    /**
     * Constructor.
     */
    private DateUtil() {
    }

    /**
     * Obtiene la fecha actual LocalDateTime.
     *
     * @author CWC on 05/11/2026.
     * @return Date
     */
    public static Instant currentDate() {
      return Instant.from(
        Instant.now().atZone(ZoneId.systemDefault()).toInstant()
      );
    }
}
