package com.mastercard.fld.fraud.suspected;

import java.util.Map;

import com.mastercard.developer.encryption.EncryptionException;
import com.mastercard.fld.api.fld.suspected.ApiCallback;
import com.mastercard.fld.api.fld.suspected.ApiClient;
import com.mastercard.fld.api.fld.suspected.ApiException;
import com.mastercard.fld.utility.ObjectUtility;
import com.mastercard.fld.utility.PropertyFileReader;

/**
 * Utility class for preparing and configuring HTTP clients with authentication and encryption
 * for the suspected fraud API operations. This class handles the setup of API clients with
 * OAuth1 signing and optional field-level encryption capabilities for suspected fraud operations.
 *
 * <p>The class provides two main configuration options:
 * <ul>
 *   <li>Basic environment setup with OAuth1 authentication only</li>
 *   <li>Enhanced setup with both OAuth1 authentication and field-level encryption</li>
 * </ul>
 *
 * <p>Configuration properties are read from application.properties and include:
 * <ul>
 *   <li>API base URL and suspected fraud endpoints</li>
 *   <li>OAuth consumer keys and keystore information</li>
 *   <li>Encryption certificates and keys for suspected fraud data</li>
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
     * Property key for the suspected fraud API endpoint path.
     */
    private static final String END_POINT = "mastercard.fld.suspected.client.ref.app.endpoint";

    /**
     * Property key for the OAuth consumer key used for suspected fraud API authentication.
     */
    private static final String CONSUMER_KEY = "mastercard.fld.suspected.client.ref.app.consumer.key";

    /**
     * Property key for the path to the P12 keystore file containing the signing certificate.
     */
    private static final String KEYSTORE_PATH = "mastercard.fld.suspected.client.p12.path";

    /**
     * Property key for the keystore alias of the signing certificate.
     */
    private static final String KEYSTORE_ALIAS = "mastercard.fld.suspected.client.ref.app.keystore.alias";

    /**
     * Property key for the keystore password.
     */
    private static final String KEYSTORE_PASS = "mastercard.fld.suspected.client.ref.app.keystore.password";

    /**
     * Property key for the encryption certificate file path for suspected fraud operations.
     */
    private static final String ENCRYPTION_CERT = "mastercard.fld.suspected.client.ref.app.encryption.file";

    /**
     * Property key for the encryption key identifier for suspected fraud operations.
     */
    private static final String ENCRYPTION_KEY = "mastercard.fld.suspected.client.ref.app.encryption.key";

    /**
     * The configured API client instance used for all suspected fraud API operations.
     */
    private static ApiClient client;

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private BaseClassUtil() {
        // Utility class - no instantiation allowed
    }

    /**
     * Retrieves the configured API client instance for suspected fraud operations.
     *
     * @return the configured ApiClient instance, or null if not yet initialized
     */
    public static ApiClient getClient() {

        return client;
    }

    /**
     * Sets up the API client environment with OAuth1 authentication only for suspected fraud operations.
     * This method configures the client with basic authentication capabilities
     * but without field-level encryption. Suitable for non-sensitive operations.
     *
     * <p>The setup includes:
     * <ul>
     *   <li>Base URL and suspected fraud endpoint configuration</li>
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
     * Sets up the API client environment with both OAuth1 authentication and field-level encryption
     * for suspected fraud operations. This method configures the client with enhanced security
     * capabilities suitable for handling sensitive suspected fraud data that requires encryption.
     *
     * <p>The setup includes:
     * <ul>
     *   <li>Base URL and suspected fraud endpoint configuration</li>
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
        System.out.println(PropertyFileReader.getProperty(BASE_URL) + PropertyFileReader.getProperty(END_POINT));
        System.out.println(ENCRYPTION_CERT+" "+ ENCRYPTION_KEY+""+KEYSTORE_PATH+""+KEYSTORE_PASS+""+ KEYSTORE_ALIAS+"" +CONSUMER_KEY);


        client.setHttpClient(client.getHttpClient()
            .newBuilder()
            // Add Encryption
            .addInterceptor(ObjectUtility.createEncryptionConfig(ENCRYPTION_CERT, ENCRYPTION_KEY))
            // Add Signing info
            .addInterceptor(ObjectUtility.createSigningInfo(KEYSTORE_PATH, KEYSTORE_PASS, KEYSTORE_ALIAS, CONSUMER_KEY))
            .build());
    }

    /**
     * Creates and returns an API callback instance for handling asynchronous suspected fraud API operations.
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
