package com.mastercard.fld.fraud.confirmed;

import java.util.Map;

import com.mastercard.developer.encryption.EncryptionException;
import com.mastercard.fld.api.fld.confirmed.ApiCallback;
import com.mastercard.fld.api.fld.confirmed.ApiClient;
import com.mastercard.fld.api.fld.confirmed.ApiException;
import com.mastercard.fld.utility.ObjectUtility;
import com.mastercard.fld.utility.PropertyFileReader;

/**
 * Utility class for preparing and configuring HTTP clients with authentication and encryption
 * for the confirmed fraud API operations. This class handles the setup of API clients with
 * OAuth1 signing and optional field-level encryption capabilities.
 *
 * <p>The class provides two main configuration options:
 * <ul>
 *   <li>Basic environment setup with OAuth1 authentication only</li>
 *   <li>Enhanced setup with both OAuth1 authentication and field-level encryption</li>
 * </ul>
 *
 * <p>Configuration properties are read from application.properties and include:
 * <ul>
 *   <li>API base URL and endpoints</li>
 *   <li>OAuth consumer keys and keystore information</li>
 *   <li>Encryption certificates and keys</li>
 * </ul>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see ApiClient
 * @see ApiCallback
 * @see ObjectUtility
 */
public class BaseClassUtil {

    /**
     * Property key for the Mastercard FLD API base URL.
     */
    private static final String BASE_URL = "mastercard.fld.api.url";

    /**
     * Property key for the confirmed fraud API endpoint path.
     */
    private static final String END_POINT = "mastercard.fld.confirmed.client.ref.app.endpoint";

    /**
     * Property key for the OAuth consumer key used for API authentication.
     */
    private static final String CONSUMER_KEY = "mastercard.fld.confirmed.client.ref.app.consumer.key";

    /**
     * Property key for the path to the P12 keystore file containing the signing certificate.
     */
    private static final String KEYSTORE_PATH = "mastercard.fld.confirmed.client.p12.path";

    /**
     * Property key for the keystore alias of the signing certificate.
     */
    private static final String KEYSTORE_ALIAS = "mastercard.fld.confirmed.client.ref.app.keystore.alias";

    /**
     * Property key for the keystore password.
     */
    private static final String KEYSTORE_PASS = "mastercard.fld.confirmed.client.ref.app.keystore.password";

    /**
     * Property key for the encryption certificate file path.
     */
    private static final String ENCRYPTION_CERT = "mastercard.fld.confirmed.client.ref.app.encryption.file";

    /**
     * Property key for the encryption key identifier.
     */
    private static final String ENCRYPTION_KEY = "mastercard.fld.confirmed.client.ref.app.encryption.key";

    /**
     * The configured API client instance used for all API operations.
     */
    private static ApiClient client;

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private BaseClassUtil() {
        // Utility class - no instantiation allowed
    }

    /**
     * Retrieves the configured API client instance.
     *
     * @return the configured ApiClient instance, or null if not yet initialized
     */
    public static ApiClient getClient() {

        return client;
    }

    /**
     * Sets up the API client environment with OAuth1 authentication only.
     * This method configures the client with basic authentication capabilities
     * but without field-level encryption. Suitable for non-sensitive operations.
     *
     * <p>The setup includes:
     * <ul>
     *   <li>Base URL and endpoint configuration</li>
     *   <li>Connection timeout settings for local development</li>
     *   <li>OAuth1 signing interceptor for authentication</li>
     * </ul>
     */
    public static void setUpEnv() {

        client = new ApiClient();
        // Below URL is subjected to change as per environment
        client.setBasePath(PropertyFileReader.getProperty(BASE_URL) + PropertyFileReader.getProperty(END_POINT));
        client.setDebugging(true);

        // Enable when working from local system and remove
        client.setConnectTimeout(60000);
        client.setReadTimeout(60000);
        client.setWriteTimeout(60000);

        client.setHttpClient(client.getHttpClient()
            .newBuilder()
            // Add Signing info
            .addInterceptor(ObjectUtility.createSigningInfo(KEYSTORE_PATH, KEYSTORE_PASS, KEYSTORE_ALIAS, CONSUMER_KEY))
            .build());
    }

    /**
     * Sets up the API client environment with both OAuth1 authentication and field-level encryption.
     * This method configures the client with enhanced security capabilities suitable for
     * handling sensitive fraud data that requires encryption during transmission.
     *
     * <p>The setup includes:
     * <ul>
     *   <li>Base URL and endpoint configuration</li>
     *   <li>Connection timeout settings for local development</li>
     *   <li>Field-level encryption interceptor for data protection</li>
     *   <li>OAuth1 signing interceptor for authentication</li>
     * </ul>
     *
     * @throws EncryptionException if there's an error setting up the encryption configuration
     */
    public static void setUpEncryptionEnv() throws EncryptionException {

        client = new ApiClient();
        // Below URL is subjected to change as per environment
        client.setBasePath(PropertyFileReader.getProperty(BASE_URL) + PropertyFileReader.getProperty(END_POINT));
        client.setDebugging(true);

        // Enable when working from local system and remove
        client.setConnectTimeout(60000);
        client.setReadTimeout(60000);
        client.setWriteTimeout(60000);

        client.setHttpClient(client.getHttpClient()
            .newBuilder()
            // Add Encryption
            .addInterceptor(ObjectUtility.createEncryptionConfig(ENCRYPTION_CERT, ENCRYPTION_KEY))
            // Add Signing info
            .addInterceptor(ObjectUtility.createSigningInfo(KEYSTORE_PATH, KEYSTORE_PASS, KEYSTORE_ALIAS, CONSUMER_KEY))
            .build());
    }

    /**
     * Creates and returns an API callback instance for handling asynchronous API operations.
     * The callback provides empty implementations for all callback methods, making it
     * suitable for synchronous operations where callback handling is not required.
     *
     * @return an ApiCallback instance with no-op implementations for all callback methods
     */
    public static ApiCallback getCallback() {

        return new ApiCallback() {

            @Override
            public void onUploadProgress(long bytesWritten, long contentLength, boolean done) {
                // empty method
            }

            @Override
            public void onDownloadProgress(long bytesRead, long contentLength, boolean done) {
                // empty method
            }

            @Override
            public void onFailure(ApiException e, int statusCode, Map responseHeaders) {
                // empty method
            }

            @Override
            public void onSuccess(Object result, int statusCode, Map responseHeaders) {
                // empty method
            }
        };
    }
}
