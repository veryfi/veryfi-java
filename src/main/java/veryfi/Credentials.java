package veryfi;

import java.net.http.HttpClient;

/**
 * Veryfi credentials for API access
 */
public class Credentials {

    public final String clientId;
    public final String clientSecret;
    public final String username;
    public final String apiKey;

    /**
     * Creates an instance of {@link NetworkClient}.
     *
     * @param clientId     the {@link String} provided by Veryfi.
     * @param clientSecret the {@link String} provided by Veryfi.
     * @param username     the {@link String} provided by Veryfi; may be {@code null} or empty for
     *                     client-scoped ({@code vrfk_}) keys.
     * @param apiKey       the {@link String} provided by Veryfi.
     */
    public Credentials(String clientId, String clientSecret, String username, String apiKey) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.username = username;
        this.apiKey = apiKey;
    }

    /**
     * Creates credentials for a client-scoped (vrfk_) API key, which authenticates as a Bearer
     * token and needs no username.
     *
     * @param clientId     the {@link String} provided by Veryfi.
     * @param clientSecret the {@link String} provided by Veryfi.
     * @param apiKey       the client-scoped {@link String} API key (starts with {@code vrfk_}).
     */
    public Credentials(String clientId, String clientSecret, String apiKey) {
        this(clientId, clientSecret, null, apiKey);
    }

    /**
     * Whether {@code apiKey} is a client-scoped key, which authenticates as a Bearer token.
     *
     * @param apiKey the {@link String} API key.
     * @return {@code true} if the key starts with {@code vrfk_}.
     */
    public static boolean isClientScopedKey(String apiKey) {
        return apiKey != null && apiKey.startsWith(Constants.BEARER_KEY_PREFIX);
    }

}
