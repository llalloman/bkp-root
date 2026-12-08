package ec.com.smx.bkp.exception;

import java.io.Serial;

/**
 * Entity not Found Exception Class.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
public class EntityNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 10L;

    /**
     * EntityNotFoundException message constructor.
     *
     * @param message Message o exception
     */
    public EntityNotFoundException(String message) {
        super(message);
    }
}
