package ec.com.smx.bkp.common;

import ec.com.kruger.utilitario.loggin.v3.resources.MessageResolver;

/**
 * Values by environment.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
public final class BkpRootMessages {

    public static final MessageResolver MESSAGE_RESOLVER = new MessageResolver(
        "ec.com.smx.bkp.BkpRoot");

    private BkpRootMessages() {
        super();
    }

    /**
     * Get string value by key.
     *
     * @param key key propertie
     * @return value
     */
    public static String getString(String key) {
        return MESSAGE_RESOLVER.getString(key);
    }

}
