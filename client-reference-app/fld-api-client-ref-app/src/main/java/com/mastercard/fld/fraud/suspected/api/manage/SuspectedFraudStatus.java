package com.mastercard.fld.fraud.suspected.api.manage;

import java.io.IOException;

import com.mastercard.fld.api.fld.suspected.ApiException;
import com.mastercard.fld.api.fld.suspected.api.SuspectedFraudManagementApi;
import com.mastercard.fld.api.fld.suspected.model.Fraud;
import com.mastercard.fld.fraud.constants.Constants;
import com.mastercard.fld.fraud.suspected.helper.RequestHelper;
import com.mastercard.fld.utility.ObjectUtility;

/**
 * Service class for retrieving suspected fraud status information from the Mastercard FLD (Fraud Loss Database) API.
 * This class provides functionality to query the status of suspected fraud cases using various identifiers
 * such as ICA number, reference ID, and account number.
 *
 * <p>The class handles:
 * <ul>
 *   <li>Setting up non-encrypted API client for suspected fraud status queries</li>
 *   <li>Constructing proper status query requests for suspected cases</li>
 *   <li>Executing API calls to retrieve suspected fraud status information</li>
 *   <li>Processing and logging API responses</li>
 * </ul>
 *
 * <p>Suspected fraud status queries are useful for:
 * <ul>
 *   <li>Tracking the current state of suspected fraud investigations</li>
 *   <li>Monitoring cases that require further verification</li>
 *   <li>Determining if suspected cases have been confirmed or dismissed</li>
 *   <li>Auditing and compliance reporting for suspected fraud activities</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * SuspectedFraudStatus statusChecker = new SuspectedFraudStatus();
 * Fraud fraudInfo = statusChecker.fraudStatus("30743", "ref123", "329403031969792");
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see SuspectedFraudManagementApi
 * @see Fraud
 */
public class SuspectedFraudStatus {

    /**
     * Helper instance for handling API requests and client setup.
     */
    private RequestHelper helper = new RequestHelper();

    /**
     * Main method demonstrating the usage of SuspectedFraudStatus class.
     * Creates a sample suspected fraud status query and processes the response.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        SuspectedFraudStatus call = new SuspectedFraudStatus();
        ObjectUtility.printJavaObjectOnColsole(call.fraudStatus("30743", "ecb4d817-fond-4296-87wd-60c19792bdn6", "329403031969792"));
    }

    /**
     * Retrieves the status of a suspected fraud case from the suspected fraud API.
     * This method queries the API using the provided identifiers to fetch
     * current status information for a specific suspected fraud case.
     *
     * @param ica the Interbank Card Association number identifying the issuer
     * @param refId the reference ID of the suspected fraud case to query
     * @param acn the auditControlnumber associated with the suspected fraud case
     * @return a Fraud object containing the current status and details, or null if query fails
     * @throws RuntimeException if there are issues with API communication or I/O operations
     *
     * @see Fraud
     * @see SuspectedFraudManagementApi#fraudRequestStatusCall(String, String, String, okhttp3.Callback)
     */
    public Fraud fraudStatus(String ica, String refId, String acn) {

        helper.initiateNonEncryptClient();
        SuspectedFraudManagementApi fraudApi = new SuspectedFraudManagementApi(helper.getClient());
        try {
            return ObjectUtility.returnResponseAndPrintOnColsole(Constants.SUSPECTED_FRAUD_API,
                fraudApi.getApiClient().getBasePath() + "/fraud-statuses/icas/" + ica + "?ref_id=" + refId + "&acn=" + acn, "get",
                helper.apiCall(fraudApi.fraudRequestStatusCall(ica, refId, acn, helper.getCallback())), Fraud.class);
        } catch (ApiException | IOException exception) {
            exception.printStackTrace();
            return null;
        }
    }
}
