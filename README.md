<img src="https://user-images.githubusercontent.com/30125790/212157461-58bdc714-2f89-44c2-8e4d-d42bee74854e.png#gh-dark-mode-only" width="200">
<img src="https://user-images.githubusercontent.com/30125790/212157486-bfd08c5d-9337-4b78-be6f-230dc63838ba.png#gh-light-mode-only" width="200">

[![Java - version](https://img.shields.io/badge/OpenJDK-16-red)](https://openjdk.java.net/projects/jdk/16/)
[![Coverage](.github/badges/jacoco.svg)](https://github.com/veryfi/veryfi-java/actions/workflows/maven.yml)
[![Publish package to the Maven Central Repository and GitHub Packages](https://github.com/veryfi/veryfi-java/actions/workflows/maven-publish.yml/badge.svg)](https://github.com/veryfi/veryfi-java/actions/workflows/maven-publish.yml)

**veryfi** is a Java module for communicating with the [Veryfi OCR API](https://veryfi.com/api/)

## Installation

Install from [Maven](https://mvnrepository.com/), a
package manager for Java.


Install the package using Maven:
```bash
 <dependency>
     <groupId>com.veryfi</groupId>
     <artifactId>veryfi-java</artifactId>
     <version>2.3.0</version>
 </dependency>
```
Install the package using Gradle:
```bash
implementation group: 'com.veryfi', name: 'veryfi-java', version: '2.3.0'
```

## Getting Started

### Obtaining Client ID and user keys
If you don't have an account with Veryfi, please go ahead and register here: [https://hub.veryfi.com/signup/api/](https://hub.veryfi.com/signup/api/)

### Java API Client Library
The **veryfi** library can be used to communicate with Veryfi API. All available functionality is described here https://veryfi.github.io/veryfi-java/veryfi/Client.html

Below is the sample script using **veryfi** to OCR and extract data from a document:

```java
import veryfi.*;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        String clientId = "your_client_id";
        String clientSecret = "your_client_secret";
        String username = "your_username";
        String apiKey = "your_password";
        Client client = VeryfiClientFactory.createClient(clientId, clientSecret, username, apiKey);
        List<String> categories = Arrays.asList("Advertising & Marketing", "Automotive");
        String jsonResponse = client.processDocument("example1.jpg", categories, false, null);
    }
}
``` 

### Client-scoped keys (recommended)

Veryfi supports two kinds of API key. The client picks the `Authorization` header from the key itself,
so you only need to pass the key you were given:

| Key type | Looks like | `Authorization` header | Username |
|---|---|---|---|
| Client-scoped (recommended) | starts with `vrfk_` | `Bearer <api_key>` | not needed |
| Legacy | anything else | `apikey <username>:<api_key>` | required |

Client-scoped keys belong to your API client rather than to a user, so use the overloads that leave out `username`:

```java
Client client = VeryfiClientFactory.createClient(clientId, clientSecret, "vrfk_your_client_scoped_key");
// or with a custom API version / HttpClient:
Client client2 = VeryfiClientFactory.createClient(clientId, clientSecret, "vrfk_your_client_scoped_key", 8, HttpClient.newHttpClient());
```

Client-scoped keys only work with API v8 (the default): `createClient` throws an `IllegalArgumentException` if you pair a `vrfk_` key with any other `apiVersion`.

A few account-admin routes don't accept client-scoped keys (client keys, TLS certificate, OCR counts, the global `/partner/tags` list).
None of this SDK's methods call them, but if a request with a `vrfk_` key would hit one, or any non-v8 route, it throws an `IllegalArgumentException` before anything is sent. The list lives in `veryfi.BearerRoutes`.

The `CLIENT-ID` header and the `X-Veryfi-Request-Signature` (signed with your client secret) are sent for both key types.
Legacy keys keep working unchanged with `createClient(clientId, clientSecret, username, apiKey)`.

### Thinking Mode

Run an extra LLM pass ("thinking") on the line items of receipts and invoices by passing `thinking`
(`"light"` or `"deep"`) — `"deep"` is more thorough but slower; leave it out to turn it off. It only
takes effect if thinking mode is enabled for your account. `processDocument`, `processDocumentUrl` and
their `Async` variants support it, either through the extra `parameters` or via the dedicated overload
that takes a trailing `thinking` argument.
See https://docs.veryfi.com/api/receipts-invoices/process-a-document/

```java
// Option 1: pass it in the extra parameters
JSONObject parameters = new JSONObject();
parameters.put("thinking", "light");
String jsonResponse = client.processDocument("example1.jpg", categories, false, parameters);

// Option 2: use the dedicated thinking overload
String jsonResponse2 = client.processDocument("example1.jpg", categories, false, null, "deep");
```

Update a document
```java
import veryfi.*;
import org.json.JSONObject;

public class Main {
    public static void main(String[] args) {
        String clientId = "your_client_id";
        String clientSecret = "your_client_secret";
        String username = "your_username";
        String apiKey = "your_password";
        Client client = VeryfiClientFactory.createClient(clientId, clientSecret, username, apiKey);
        String documentId = "your_document_id";
        JSONObject parameters = new JSONObject();
        parameters.put("category", "Meals & Entertainment");
        parameters.put("total", 11.23);
        String jsonResponse = client.updateDocument(documentId, parameters);
    }
}
```


## Need help?

Visit https://docs.veryfi.com/ to access integration guides and usage notes in the Veryfi API Documentation Portal

If you run into any issue or need help installing or using the library, please contact support@veryfi.com.

If you found a bug in this library or would like new features added, then open an issue or pull requests against this repo!

To learn more about Veryfi visit https://www.veryfi.com/

## Tutorial


Below is an introduction to the Java SDK.


[Link to blog post →](https://www.veryfi.com/java/)
