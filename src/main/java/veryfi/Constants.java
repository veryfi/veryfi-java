package veryfi;

import java.util.Arrays;
import java.util.List;

/**
 * Constants used throughout the Veryfi Java SDK.
 * <p>
 * This class contains all the constant values used for HTTP headers, request parameters,
 * and default configurations when communicating with the Veryfi API. It includes
 * standard HTTP headers, Veryfi-specific headers, parameter names, and a default
 * list of document categories.
 * </p>
 */
public final class Constants {
    private Constants() {
        // private constructor
    }
    /**
     * header for HttpRequest
     */
    public static final String ACCEPT = "Accept";
    /**
     * header for HttpRequest
     */
    public static final String USER_AGENT = "User-Agent";
    /**
     * header for HttpRequest
     */
    public static final String USER_AGENT_JAVA = "Java Veryfi-Java/2.3.0";
    /**
     * header for HttpRequest
     */
    public static final String APPLICATION_JSON = "application/json";
    /**
     * header for HttpRequest
     */
    public static final String CONTENT_TYPE = "Content-Type";
    /**
     * header for HttpRequest
     */
    public static final String CLIENT_ID = "Client-Id";
    /**
     * header for HttpRequest
     */
    public static final String AUTHORIZATION = "Authorization";
    /**
     * Prefix identifying client-scoped API keys, which authenticate as a Bearer token (no username).
     */
    public static final String BEARER_KEY_PREFIX = "vrfk_";
    /**
     * header for HttpRequest
     */
    public static final String FORM_URL_ENCODED = "application/x-www-form-urlencoded";
    /**
     * header for HttpRequest
     */
    public static final String X_VERYFI_REQUEST_TIMESTAMP = "X-Veryfi-Request-Timestamp";
    /**
     * header for HttpRequest
     */
    public static final String X_VERYFI_REQUEST_SIGNATURE = "X-Veryfi-Request-Signature";
    /**
     * header for HttpRequest
     */
    public static final String TIMESTAMP = "timestamp";
    /**
     * header for HttpRequest
     */
    public static final String SHA256 = "HmacSHA256";
    /**
     * header for HttpRequest
     */
    public static final String FILE_NAME = "file_name";
    /**
     * header for HttpRequest
     */
    public static final String FILE_DATA = "file_data";
    /**
     * header for HttpRequest
     */
    public static final String CATEGORIES = "categories";
    /**
     * header for HttpRequest
     */
    public static final String AUTO_DELETE = "auto_delete";
    /**
     * header for HttpRequest
     */
    public static final String BOOST_MODE = "boost_mode";
    /**
     * header for HttpRequest
     */
    public static final String EXTERNAL_ID = "external_id";
    /**
     * header for HttpRequest
     */
    public static final String FILE_URL = "file_url";
    /**
     * header for HttpRequest
     */
    public static final String FILE_URLS = "file_urls";
    /**
     * header for HttpRequest
     */
    public static final String MAX_PAGES_TO_PROCESS = "max_pages_to_process";
    /**
     * Request parameter for the document processing Thinking Mode. Accepted values are
     * {@code "light"} and {@code "deep"}; the field is omitted to use the standard pipeline.
     */
    public static final String THINKING = "thinking";

    /**
     * default list of categories.
     */
    public static final List<String> LIST_CATEGORIES = Arrays.asList(
            "Advertising & Marketing",
            "Automotive",
            "Bank Charges & Fees",
            "Legal & Professional Services",
            "Insurance",
            "Meals & Entertainment",
            "Office Supplies & Software",
            "Taxes & Licenses",
            "Travel",
            "Rent & Lease",
            "Repairs & Maintenance",
            "Payroll",
            "Utilities",
            "Job Supplies",
            "Grocery");
}
