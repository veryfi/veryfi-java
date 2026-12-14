package veryfi;

import veryfi.enums.HttpMethod;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Which API routes a client-scoped ({@code vrfk_}) key can call. Checked before every request, so a
 * call the backend would refuse fails early with a clear message instead of a 401/403.
 * <p>
 * Rules, in order:
 * <ol>
 *     <li>Version: {@code /api/v8/...} routes are allowed, {@code /api/v1/...} only under
 *     {@code partner/settings/api-keys}; every other version (including v7) is refused.</li>
 *     <li>Route: the routes in {@link #REFUSED} never accept Bearer keys.</li>
 * </ol>
 * Everything else on v8 (documents, line items, tags, tax lines, blueprints, {@code .../schema}, ...)
 * is allowed.
 */
public final class BearerRoutes {

    private static final Pattern V1_ALLOWED = Pattern.compile("partner/settings/api-keys(/.*)?");

    /** Routes ({@code METHOD path}, relative to {@code /api/}) that refuse Bearer keys. */
    public static final List<String> REFUSED = List.of(
            "GET v1/release-notifications",
            "GET v8/partner/client-keys",
            "POST v8/partner/client-keys",
            "POST v8/partner/client-keys/reset",
            "DELETE v8/partner/client-keys/{id}",
            "GET v8/partner/settings/tls-certificate",
            "POST v8/partner/settings/tls-certificate",
            "DELETE v8/partner/settings/tls-certificate/{certificate_id}",
            "GET v8/partner/ocr-counts",
            "GET v8/partner/tags",
            "DELETE v8/partner/tags/{tag_id}",
            "GET v8/partner/parse/mcp",
            "POST v8/partner/any-documents/sns-process",
            "POST v8/partner/bank-statements/sns-process",
            "POST v8/partner/bank-statements-set/sns-process",
            "POST v8/partner/bank-statements-set/sns-split",
            "POST v8/partner/checks/sns-process",
            "POST v8/partner/parse/sns-process",
            "POST v8/partner/parse-set/sns-process",
            "POST v8/partner/parse-set/sns-split",
            "POST v8/partner/split/sns-split"
    );

    private static final List<Pattern> REFUSED_PATTERNS = REFUSED.stream()
            .map(route -> Pattern.compile(Pattern.quote(route).replaceAll("\\{[a-z_]+}", "\\\\E[^/]+\\\\Q")))
            .toList();

    private BearerRoutes() {
        /* Private Constructor */
    }

    /**
     * Returns why a client-scoped key can't call this route, or {@code null} if it can.
     *
     * @param method       the HTTP method.
     * @param apiVersion   the API version, as in {@code /api/v<apiVersion>/}.
     * @param endpointName the path after the version, such as {@code /partner/documents/123/}.
     * @return the refusal message, or {@code null} when the route accepts Bearer keys.
     */
    public static String refusalReason(HttpMethod method, int apiVersion, String endpointName) {
        String path = endpointName.replaceAll("^/+|/+$", "");
        String route = method + " /api/v" + apiVersion + "/" + path;
        boolean versionAllowed = apiVersion == 8 || (apiVersion == 1 && V1_ALLOWED.matcher(path).matches());
        if (!versionAllowed) {
            return "Client-scoped (" + Constants.BEARER_KEY_PREFIX + ") API keys only work with API v8; "
                    + route + " needs a legacy username + API key";
        }
        String id = method + " v" + apiVersion + "/" + path;
        for (Pattern refused : REFUSED_PATTERNS) {
            if (refused.matcher(id).matches()) {
                return "Client-scoped (" + Constants.BEARER_KEY_PREFIX + ") API keys can't call " + route
                        + "; it needs a legacy username + API key";
            }
        }
        return null;
    }
}
