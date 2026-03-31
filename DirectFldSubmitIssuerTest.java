import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;

public class DirectFldSubmitIssuerTest {
    public static void main(String[] args) throws Exception {
        String consumerKey = args.length > 0
                ? args[0]
                : "sag78i19PKjGtKhxpKyiSc_JB3oiSBju0cVZZs-Z32c09af4!a4f3f02e365646468c228037242b8e690000000000000000";
        String preferredAlias = args.length > 1 ? args[1] : "wildrama-fsv";

        Path p12Path = Path.of("oauthCredentials", "wildrama-fsv-sandbox.p12");
        Path encryptionPem = args.length > 2
                ? Path.of(args[2])
                : Path.of("confirmed-fraud-apiClientEnc1773772032437.pem");
        String encryptionFingerprint = args.length > 3
                ? args[3]
                : "3b0ef128071b009c950f1e3774734a98fda9ea53a3221c63ee6117b0e8214cf8";
        String encryptionMode = args.length > 4 ? args[4] : "legacy";
        String endpointPath = args.length > 5 ? args[5] : "/issuer-frauds";
        String payloadPath = args.length > 6 ? args[6] : "payloads/submit-issuer.json";
        String password = "40Ra189mi896ro";
        String url = "https://sandbox.api.mastercard.com/fld/confirmed-frauds" + endpointPath;
        String plainJson = Files.readString(Path.of(payloadPath), StandardCharsets.UTF_8);
        String jsonPayload = encryptFdlPayload(plainJson, encryptionPem, encryptionFingerprint, encryptionMode);

        PrivateKey privateKey = loadPrivateKey(p12Path, password, preferredAlias);
        URI uri = URI.create(url);
        String authHeader = buildAuthorizationHeader("POST", uri, consumerKey, privateKey, jsonPayload);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("Authorization", authHeader)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("x-encrypted", "true")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("HTTP " + response.statusCode());
        System.out.println(response.body());
    }

    private static String encryptFdlPayload(String plainJson, Path encryptionPem, String fingerprint, String encryptionMode) throws Exception {
        PublicKey publicKey = readPublicKeyFromCertificate(encryptionPem);

        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(128);
        SecretKey aesKey = keyGenerator.generateKey();

        byte[] iv = new byte[16];
        java.security.SecureRandom.getInstance("SHA1PRNG").nextBytes(iv);

        Cipher aesCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, new IvParameterSpec(iv));
        byte[] encryptedValue = aesCipher.doFinal(plainJson.getBytes(StandardCharsets.UTF_8));

        Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        javax.crypto.spec.OAEPParameterSpec oaep = new javax.crypto.spec.OAEPParameterSpec(
                "SHA-256",
                "MGF1",
                new java.security.spec.MGF1ParameterSpec("SHA-256"),
                javax.crypto.spec.PSource.PSpecified.DEFAULT
        );
        rsaCipher.init(Cipher.WRAP_MODE, publicKey, oaep);
        byte[] encryptedKey = rsaCipher.wrap(aesKey);

        if ("legacy".equalsIgnoreCase(encryptionMode)) {
            return "{"
                    + "\"iv\":\"" + toHex(iv) + "\"," 
                    + "\"encryptedKey\":\"" + toHex(encryptedKey) + "\"," 
                    + "\"encryptedValue\":\"" + toHex(encryptedValue) + "\"," 
                    + "\"publicKeyFingerprint\":\"" + escapeJson(fingerprint) + "\"," 
                    + "\"oaepPaddingDigestAlgorithm\":\"SHA256\""
                    + "}";
        }

        String headerJson = "{"
                + "\"alg\":\"RSA-OAEP-256\"," 
                + "\"enc\":\"A256GCM\"," 
                + "\"cty\":\"application/json\"," 
                + "\"kid\":\"" + escapeJson(fingerprint) + "\""
                + "}";

        String protectedHeader = Base64.getUrlEncoder().withoutPadding().encodeToString(headerJson.getBytes(StandardCharsets.UTF_8));
        String encryptedKeyB64 = Base64.getUrlEncoder().withoutPadding().encodeToString(encryptedKey);
        String ivB64 = Base64.getUrlEncoder().withoutPadding().encodeToString(iv);

        int tagLengthBytes = 16;
        byte[] ciphertext = java.util.Arrays.copyOf(encryptedValue, encryptedValue.length - tagLengthBytes);
        byte[] tag = java.util.Arrays.copyOfRange(encryptedValue, encryptedValue.length - tagLengthBytes, encryptedValue.length);
        String cipherB64 = Base64.getUrlEncoder().withoutPadding().encodeToString(ciphertext);
        String tagB64 = Base64.getUrlEncoder().withoutPadding().encodeToString(tag);

        String compactJwe = protectedHeader + "." + encryptedKeyB64 + "." + ivB64 + "." + cipherB64 + "." + tagB64;

