package com.fiserv.fld;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class OAuth1Signer {

    private final String consumerKey;
    private final PrivateKey privateKey;

    public OAuth1Signer(String consumerKey, PrivateKey privateKey) {
        this.consumerKey = consumerKey;
        this.privateKey = privateKey;
    }

    public String buildAuthorizationHeader(String httpMethod, URI uri, String body) {
        String nonce = UUID.randomUUID().toString().replace("-", "");
        String timestamp = Long.toString(Instant.now().getEpochSecond());
        String bodyHash = null;
        if (body != null) {
            bodyHash = calculateBodyHash(body);
        }

        List<String[]> params = new ArrayList<>();
        params.add(new String[]{"oauth_consumer_key", consumerKey});
        params.add(new String[]{"oauth_nonce", nonce});
        params.add(new String[]{"oauth_signature_method", "RSA-SHA256"});
        params.add(new String[]{"oauth_timestamp", timestamp});
        params.add(new String[]{"oauth_version", "1.0"});
        if (bodyHash != null) {
            params.add(new String[]{"oauth_body_hash", bodyHash});
        }

        if (uri.getRawQuery() != null && !uri.getRawQuery().isBlank()) {
            for (String kv : uri.getRawQuery().split("&")) {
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

        String baseString = httpMethod.toUpperCase()
                + "&" + percentEncode(baseUri)
                + "&" + percentEncode(normalized.toString());

        String signature = sign(baseString);

        return "OAuth "
                + "oauth_consumer_key=\"" + percentEncode(consumerKey) + "\", "
                + "oauth_nonce=\"" + percentEncode(nonce) + "\", "
                + "oauth_signature_method=\"RSA-SHA256\", "
                + "oauth_timestamp=\"" + timestamp + "\", "
                + "oauth_version=\"1.0\", "
                + (bodyHash == null ? "" : "oauth_body_hash=\"" + percentEncode(bodyHash) + "\", ")
                + "oauth_signature=\"" + percentEncode(signature) + "\"";
    }

    private String sign(String baseString) {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey);
            signature.update(baseString.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signature.sign());
        } catch (Exception e) {
            throw new IllegalStateException("Error creating OAuth1 signature", e);
        }
    }

    static String percentEncode(String value) {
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

    private static String calculateBodyHash(String body) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(body.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Error creating oauth_body_hash", e);
        }
    }
}


