package ec.com.smx.bkp.exception;

import java.io.Serial;

/**
 * BkpRoot Exception Class.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0.0
 */
public class BkpRootException extends Exception {

    @Serial
    private static final long serialVersionUID = 3263046821289003394L;

    /**
     * Constructor.
     */
    public BkpRootException() {
        super();
    }

    /**
     * Constructor with args.
     *
     * @param message The message
     * @param cause The cause
     */
    public BkpRootException(String message, Throwable cause) {
        super(message, cause);
    }

}
