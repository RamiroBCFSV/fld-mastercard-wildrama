package com.fiserv.fld;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.LinkedHashMap;
import java.util.Map;

public class JweService {

    private static final String OAEP_DIGEST = "SHA256";
    private static final int IV_SIZE_BYTES = 16;

    private final RSAPublicKey encryptionKey;
    private final RSAPrivateKey decryptionKey;
    private final String publicKeyFingerprint;
    private final ObjectMapper objectMapper;

    public JweService(PublicKey encryptionKey, PrivateKey decryptionKey, String publicKeyFingerprint) {
        this.encryptionKey = (RSAPublicKey) encryptionKey;
        this.decryptionKey = decryptionKey == null ? null : (RSAPrivateKey) decryptionKey;
        this.publicKeyFingerprint = publicKeyFingerprint;
        this.objectMapper = new ObjectMapper();
    }

    public String encrypt(String plainJson) {
        try {
            if (publicKeyFingerprint == null || publicKeyFingerprint.isBlank()) {
                throw new IllegalStateException("Missing client encryption fingerprint");
            }

            byte[] iv = new byte[IV_SIZE_BYTES];
            java.security.SecureRandom.getInstance("SHA1PRNG").nextBytes(iv);

            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(128);
            SecretKey secretKey = keyGenerator.generateKey();

            Cipher aesCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            aesCipher.init(Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(iv));
            byte[] encryptedValue = aesCipher.doFinal(plainJson.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            javax.crypto.spec.OAEPParameterSpec oaep = new javax.crypto.spec.OAEPParameterSpec(
                    "SHA-256",
                    "MGF1",
                    new java.security.spec.MGF1ParameterSpec("SHA-256"),
                    javax.crypto.spec.PSource.PSpecified.DEFAULT
            );
            rsaCipher.init(Cipher.WRAP_MODE, encryptionKey, oaep);
            byte[] encryptedKey = rsaCipher.wrap(secretKey);

            Map<String, String> envelope = new LinkedHashMap<>();
            envelope.put("iv", hex(iv));
            envelope.put("encryptedKey", hex(encryptedKey));
            envelope.put("encryptedValue", hex(encryptedValue));
            envelope.put("publicKeyFingerprint", publicKeyFingerprint);
            envelope.put("oaepPaddingDigestAlgorithm", OAEP_DIGEST);
            return objectMapper.writeValueAsString(envelope);
        } catch (Exception e) {
            throw new IllegalStateException("Could not JWE-encrypt payload", e);
        }
    }

    public String decrypt(String encryptedResponseBody) {
        if (decryptionKey == null) {
            throw new IllegalStateException("Response decryption key is not configured");
        }
        try {
            @SuppressWarnings("unchecked")
            Map<String, String> payload = objectMapper.readValue(encryptedResponseBody, Map.class);
            byte[] iv = fromHex(payload.get("iv"));
            byte[] encryptedKey = fromHex(payload.get("encryptedKey"));
            byte[] encryptedValue = fromHex(payload.get("encryptedValue"));

            Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            javax.crypto.spec.OAEPParameterSpec oaep = new javax.crypto.spec.OAEPParameterSpec(
                    "SHA-256",
                    "MGF1",
                    new java.security.spec.MGF1ParameterSpec("SHA-256"),
                    javax.crypto.spec.PSource.PSpecified.DEFAULT
            );
            rsaCipher.init(Cipher.UNWRAP_MODE, decryptionKey, oaep);
            java.security.Key secretKey = rsaCipher.unwrap(encryptedKey, "AES", Cipher.SECRET_KEY);

            Cipher aesCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            aesCipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(iv));
            byte[] plain = aesCipher.doFinal(encryptedValue);
            return new String(plain, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Could not JWE-decrypt payload", e);
        }
    }

    private static String hex(byte[] value) {
        StringBuilder sb = new StringBuilder(value.length * 2);
        for (byte b : value) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) Integer.parseInt(hex.substring(i, i + 2), 16);
        }
        return data;
    }
}

