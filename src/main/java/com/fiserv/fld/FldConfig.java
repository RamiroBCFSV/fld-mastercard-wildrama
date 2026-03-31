package com.fiserv.fld;

import java.nio.file.Path;
import java.util.Optional;

public record FldConfig(
        String baseUrl,
        String consumerKey,
        Optional<Path> oauthPrivateKeyPem,
        Optional<Path> oauthPkcs12Path,
        Optional<String> oauthPkcs12Password,
        Optional<String> oauthPkcs12Alias,
        Path clientEncryptionPublicPem,
        Optional<String> clientEncryptionFingerprint,
        Optional<Path> clientDecryptionPrivatePem,
        boolean encryptRequests,
        boolean decryptResponses,
        int timeoutSeconds
) {

    public static FldConfig fromEnvironment() {
        String baseUrl = env("MC_FLD_BASE_URL").orElse("https://sandbox.api.mastercard.com/fld/confirmed-frauds");
        String consumerKey = env("MC_CONSUMER_KEY")
                .orElseThrow(() -> new IllegalArgumentException("Missing env var MC_CONSUMER_KEY"));

        Optional<Path> oauthPrivatePem = env("MC_OAUTH_PRIVATE_KEY_PEM").map(Path::of);
        Optional<Path> oauthP12Path = env("MC_OAUTH_PKCS12_PATH").map(Path::of);
        Optional<String> oauthP12Password = env("MC_OAUTH_PKCS12_PASSWORD");
        Optional<String> oauthP12Alias = env("MC_OAUTH_PKCS12_ALIAS");

        if (oauthPrivatePem.isEmpty() && oauthP12Path.isEmpty()) {
            throw new IllegalArgumentException("Set MC_OAUTH_PRIVATE_KEY_PEM or MC_OAUTH_PKCS12_PATH for OAuth1 signing");
        }
        if (oauthP12Path.isPresent() && oauthP12Password.isEmpty()) {
            throw new IllegalArgumentException("Missing env var MC_OAUTH_PKCS12_PASSWORD for PKCS#12 OAuth key");
        }

        Path encPublic = Path.of(env("MC_CLIENT_ENCRYPTION_PUBLIC_PEM")
                .orElseThrow(() -> new IllegalArgumentException("Missing env var MC_CLIENT_ENCRYPTION_PUBLIC_PEM")));
        Optional<String> encFingerprint = env("MC_CLIENT_ENCRYPTION_FINGERPRINT");

        Optional<Path> decPrivate = env("MC_CLIENT_DECRYPTION_PRIVATE_PEM").map(Path::of);

        boolean encrypt = env("MC_ENCRYPT_REQUESTS").map(Boolean::parseBoolean).orElse(true);
        boolean decrypt = env("MC_DECRYPT_RESPONSES").map(Boolean::parseBoolean).orElse(false);
        int timeoutSeconds = env("MC_TIMEOUT_SECONDS").map(Integer::parseInt).orElse(30);

        return new FldConfig(
                baseUrl,
                consumerKey,
                oauthPrivatePem,
                oauthP12Path,
                oauthP12Password,
                oauthP12Alias,
                encPublic,
                encFingerprint,
                decPrivate,
                encrypt,
                decrypt,
                timeoutSeconds
        );
    }

    private static Optional<String> env(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(value.trim());
    }
}