        if ("fldfields".equalsIgnoreCase(encryptionMode) || "fldfields-std".equalsIgnoreCase(encryptionMode)) {
            boolean standardBase64 = "fldfields-std".equalsIgnoreCase(encryptionMode);
            String encryptedValueField = standardBase64
                    ? Base64.getEncoder().encodeToString(encryptedValue)
                    : Base64.getUrlEncoder().withoutPadding().encodeToString(encryptedValue);
            String ivField = standardBase64
                    ? Base64.getEncoder().encodeToString(iv)
                    : ivB64;
            String encryptedKeyField = standardBase64
                    ? Base64.getEncoder().encodeToString(encryptedKey)
                    : encryptedKeyB64;
            return "{"
                    + "\"encryptedValue\":\"" + encryptedValueField + "\"," 
                    + "\"iv\":\"" + ivField + "\"," 
                    + "\"encryptedKey\":\"" + encryptedKeyField + "\"," 
                    + "\"publicKeyFingerprint\":\"" + escapeJson(fingerprint) + "\"," 
                    + "\"oaepPaddingDigestAlgorithm\":\"SHA-256\""
                    + "}";
        }

        return "{\"encrypted_payload\":{\"data\":\"" + escapeJson(compactJwe) + "\"}}";
    }

    private static PublicKey readPublicKeyFromCertificate(Path pemPath) throws Exception {
        try (InputStream in = Files.newInputStream(pemPath)) {
            X509Certificate cert = (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(in);
            return cert.getPublicKey();
        }
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String toHex(byte[] value) {
        StringBuilder sb = new StringBuilder(value.length * 2);
        for (byte b : value) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static PrivateKey loadPrivateKey(Path p12Path, String password, String preferredAlias) throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (InputStream in = Files.newInputStream(p12Path)) {
            keyStore.load(in, password.toCharArray());
        }

        if (preferredAlias != null && !preferredAlias.isBlank() && keyStore.containsAlias(preferredAlias) && keyStore.isKeyEntry(preferredAlias)) {
            return (PrivateKey) keyStore.getKey(preferredAlias, password.toCharArray());
        }

        Enumeration<String> aliases = keyStore.aliases();
        while (aliases.hasMoreElements()) {
            String alias = aliases.nextElement();
            if (keyStore.isKeyEntry(alias)) {
                return (PrivateKey) keyStore.getKey(alias, password.toCharArray());
            }
        }
        throw new IllegalStateException("No private key entry found in P12");
    }

    private static String buildAuthorizationHeader(String method, URI uri, String consumerKey, PrivateKey privateKey, String body) throws Exception {
        String nonce = UUID.randomUUID().toString().replace("-", "");
        String timestamp = Long.toString(Instant.now().getEpochSecond());
        String bodyHash = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(body.getBytes(StandardCharsets.UTF_8)));

        List<String[]> params = new ArrayList<>();
        params.add(new String[]{"oauth_consumer_key", consumerKey});
        params.add(new String[]{"oauth_nonce", nonce});
        params.add(new String[]{"oauth_signature_method", "RSA-SHA256"});
        params.add(new String[]{"oauth_timestamp", timestamp});
        params.add(new String[]{"oauth_version", "1.0"});
        params.add(new String[]{"oauth_body_hash", bodyHash});

        String rawQuery = uri.getRawQuery();
        if (rawQuery != null && !rawQuery.isBlank()) {
            for (String kv : rawQuery.split("&")) {
                String[] split = kv.split("=", 2);
                String key = split[0];
                String value = split.length > 1 ? split[1] : "";
                params.add(new String[]{key, value});
            }
        }

        params.sort(Comparator
                .comparing((String[] pair) -> percentEncode(pair[0]))
                .thenComparing(pair -> percentEncode(pair[1])));

        StringBuilder normalized = new StringBuilder();
        for (int i = 0; i < params.size(); i++) {
            if (i > 0) {
                normalized.append('&');
            }
            normalized.append(percentEncode(params.get(i)[0]))
                    .append('=')
                    .append(percentEncode(params.get(i)[1]));
        }

        int defaultPort = "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
        String baseUri = uri.getScheme() + "://" + uri.getHost()
                + ((uri.getPort() == -1 || uri.getPort() == defaultPort) ? "" : ":" + uri.getPort())
                + uri.getPath();

        String baseString = method.toUpperCase()
                + "&" + percentEncode(baseUri)
                + "&" + percentEncode(normalized.toString());

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(baseString.getBytes(StandardCharsets.UTF_8));
        String signed = Base64.getEncoder().encodeToString(signature.sign());

        return "OAuth "
                + "oauth_consumer_key=\"" + percentEncode(consumerKey) + "\", "
                + "oauth_nonce=\"" + percentEncode(nonce) + "\", "
                + "oauth_signature_method=\"RSA-SHA256\", "
                + "oauth_timestamp=\"" + timestamp + "\", "
                + "oauth_version=\"1.0\", "
                + "oauth_body_hash=\"" + percentEncode(bodyHash) + "\", "
                + "oauth_signature=\"" + percentEncode(signed) + "\"";
    }

    private static String percentEncode(String value) {
        StringBuilder encoded = new StringBuilder();
        for (byte b : value.getBytes(StandardCharsets.UTF_8)) {
            char c = (char) b;
            if ((c >= 'A' && c <= 'Z')
                    || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9')
                    || c == '-'
                    || c == '.'
                    || c == '_'
                    || c == '~') {
                encoded.append(c);
            } else {
                encoded.append('%');
                encoded.append(String.format("%02X", b & 0xFF));
            }
        }
        return encoded.toString();
    }
}








