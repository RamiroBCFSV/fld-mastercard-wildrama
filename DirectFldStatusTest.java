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
import java.security.PrivateKey;
import java.security.Signature;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.UUID;

public class DirectFldStatusTest {
    public static void main(String[] args) throws Exception {
        String consumerKey = args.length > 0
                ? args[0]
                : "sag78i19PKjGtKhxpKyiSc_JB3oiSBju0cVZZs-Z32c09af4!d3456a9e56394618a17aee615b5b176f0000000000000000";
        String preferredAlias = args.length > 1 ? args[1] : null;
        String ica = args.length > 2 ? args[2] : "1076";
        String refId = args.length > 3 ? args[3] : "225277f5-3c67-41a2-8aeb-106a9a98537f";
        String acn = args.length > 4 ? args[4] : null;
        Path p12Path = Path.of("oauthCredentials", "wildrama-fsv-sandbox.p12");
        String password = "40Ra189mi896ro";
        StringBuilder url = new StringBuilder("https://sandbox.api.mastercard.com/fld/confirmed-frauds/fraud-statuses/icas/")
                .append(ica);
        if (refId != null && !refId.isBlank()) {
            url.append("?ref_id=").append(percentEncode(refId));
        }
        if (acn != null && !acn.isBlank()) {
            url.append(url.indexOf("?") >= 0 ? "&" : "?")
                    .append("acn=")
                    .append(percentEncode(acn));
        }

        PrivateKey privateKey = loadPrivateKey(p12Path, password, preferredAlias);
        URI uri = URI.create(url.toString());
        String authHeader = buildAuthorizationHeader("GET", uri, consumerKey, privateKey);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("Authorization", authHeader)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("HTTP " + response.statusCode());
        System.out.println(response.body());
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

    private static String buildAuthorizationHeader(String method, URI uri, String consumerKey, PrivateKey privateKey) throws Exception {
        String nonce = UUID.randomUUID().toString().replace("-", "");
        String timestamp = Long.toString(Instant.now().getEpochSecond());

        List<String[]> params = new ArrayList<>();
        params.add(new String[]{"oauth_consumer_key", consumerKey});
        params.add(new String[]{"oauth_nonce", nonce});
        params.add(new String[]{"oauth_signature_method", "RSA-SHA256"});
        params.add(new String[]{"oauth_timestamp", timestamp});
        params.add(new String[]{"oauth_version", "1.0"});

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



