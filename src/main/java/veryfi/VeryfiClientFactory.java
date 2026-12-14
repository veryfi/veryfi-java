package veryfi;

import veryfi.services.ClientImpl;

import java.net.http.HttpClient;

/**
 * Factory for creating instances of {@link Client}.
 */
public final class VeryfiClientFactory {

    private VeryfiClientFactory() {
        /* Private Constructor */
    }

    /**
     * Creates an instance of {@link Client}.
     * @param clientId the {@link String} provided by Veryfi.
     * @param clientSecret the {@link String} provided by Veryfi.
     * @param username the {@link String} provided by Veryfi.
     * @param apiKey the {@link String} provided by Veryfi.
     * @return the new instance with default api version (8).
     */
    public static Client createClient(String clientId, String clientSecret, String username, String apiKey) {
        int apiVersion = 8;
        return new ClientImpl(clientId, clientSecret, username, apiKey, apiVersion);
    }

    /**
     * Creates an instance of {@link Client}.
     * @param clientId     the {@link String} provided by Veryfi.
     * @param clientSecret the {@link String} provided by Veryfi.
     * @param username     the {@link String} provided by Veryfi.
     * @param apiKey       the {@link String} provided by Veryfi.
     * @param apiVersion   the {link int} api version to use Veryfi.
     * @return             the new instance with custom api version.
     */
    public static Client createClient(String clientId, String clientSecret, String username, String apiKey, int apiVersion) {
        return new ClientImpl(clientId, clientSecret, username, apiKey, apiVersion);
    }

    /**
     * Creates an instance of {@link Client}.
     * @param clientId     the {@link String} provided by Veryfi.
     * @param clientSecret the {@link String} provided by Veryfi.
     * @param username     the {@link String} provided by Veryfi.
     * @param apiKey       the {@link String} provided by Veryfi.
     * @param apiVersion   the {link int} api version to use Veryfi.
     * @param httpClient   {@link HttpClient} for the Veryfi API
     * @return             the new instance with custom api version.
     */
    public static Client createClient(String clientId, String clientSecret, String username, String apiKey, int apiVersion, HttpClient httpClient) {
        return new ClientImpl(clientId, clientSecret, username, apiKey, apiVersion, httpClient);
    }

    /**
     * Creates an instance of {@link Client} using a client-scoped API key (starts with
     * {@code vrfk_}), which authenticates as {@code Authorization: Bearer <apiKey>} and needs no
     * username.
     * @param clientId     the {@link String} provided by Veryfi.
     * @param clientSecret the {@link String} provided by Veryfi.
     * @param apiKey       the client-scoped {@link String} API key (starts with {@code vrfk_}).
     * @return             the new instance with default api version (8).
     * @throws IllegalArgumentException if {@code apiKey} is not a client-scoped ({@code vrfk_}) key.
     */
    public static Client createClient(String clientId, String clientSecret, String apiKey) {
        return createClient(clientId, clientSecret, apiKey, 8);
    }

    /**
     * Creates an instance of {@link Client} using a client-scoped API key (starts with
     * {@code vrfk_}), which needs no username.
     * @param clientId     the {@link String} provided by Veryfi.
     * @param clientSecret the {@link String} provided by Veryfi.
     * @param apiKey       the client-scoped {@link String} API key (starts with {@code vrfk_}).
     * @param apiVersion   the {@code int} api version to use Veryfi.
     * @return             the new instance with custom api version.
     * @throws IllegalArgumentException if {@code apiKey} is not a client-scoped ({@code vrfk_}) key.
     */
    public static Client createClient(String clientId, String clientSecret, String apiKey, int apiVersion) {
        requireClientScopedKey(apiKey);
        return new ClientImpl(clientId, clientSecret, null, apiKey, apiVersion);
    }

    /**
     * Creates an instance of {@link Client} using a client-scoped API key (starts with
     * {@code vrfk_}), which needs no username.
     * @param clientId     the {@link String} provided by Veryfi.
     * @param clientSecret the {@link String} provided by Veryfi.
     * @param apiKey       the client-scoped {@link String} API key (starts with {@code vrfk_}).
     * @param apiVersion   the {@code int} api version to use Veryfi.
     * @param httpClient   {@link HttpClient} for the Veryfi API
     * @return             the new instance with custom api version.
     * @throws IllegalArgumentException if {@code apiKey} is not a client-scoped ({@code vrfk_}) key.
     */
    public static Client createClient(String clientId, String clientSecret, String apiKey, int apiVersion, HttpClient httpClient) {
        requireClientScopedKey(apiKey);
        return new ClientImpl(clientId, clientSecret, null, apiKey, apiVersion, httpClient);
    }

    private static void requireClientScopedKey(String apiKey) {
        if (!Credentials.isClientScopedKey(apiKey)) {
            throw new IllegalArgumentException("A username is required unless apiKey is a client-scoped key starting with \""
                    + Constants.BEARER_KEY_PREFIX + "\"");
        }
    }
}
