package com.mastercard.fld.fraud.confirmed.api.manage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mastercard.fld.api.fld.confirmed.ApiException;
import com.mastercard.fld.api.fld.confirmed.Pair;
import com.mastercard.fld.fraud.confirmed.helper.RequestHelper;

import okhttp3.Call;
import okhttp3.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Service class for checking the health status of the confirmed fraud API endpoints.
 * This class provides functionality to verify API availability and connectivity by
 * performing health check requests against the API infrastructure.
 *
 * <p>The health check functionality is essential for:
 * <ul>
 *   <li>Verifying API service availability before processing fraud data</li>
 *   <li>Monitoring system status for operational purposes</li>
 *   <li>Implementing health check patterns in microservice architectures</li>
 *   <li>Troubleshooting connectivity issues</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * RequestHelper helper = new RequestHelper();
 * helper.initiateNonEncryptClient();
 * Call call = ConfirmedHealthStatus.buildGetHttpCall(helper, "/health");
 * Response response = call.execute();
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see RequestHelper
 * @see okhttp3.Call
 * @see okhttp3.Response
 */
public class ConfirmedHealthStatus {

    /**
     * Logger instance for logging health check operations and responses.
     */
    private static final Logger logger = LogManager.getLogger(ConfirmedHealthStatus.class);

    /**
     * Main method demonstrating the usage of ConfirmedHealthStatus class.
     * Performs a health check request against the API and logs the response.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        RequestHelper helper = new RequestHelper();
        helper.initiateNonEncryptClient();
        try {
            Call call = buildGetHttpCall(helper, "/health");
            Response response = call.execute();
            logger.info("\nResponse " + new String(response.body().bytes()));
        } catch (ApiException | IOException exception) {
            logger.error(exception);
        }
    }

    /**
     * Builds an HTTP GET call for health check or other simple GET operations.
     * This method constructs a basic GET request with minimal parameters,
     * suitable for health checks and status queries that don't require authentication.
     *
     * <p>The method creates empty parameter collections for:
     * <ul>
     *   <li>Query parameters and collection query parameters</li>
     *   <li>Header parameters and cookie parameters</li>
     *   <li>Form parameters and authentication names</li>
     * </ul>
     *
     * @param helper the RequestHelper instance providing the configured API client
     * @param endPointString the endpoint path to append to the base URL (e.g., "/health")
     * @return a configured Call object ready for execution
     * @throws ApiException if there's an error building the HTTP call
     *
     * @see RequestHelper#getClient()
     * @see okhttp3.Call
     */
    public static Call buildGetHttpCall(RequestHelper helper, String endPointString) throws ApiException {

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();
        String[] localVarAuthNames = new String[] {};

        return helper.getClient()
            .buildCall(helper.getClient().getBasePath(), endPointString, "GET", localVarQueryParams, localVarCollectionQueryParams, null,
                localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, helper.getCallback());
    }
}
