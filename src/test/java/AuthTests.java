import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import veryfi.Client;
import veryfi.Credentials;
import veryfi.VeryfiClientFactory;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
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

    private static void assertClientIdAndSignature(HttpHeaders headers) {
        Assertions.assertEquals("cid", headers.firstValue("CLIENT-ID").orElseThrow());
        Assertions.assertTrue(headers.firstValue("X-Veryfi-Request-Signature").filter(s -> !s.isEmpty()).isPresent());
        Assertions.assertTrue(headers.firstValue("X-Veryfi-Request-Timestamp").isPresent());
    }
}
