package com.mastercard.fld.utility;

import java.io.File;
import java.io.IOException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;

import com.mastercard.developer.encryption.EncryptionException;
import com.mastercard.developer.encryption.FieldLevelEncryptionConfig;
import com.mastercard.developer.encryption.FieldLevelEncryptionConfig.FieldValueEncoding;
import com.mastercard.developer.encryption.FieldLevelEncryptionConfigBuilder;
import com.mastercard.developer.utils.EncryptionUtils;

/*
 * Copyright (c) 2021 Mastercard
 *
 * Licensed under the Apache License, Version 2.0 (the "License")
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

/**
 * Utility class for configuring field-level encryption for the FLD (Fraud Loss Database) API client.
 * This class provides methods to set up encryption configurations required for secure communication
 * with Mastercard APIs, ensuring sensitive fraud data is properly encrypted during transmission.
 *
 * <p>The encryption configuration uses OAEP padding with SHA-256 digest algorithm and HEX encoding
 * for encrypted values. All encryption/decryption operations are performed at the field level
 * to protect sensitive information while maintaining API functionality.
 *
 * <p>Example usage:
 * <pre>
 * FieldLevelEncryptionConfig config = EncryptionHelper.encryptionConfig(
 *     "/path/to/encryption.crt",
 *     "fingerprint123"
 * );
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see FieldLevelEncryptionConfig
 * @see FieldLevelEncryptionConfigBuilder
 */
public class EncryptionHelper {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private EncryptionHelper() {
        // Utility class - no instantiation allowed
    }

    /**
     * Loads an encryption certificate from the specified file path.
     * This method reads the certificate file and returns a Certificate object
     * that can be used for field-level encryption configuration.
     *
     * @param filePath the path to the encryption certificate file
     * @return a Certificate object loaded from the specified file
     * @throws IOException if there's an error reading the certificate file
     * @throws CertificateException if the certificate file is invalid or corrupted
     */
    private static Certificate getEncryptionCertificate(String filePath) throws IOException, CertificateException {

        File file = new File(filePath);
        return EncryptionUtils.loadEncryptionCertificate(file.getPath());
    }

    /**
     * Creates and configures a field-level encryption configuration for API communication.
     * This method sets up all necessary encryption parameters including certificate,
     * algorithms, field names, and encoding options required for secure data transmission.
     *
     * <p>The configuration includes:
     * <ul>
     *   <li>OAEP padding with SHA-256 digest algorithm</li>
     *   <li>HEX encoding for encrypted values</li>
     *   <li>Standard field names for encrypted data components</li>
     *   <li>Root-level encryption path configuration</li>
     * </ul>
     *
     * @param encryptioncert the path to the encryption certificate file
     * @param fingerprint the encryption key fingerprint for identification
     * @return a configured FieldLevelEncryptionConfig object ready for use
     * @throws EncryptionException if there's an error creating the encryption configuration
     */
    public static FieldLevelEncryptionConfig encryptionConfig(String encryptioncert, String fingerprint) throws EncryptionException {

        FieldLevelEncryptionConfig config = null;
        try {
            config = FieldLevelEncryptionConfigBuilder.aFieldLevelEncryptionConfig()
                .withEncryptionCertificate(getEncryptionCertificate(encryptioncert))
                .withEncryptionPath("$", "$")
                .withOaepPaddingDigestAlgorithm("SHA-256")
                .withEncryptedValueFieldName("encryptedValue")
                .withEncryptedKeyFieldName("encryptedKey")
                .withIvFieldName("iv")
                .withEncryptionKeyFingerprint(fingerprint)
                .withEncryptionKeyFingerprintFieldName("publicKeyFingerprint")
                .withOaepPaddingDigestAlgorithmFieldName("oaepPaddingDigestAlgorithm")
                .withFieldValueEncoding(FieldValueEncoding.HEX)
                .build();
        } catch (EncryptionException | IOException | CertificateException ex) {
            throw new EncryptionException("Error occured while creating FieldLevelEncryptionConfig for encryption", ex);
        }
        return config;
    }
}
