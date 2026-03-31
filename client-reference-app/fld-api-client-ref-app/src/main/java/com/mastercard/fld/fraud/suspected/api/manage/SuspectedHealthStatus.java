package com.mastercard.fld.fraud.suspected.api.manage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mastercard.fld.api.fld.suspected.ApiException;
import com.mastercard.fld.api.fld.suspected.Pair;
import com.mastercard.fld.fraud.suspected.helper.RequestHelper;

import okhttp3.Call;
import okhttp3.Response;

/**
 * Service class for checking the health status of the suspected fraud API endpoints.
 * This class provides functionality to verify API availability and connectivity by
 * performing health check requests against the suspected fraud API infrastructure.
 *
 * <p>The health check functionality is essential for:
 * <ul>
 *   <li>Verifying suspected fraud API service availability before processing data</li>
 *   <li>Monitoring system status for operational purposes</li>
 *   <li>Implementing health check patterns in microservice architectures</li>
 *   <li>Troubleshooting connectivity issues with suspected fraud services</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * RequestHelper helper = new RequestHelper();
 * helper.initiateNonEncryptClient();
 * Call call = SuspectedHealthStatus.buildGetHttpCall(helper, "/healthV2");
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
public class SuspectedHealthStatus {

    /**
     * Main method demonstrating the usage of SuspectedHealthStatus class.
     * Performs a health check request against the suspected fraud API and logs the response.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        RequestHelper helper = new RequestHelper();
        helper.initiateNonEncryptClient();
        try {
            Call call = buildGetHttpCall(helper, "/healthV2");
            Response response = call.execute();
            System.out.println("\nResponse " + new String(response.body().bytes()));
        } catch (ApiException | IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Builds an HTTP GET call for health check or other simple GET operations on suspected fraud API.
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
     * @param endPointString the endpoint path to append to the base URL (e.g., "/healthV2")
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
