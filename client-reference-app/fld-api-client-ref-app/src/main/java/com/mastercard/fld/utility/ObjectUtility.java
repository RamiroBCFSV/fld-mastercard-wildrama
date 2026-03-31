package com.mastercard.fld.utility;

import java.io.IOException;
// import java.net.URI;
// import java.nio.charset.StandardCharsets;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;

import com.google.gson.Gson;
import com.mastercard.developer.encryption.EncryptionException;
import com.mastercard.developer.interceptors.OkHttpFieldLevelEncryptionInterceptor;
import com.mastercard.developer.interceptors.OkHttpOAuth1Interceptor;
// import com.mastercard.developer.oauth.OAuth;
import com.mastercard.developer.utils.AuthenticationUtils;
// import com.mastercard.fld.api.fld.confirmed.model.FraudDeleteAndConfirm;
// import com.mastercard.fld.api.fld.confirmed.model.FraudState;

import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;

/**
 * Utility class providing common functionality for handling HTTP responses, authentication,
 * encryption, and object conversion for the FLD (Fraud Loss Database) API client.
 *
 * This class contains static methods for:
 * - Creating OAuth1 signing interceptors for API authentication
 * - Setting up field-level encryption interceptors
 * - Converting HTTP responses to Java objects
 * - Handling response logging and console output
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 */
public class ObjectUtility {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private ObjectUtility() {
        // Constructor - utility class should not be instantiated
    }

    /**
     * Creates an OAuth1 signing interceptor for API authentication.
     * This method loads the signing key from the specified keystore and creates
     * an interceptor that will sign all outgoing HTTP requests.
     *
     * @param keyStorePath the path to the keystore file containing the signing key
     * @param keyStorePassword the password for the keystore
     * @param keystoreAlias the alias of the signing key within the keystore
     * @param consumerKey the OAuth consumer key for API authentication
     * @return an OkHttpOAuth1Interceptor configured with the signing key and consumer key
     * @throws RuntimeException if there's an error loading the signing key
     */
    public static OkHttpOAuth1Interceptor createSigningInfo(String keyStorePath, String keyStorePassword, String keystoreAlias,
                    String consumerKey) {

        PrivateKey signingKey = null;
        try {
            signingKey = AuthenticationUtils.loadSigningKey(PropertyFileReader.getProperty(keyStorePath),
                PropertyFileReader.getProperty(keystoreAlias), PropertyFileReader.getProperty(keyStorePassword));
            // System.out.println(signingKey);
        } catch (IOException | KeyStoreException | CertificateException | NoSuchAlgorithmException | UnrecoverableKeyException exception) {
            HttpLoggingInterceptor.Logger.DEFAULT.log(exception.toString());
        }
        // Gson gson = new Gson();
        // try {
        //     String request = gson.toJson(createRequest());
        //     String abc = OAuth.getAuthorizationHeader(URI.create("https://sandbox.api.mastercard.com/fld/confirmed-frauds/fraud-states"),
        //         "PUT", request, StandardCharsets.UTF_8, consumerKey, signingKey);
        //     System.out.println("\n\n\n" + abc);
        // } catch (Exception e) {
        //     // TODO Auto-generated catch block
        //     e.printStackTrace();
        // }
        return new OkHttpOAuth1Interceptor(PropertyFileReader.getProperty(consumerKey), signingKey);
    }

    /**
     * Creates a field-level encryption interceptor for sensitive data protection.
     * This method configures encryption for API requests and responses to ensure
     * sensitive fraud data is properly encrypted during transmission.
     *
     * @param encryptionCertificatePath the path to the encryption certificate
     * @param encryptionKey the encryption key identifier or path
     * @return an OkHttpFieldLevelEncryptionInterceptor configured for field-level encryption
     * @throws EncryptionException if there's an error setting up the encryption configuration
     */
    public static OkHttpFieldLevelEncryptionInterceptor createEncryptionConfig(String encryptionCertificatePath, String encryptionKey)
                    throws EncryptionException {

        return new OkHttpFieldLevelEncryptionInterceptor(EncryptionHelper
            .encryptionConfig(PropertyFileReader.getProperty(encryptionCertificatePath), PropertyFileReader.getProperty(encryptionKey)));
    }

    /**
     * Converts a JSON response body to a Java object of the specified type.
     * Uses Google Gson library for JSON deserialization.
     *
     * @param <T> the generic type of the target Java object
     * @param clazz the Class object representing the target type
     * @param body the JSON string to be converted
     * @return the deserialized Java object, or null if conversion fails
     */
    public static <T> T getResponseAsJavaObject(Class<T> clazz, String body) {

        T fraud = null;;
        Gson gson = new Gson();
        try {
            fraud = gson.fromJson(body, clazz);
        } catch (Exception ex) {
            // Check for null object.
            ex.printStackTrace();
        }
        return fraud;
    }

    /**
     * Processes an HTTP response, logs it, prints it to console, and converts it to a Java object.
     * This method handles both successful and error responses, providing comprehensive logging
     * and error handling for API calls.
     *
     * @param <T> the generic type of the expected response object
     * @param api the API type identifier (e.g., "confirmed" or "suspected")
     * @param url the full URL of the API endpoint that was called
     * @param method the HTTP method used (GET, POST, PUT, DELETE)
     * @param response the HTTP response object from the API call
     * @param clazz the Class object representing the expected response type
     * @return the deserialized response object, or null if the response indicates an error
     * @throws IOException if there's an error reading the response body
     */
    public static <T> T returnResponseAndPrintOnColsole(String api, String url, String method, Response response, Class<T> clazz)
                    throws IOException {

        int httpCode = response.code();
        if (response.code() >= 400) {
            LoggerUtil.logResponse(api, url, method, httpCode, "", response.message());
            System.out.println("\nResponse payload - \n\tHttp Code - " + httpCode + "\n\tBody - " + response.message());
            return null;
        }
        String locationHeader = response.header("Location", "Not present");
        String body = response.body().string();

        LoggerUtil.logResponse(api, url, method, httpCode, locationHeader, body);

        System.out
            .println("\nResponse payload - \n\tHttp Code - " + httpCode + "\n\tLocation header - " + locationHeader + "\n\tBody - " + body);

        T fraud = ObjectUtility.getResponseAsJavaObject(clazz, body);
        return fraud;
    }

    /**
     * Prints a Java object to the console for debugging and demonstration purposes.
     * Uses the object's toString() method to provide a readable representation.
     *
     * @param obj the Java object to be printed to console
     */
    public static void printJavaObjectOnColsole(Object obj) {

        System.out.println("\nJava object - \n" + obj);
    }
}
