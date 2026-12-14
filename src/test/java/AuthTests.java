import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import veryfi.Client;
import veryfi.BearerRoutes;
import veryfi.Credentials;
import veryfi.NetworkClient;
import veryfi.enums.HttpMethod;
import veryfi.services.ClientImpl;
import veryfi.VeryfiClientFactory;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Checks the Authorization header: client-scoped {@code vrfk_} keys are sent as a Bearer token with no
 * username, every other key as legacy {@code apikey <username>:<key>}. CLIENT-ID and the request
 * signature are sent either way.
 */
class AuthTests {

    HttpClient httpClient;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setup() throws IOException, InterruptedException {
        httpClient = mock(HttpClient.class);
        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        when(httpClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any())).thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("{}");
    }

    @Test
    void legacyKeyUsesApikeyHeader() throws Exception {
        HttpHeaders headers = send(VeryfiClientFactory.createClient("cid", "secret", "user", "legacykey", 8, httpClient));
        Assertions.assertEquals("apikey user:legacykey", headers.firstValue("Authorization").orElseThrow());
        assertClientIdAndSignature(headers);
    }

    @Test
    void clientScopedKeyUsesBearerHeaderWithoutUsername() throws Exception {
        HttpHeaders headers = send(VeryfiClientFactory.createClient("cid", "secret", "vrfk_abc123", 8, httpClient));
        Assertions.assertEquals("Bearer vrfk_abc123", headers.firstValue("Authorization").orElseThrow());
        assertClientIdAndSignature(headers);
    }

    @Test
    void clientScopedKeyAcceptsEmptyOrNullUsername() throws Exception {
        for (String username : new String[]{"", null}) {
            setup(); // fresh mock per request
            HttpHeaders headers = send(VeryfiClientFactory.createClient("cid", "secret", username, "vrfk_abc123", 8, httpClient));
            Assertions.assertEquals("Bearer vrfk_abc123", headers.firstValue("Authorization").orElseThrow());
            assertClientIdAndSignature(headers);
        }
    }

    @Test
    void clientScopedKeyIgnoresUsername() throws Exception {
        HttpHeaders headers = send(VeryfiClientFactory.createClient("cid", "secret", "user", "vrfk_xyz", 8, httpClient));
        Assertions.assertEquals("Bearer vrfk_xyz", headers.firstValue("Authorization").orElseThrow());
    }

    @Test
    void prefixMustBeAtTheStart() throws Exception {
        HttpHeaders headers = send(VeryfiClientFactory.createClient("cid", "secret", "user", "xvrfk_abc", 8, httpClient));
        Assertions.assertEquals("apikey user:xvrfk_abc", headers.firstValue("Authorization").orElseThrow());
    }

    @Test
    void prefixIsCaseSensitive() throws Exception {
        HttpHeaders headers = send(VeryfiClientFactory.createClient("cid", "secret", "user", "VRFK_abc", 8, httpClient));
        Assertions.assertEquals("apikey user:VRFK_abc", headers.firstValue("Authorization").orElseThrow());
    }

    @Test
    void usernameLessFactoryRejectsLegacyKeys() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> VeryfiClientFactory.createClient("cid", "secret", "legacykey"));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> VeryfiClientFactory.createClient("cid", "secret", "xvrfk_abc", 8, httpClient));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> VeryfiClientFactory.createClient("cid", "secret", null, 8));
    }

    @Test
    void usernameLessFactoryDefaultsWork() {
        Assertions.assertNotNull(VeryfiClientFactory.createClient("cid", "secret", "vrfk_abc"));
        Assertions.assertNotNull(VeryfiClientFactory.createClient("cid", "secret", "vrfk_abc", 8));
    }

    @Test
    void clientScopedKeyRejectedOnOtherApiVersions() {
        IllegalArgumentException e = Assertions.assertThrows(IllegalArgumentException.class,
                () -> VeryfiClientFactory.createClient("cid", "secret", "vrfk_abc", 7));
        Assertions.assertTrue(e.getMessage().contains("only work with API v8"), e.getMessage());
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> VeryfiClientFactory.createClient("cid", "secret", "vrfk_abc", 7, httpClient));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> VeryfiClientFactory.createClient("cid", "secret", "user", "vrfk_abc", 7));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> VeryfiClientFactory.createClient("cid", "secret", "user", "vrfk_abc", 9, httpClient));
    }

    @Test
    void clientScopedKeyOnV8SendsV8Request() throws Exception {
        Client client = VeryfiClientFactory.createClient("cid", "secret", "vrfk_abc", 8, httpClient);
        HttpHeaders headers = send(client);
        Assertions.assertEquals("Bearer vrfk_abc", headers.firstValue("Authorization").orElseThrow());
        Assertions.assertTrue(lastUri().getPath().startsWith("/api/v8/"), lastUri().toString());
    }

    @Test
    void legacyKeyStillWorksOnV7() throws Exception {
        HttpHeaders headers = send(VeryfiClientFactory.createClient("cid", "secret", "user", "legacykey", 7, httpClient));
        Assertions.assertEquals("apikey user:legacykey", headers.firstValue("Authorization").orElseThrow());
        Assertions.assertTrue(lastUri().getPath().startsWith("/api/v7/"), lastUri().toString());
        Assertions.assertNotNull(VeryfiClientFactory.createClient("cid", "secret", "user", "legacykey", 7));
    }

    /** Calls any route directly, to check routes the SDK itself doesn't wrap. */
    static class RawClient extends NetworkClient {
        RawClient(String apiKey, int apiVersion, HttpClient httpClient) {
            super(new Credentials("cid", "secret", "user", apiKey), apiVersion, httpClient);
        }

        String call(HttpMethod method, String endpointName) {
            return request(method, endpointName, new org.json.JSONObject());
        }
    }

    @Test
    void refusedRoutesFailBeforeSending() throws Exception {
        String[][] refused = {
                {"GET", "/partner/ocr-counts/"},
                {"GET", "/partner/tags/"},
                {"DELETE", "/partner/tags/123/"},
                {"GET", "/partner/client-keys/"},
                {"POST", "/partner/client-keys/reset/"},
                {"DELETE", "/partner/client-keys/9"},
                {"GET", "/partner/settings/tls-certificate/"},
                {"DELETE", "/partner/settings/tls-certificate/42/"},
        };
        RawClient client = new RawClient("vrfk_abc", 8, httpClient);
        for (String[] route : refused) {
            IllegalArgumentException e = Assertions.assertThrows(IllegalArgumentException.class,
                    () -> client.call(HttpMethod.valueOf(route[0]), route[1]), route[1]);
            Assertions.assertTrue(e.getMessage().contains("can't call " + route[0] + " /api/v8"), e.getMessage());
        }
        verify(httpClient, never()).send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any());
    }

    @Test
    void everyRefusedRouteIsRefused() {
        for (String route : BearerRoutes.REFUSED) {
            String[] parts = route.split(" ", 2);
            int version = Integer.parseInt(parts[1].substring(1, parts[1].indexOf('/')));
            String endpoint = parts[1].substring(parts[1].indexOf('/')).replaceAll("\\{[a-z_]+}", "abc123");
            Assertions.assertNotNull(BearerRoutes.refusalReason(HttpMethod.valueOf(parts[0]), version, endpoint), route);
        }
    }

    @Test
    void routesOpenToBearerKeysAreAllowed() {
        String[][] allowed = {
                // Every route the SDK calls.
                {"GET", "/partner/documents/"}, {"POST", "/partner/documents/"},
                {"GET", "/partner/documents/1/"}, {"PUT", "/partner/documents/1/"}, {"DELETE", "/partner/documents/1/"},
                {"POST", "/partner/documents/1/tags/"},
                {"GET", "/partner/documents/1/line-items/"}, {"POST", "/partner/documents/1/line-items/"},
                {"DELETE", "/partner/documents/1/line-items/"}, {"GET", "/partner/documents/1/line-items/2"},
                {"PUT", "/partner/documents/1/line-items/2"}, {"DELETE", "/partner/documents/1/line-items/2"},
                {"GET", "/partner/any-documents/"}, {"POST", "/partner/bank-statements/"},
                {"GET", "/partner/business-cards/1/"}, {"DELETE", "/partner/checks/1/"},
                {"GET", "/partner/w2s/"}, {"POST", "/partner/w9s/"}, {"GET", "/partner/w-8ben-e/1/"},
                {"DELETE", "/partner/contracts/1/"}, {"POST", "/partner/classify/"},
                {"POST", "/partner/documents-set/"}, {"GET", "/partner/documents-set/1/"},
                // Opened up by PLAT-9702.
                {"GET", "/partner/documents/1/tax-lines/"}, {"PUT", "/partner/documents/1/tax-lines/2"},
                {"POST", "/partner/parse/mcp"}, {"GET", "/partner/blueprints/"},
                {"GET", "/partner/documents/schema/"}, {"GET", "/partner/any-documents/schema"},
                // Per-document tags are fine; only the global /partner/tags is refused.
                {"GET", "/partner/documents/1/tags/"}, {"DELETE", "/partner/documents/1/tags/7"},
        };
        for (String[] route : allowed) {
            Assertions.assertNull(BearerRoutes.refusalReason(HttpMethod.valueOf(route[0]), 8, route[1]), route[0] + " " + route[1]);
        }
    }

    @Test
    void versionRuleAllowsV1ApiKeysOnly() {
        Assertions.assertNull(BearerRoutes.refusalReason(HttpMethod.GET, 1, "/partner/settings/api-keys/"));
        Assertions.assertNull(BearerRoutes.refusalReason(HttpMethod.GET, 1, "/partner/settings/api-keys/verify"));
        Assertions.assertNull(BearerRoutes.refusalReason(HttpMethod.POST, 1, "/partner/settings/api-keys/5/rotate/"));
        Assertions.assertNotNull(BearerRoutes.refusalReason(HttpMethod.GET, 1, "/release-notifications/"));
        Assertions.assertNotNull(BearerRoutes.refusalReason(HttpMethod.GET, 1, "/partner/documents/"));
        Assertions.assertNotNull(BearerRoutes.refusalReason(HttpMethod.GET, 7, "/partner/documents/"));
        Assertions.assertNotNull(BearerRoutes.refusalReason(HttpMethod.GET, 7, "/partner/tags/"));
        Assertions.assertNotNull(BearerRoutes.refusalReason(HttpMethod.GET, 9, "/partner/documents/"));
    }

    @Test
    void v7FailsBeforeSendingEvenWithoutTheFactory() throws Exception {
        ClientImpl client = new ClientImpl("cid", "secret", null, "vrfk_abc", 7, httpClient);
        IllegalArgumentException e = Assertions.assertThrows(IllegalArgumentException.class, () -> client.getDocument("1"));
        Assertions.assertTrue(e.getMessage().contains("only work with API v8"), e.getMessage());
        Assertions.assertThrows(IllegalArgumentException.class, () -> client.getDocumentAsync("1"));
        verify(httpClient, never()).send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any());
    }

    @Test
    void legacyKeysAreNeverGuarded() throws Exception {
        new RawClient("legacykey", 8, httpClient).call(HttpMethod.GET, "/partner/ocr-counts/");
        verify(httpClient).send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any());
    }

    @Test
    void isClientScopedKey() {
        Assertions.assertTrue(Credentials.isClientScopedKey("vrfk_abc"));
        Assertions.assertFalse(Credentials.isClientScopedKey("xvrfk_abc"));
        Assertions.assertFalse(Credentials.isClientScopedKey("vrfk"));
        Assertions.assertFalse(Credentials.isClientScopedKey(""));
        Assertions.assertFalse(Credentials.isClientScopedKey(null));
        Assertions.assertNull(new Credentials("cid", "secret", "vrfk_abc").username);
    }

    private HttpHeaders send(Client client) throws IOException, InterruptedException {
        client.getDocument("123");
        ArgumentCaptor<HttpRequest> request = ArgumentCaptor.forClass(HttpRequest.class);
        verify(httpClient).send(request.capture(), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any());
        return request.getValue().headers();
    }

    private java.net.URI lastUri() throws IOException, InterruptedException {
        ArgumentCaptor<HttpRequest> request = ArgumentCaptor.forClass(HttpRequest.class);
        verify(httpClient).send(request.capture(), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any());
        return request.getValue().uri();
    }

    private static void assertClientIdAndSignature(HttpHeaders headers) {
        Assertions.assertEquals("cid", headers.firstValue("CLIENT-ID").orElseThrow());
        Assertions.assertTrue(headers.firstValue("X-Veryfi-Request-Signature").filter(s -> !s.isEmpty()).isPresent());
        Assertions.assertTrue(headers.firstValue("X-Veryfi-Request-Timestamp").isPresent());
    }
}
