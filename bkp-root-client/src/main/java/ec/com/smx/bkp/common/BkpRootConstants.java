package ec.com.smx.bkp.common;

/**
 * Global Constants specification.
 * This class is a data class used for storing global constants.
 * It contains only static final fields and is not meant to have any behavior or state.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
public final class BkpRootConstants {

    public static final String URL_GET_CATALOG_LIST = "/admProcess/api/v1/server/getCatalogList/";
    public static final String URL_GET_COMPANY = "/admCorporateData/api/v1/functionary/findUniqueCompania";
    public static final String CLIENT_ID = "BASE-WS";
    public static final String CONTEXT = "baseapp";
    public static final String FOLDER = "DOCUMENTOS";
    public static final String STATUS_ACT = "ACT";
    public static final String STATUS_INA = "INA";
    public static final String SYSTEM_ID = "KBASE";
    public static final String SECRET = BkpRootMessages.getString("base.ws.client.secret");

    // Private constructor to prevent instantiation
    private BkpRootConstants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Utility method to get all constants as a string representation.
     *
     * @return A string representation of all constants.
     */
    public static String getConstantsInfo() {
        return String.format("URL_GET_CATALOG_LIST: %s, URL_GET_COMPANY: %s, CLIENT_ID: %s, CONTEXT: %s, FOLDER: %s, STATUS_ACT: %s, STATUS_INA: %s, SYSTEM_ID: %s, SECRET: %s",
                URL_GET_CATALOG_LIST, URL_GET_COMPANY, CLIENT_ID, CONTEXT, FOLDER, STATUS_ACT, STATUS_INA, SYSTEM_ID, SECRET);
    }
}
