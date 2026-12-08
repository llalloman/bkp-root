package ec.com.smx.bkp.exception;

import java.io.Serial;

/**
 * BkpRoot Runtime Exception Class.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0.0
 */
public class BkpRootRuntimeException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 3263046821289003394L;

    /**
     * Constructor with args.
     *
     * @param message The message
     * @param cause The cause
     */
    public BkpRootRuntimeException(String message, Throwable cause) {
        super(message, cause);
    }

}
