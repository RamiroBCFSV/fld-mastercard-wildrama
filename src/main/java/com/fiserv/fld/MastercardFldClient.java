package com.fiserv.fld;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.Duration;

public class MastercardFldClient {

    private final FldConfig config;
    private final HttpClient httpClient;
    private final OAuth1Signer oauth1Signer;
    private final JweService jweService;
    private final ObjectMapper objectMapper;

    public MastercardFldClient(FldConfig config) {
        this.config = config;
        PrivateKey oauthPrivateKey = resolveOAuthPrivateKey(config);
        PublicKey encryptionPublic = PemUtils.readPublicKeyOrCertificate(config.clientEncryptionPublicPem());
        PrivateKey decryptPrivate = null;
        if (config.decryptResponses() && config.clientDecryptionPrivatePem().isPresent()) {
            decryptPrivate = PemUtils.readPrivateKey(config.clientDecryptionPrivatePem().get());
        }

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(config.timeoutSeconds()))
                .build();
        this.oauth1Signer = new OAuth1Signer(config.consumerKey(), oauthPrivateKey);
        this.jweService = new JweService(encryptionPublic, decryptPrivate, config.clientEncryptionFingerprint().orElse(null));
        this.objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    private static PrivateKey resolveOAuthPrivateKey(FldConfig config) {
        if (config.oauthPrivateKeyPem().isPresent()) {
            return PemUtils.readPrivateKey(config.oauthPrivateKeyPem().get());
        }

        return Pkcs12Utils.readPrivateKey(
                config.oauthPkcs12Path().orElseThrow(() -> new IllegalArgumentException("Missing PKCS#12 OAuth path")),
                config.oauthPkcs12Password().orElseThrow(() -> new IllegalArgumentException("Missing PKCS#12 password")),
                config.oauthPkcs12Alias()
        );
    }

    public ApiResponse submitMastercardFraud(String jsonPayload) throws IOException, InterruptedException {
        return sendJson("POST", "/mastercard-frauds", jsonPayload, true);
    }

    public ApiResponse updateMastercardFraud(String jsonPayload) throws IOException, InterruptedException {
        return sendJson("PUT", "/mastercard-frauds", jsonPayload, true);
    }

    public ApiResponse submitIssuerFraud(String jsonPayload) throws IOException, InterruptedException {
        return sendJson("POST", "/issuer-frauds", jsonPayload, true);
    }

    public ApiResponse updateIssuerFraud(String jsonPayload) throws IOException, InterruptedException {
        return sendJson("PUT", "/issuer-frauds", jsonPayload, true);
    }

    public ApiResponse changeFraudState(String jsonPayload) throws IOException, InterruptedException {
        return sendJson("PUT", "/fraud-states", jsonPayload, false);
    }

    public ApiResponse getFraudStatus(String ica, String refId, String acn) throws IOException, InterruptedException {
        StringBuilder query = new StringBuilder();
        if (refId != null && !refId.isBlank()) {
            query.append("ref_id=").append(OAuth1Signer.percentEncode(refId));
        }
        if (acn != null && !acn.isBlank()) {
            if (!query.isEmpty()) {
                query.append('&');
            }
            query.append("acn=").append(OAuth1Signer.percentEncode(acn));
        }
        String path = "/fraud-statuses/icas/" + ica + (query.isEmpty() ? "" : "?" + query);
        return sendRequest("GET", path, null, false);
    }

    private ApiResponse sendJson(String method, String path, String rawJson, boolean endpointEncrypted) throws IOException, InterruptedException {
        String body = rawJson;
        boolean encryptBody = config.encryptRequests() && endpointEncrypted;
        if (encryptBody) {
            body = jweService.encrypt(rawJson);
        }
        return sendRequest(method, path, body, encryptBody);
    }

    private ApiResponse sendRequest(String method, String pathAndQuery, String body, boolean bodyEncrypted) throws IOException, InterruptedException {
        URI uri = URI.create(config.baseUrl() + pathAndQuery);
        String authHeader = oauth1Signer.buildAuthorizationHeader(method, uri, body);

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(config.timeoutSeconds()))
                .header("Authorization", authHeader)
                .header("Accept", "application/json");

        if (body != null) {
            String contentType = "application/json";
            builder.header("Content-Type", contentType);
            if (bodyEncrypted) {
                builder.header("x-encrypted", "true");
            }
            builder.method(method, HttpRequest.BodyPublishers.ofString(body));
        } else {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        }

        HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        String contentType = response.headers().firstValue("Content-Type").orElse("application/json");
        String readableBody = toReadableBody(response.body(), contentType);

        return new ApiResponse(response.statusCode(), contentType, readableBody);
    }

    private String toReadableBody(String responseBody, String contentType) {
        String body = responseBody;
        if (config.decryptResponses() && isJwe(contentType, responseBody)) {
            body = jweService.decrypt(responseBody);
        }

        try {
            return objectMapper.writeValueAsString(objectMapper.readTree(body));
        } catch (Exception ignored) {
            return body;
        }
    }

    private boolean isJwe(String contentType, String body) {
        if (contentType != null && contentType.toLowerCase().contains("jose")) {
            return true;
        }
        if (body != null && body.contains("\"encrypted_payload\"") && body.contains("\"data\"")) {
            return true;
        }
        if (body != null && body.contains("\"encryptedValue\"") && body.contains("\"encryptedKey\"") && body.contains("\"iv\"")) {
            return true;
        }
        return body != null && body.chars().filter(c -> c == '.').count() == 4;
    }
}


