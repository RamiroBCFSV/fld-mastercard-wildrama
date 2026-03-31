package com.mastercard.fld.fraud.confirmed.helper;

import java.io.IOException;

import com.mastercard.developer.encryption.EncryptionException;
import com.mastercard.fld.api.fld.confirmed.ApiCallback;
import com.mastercard.fld.api.fld.confirmed.ApiClient;
import com.mastercard.fld.fraud.confirmed.BaseClassUtil;

import okhttp3.Call;
import okhttp3.Response;

/**
 * Helper class for managing API client initialization and HTTP request execution
 * for the confirmed fraud API operations. This class provides a simplified interface
 * for setting up authentication, encryption, and executing API calls.
 *
 * <p>The class supports both encrypted and non-encrypted API client configurations,
 * allowing flexibility based on the security requirements of different API endpoints.
 *
 * <p>Example usage:
 * <pre>
 * RequestHelper helper = new RequestHelper();
 * helper.initiateEncryptClient();
 * ApiClient client = helper.getClient();
 * Response response = helper.apiCall(someApiCall);
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see BaseClassUtil
 * @see ApiClient
 * @see ApiCallback
 */
public class RequestHelper {

    /**
     * Initializes a non-encrypted API client for basic API operations.
     * This method sets up the environment with OAuth1 authentication but
     * without field-level encryption capabilities.
     */
    public void initiateNonEncryptClient() {

        BaseClassUtil.setUpEnv();
    }

    /**
     * Initializes an encrypted API client with field-level encryption capabilities.
     * This method sets up the environment with both OAuth1 authentication and
     * field-level encryption for secure handling of sensitive fraud data.
     *
     * @throws EncryptionException if there's an error setting up the encryption configuration
     */
    public void initiateEncryptClient() throws EncryptionException {

        BaseClassUtil.setUpEncryptionEnv();
    }

    /**
     * Retrieves the configured API client instance.
     * The client must be initialized using either {@code initiateNonEncryptClient()}
     * or {@code initiateEncryptClient()} before calling this method.
     *
     * @return the configured ApiClient instance ready for API operations
     */
    public ApiClient getClient() {

        return BaseClassUtil.getClient();
    }

    /**
     * Retrieves the API callback instance for asynchronous operations.
     * This callback can be used for handling API responses in asynchronous calls.
     *
     * @return the configured ApiCallback instance
     */
    public ApiCallback getCallback() {

        return BaseClassUtil.getCallback();
    }

    /**
     * Executes an HTTP API call and returns the response.
     * This method provides a simplified interface for executing prepared API calls
     * and handling the HTTP response.
     *
     * @param call the prepared HTTP call to be executed
     * @return the HTTP response from the API call
     * @throws IOException if there's an error executing the HTTP call
     */
    public Response apiCall(Call call) throws IOException {

        return call.execute();
    }
}
