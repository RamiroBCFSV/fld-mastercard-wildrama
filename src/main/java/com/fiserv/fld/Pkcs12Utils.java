package com.fiserv.fld;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Key;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.util.Enumeration;
import java.util.Optional;

public final class Pkcs12Utils {

    private Pkcs12Utils() {
    }

    public static PrivateKey readPrivateKey(Path p12Path, String password, Optional<String> preferredAlias) {
        try (InputStream in = Files.newInputStream(p12Path)) {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            char[] passwordChars = password.toCharArray();
            keyStore.load(in, passwordChars);

            String alias = preferredAlias.orElseGet(() -> firstKeyEntryAlias(keyStore)
                    .orElseThrow(() -> new IllegalArgumentException("No private key entry found in PKCS#12: " + p12Path)));

            if (!keyStore.containsAlias(alias)) {
                throw new IllegalArgumentException("Alias not found in PKCS#12: " + alias);
            }

            Key key = keyStore.getKey(alias, passwordChars);
            if (!(key instanceof PrivateKey privateKey)) {
                throw new IllegalArgumentException("Alias is not a private key entry: " + alias);
            }
            return privateKey;
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot read OAuth private key from PKCS#12: " + p12Path, e);
        }
    }

    private static Optional<String> firstKeyEntryAlias(KeyStore keyStore) {
        try {
            Enumeration<String> aliases = keyStore.aliases();
            while (aliases.hasMoreElements()) {
                String alias = aliases.nextElement();
                if (keyStore.isKeyEntry(alias)) {
                    return Optional.of(alias);
                }
            }
            return Optional.empty();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot enumerate PKCS#12 aliases", e);
        }
    }
}

