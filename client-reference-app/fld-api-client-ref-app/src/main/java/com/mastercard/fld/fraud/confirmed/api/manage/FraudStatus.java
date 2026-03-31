package com.mastercard.fld.fraud.confirmed.api.manage;

import java.io.IOException;

import com.mastercard.fld.api.fld.confirmed.ApiException;
import com.mastercard.fld.api.fld.confirmed.api.ConfirmedFraudManagementApi;
import com.mastercard.fld.api.fld.confirmed.model.Fraud;
import com.mastercard.fld.fraud.confirmed.helper.RequestHelper;
import com.mastercard.fld.fraud.constants.Constants;
import com.mastercard.fld.utility.ObjectUtility;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Service class for retrieving fraud status information from the Mastercard FLD (Fraud Loss Database) API.
 * This class provides functionality to query the status of confirmed fraud cases using various identifiers
 * such as ICA number, reference ID, and account number.
 *
 * <p>The class handles:
 * <ul>
 *   <li>Setting up non-encrypted API client for status queries</li>
 *   <li>Constructing proper status query requests</li>
 *   <li>Executing API calls to retrieve fraud status</li>
 *   <li>Processing and logging API responses</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * FraudStatus statusChecker = new FraudStatus();
 * Fraud fraudInfo = statusChecker.fraudStatus("2742", "ref123", "337338121801728");
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see ConfirmedFraudManagementApi
 * @see Fraud
 */
public class FraudStatus {

    /**
     * Logger instance for logging fraud status operations and errors.
     */
    private static final Logger logger = LogManager.getLogger(FraudStatus.class);

    /**
     * Helper instance for handling API requests and client setup.
     */
    private RequestHelper helper = new RequestHelper();

    /**
     * Main method demonstrating the usage of FraudStatus class.
     * Creates a sample fraud status query and processes the response.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        fraudCreator();
    }

    /**
     * Static helper method to demonstrate fraud status querying functionality.
     * This method creates an instance of FraudStatus and executes a sample status query
     * with predefined test parameters.
     */
    static void fraudCreator(){
        FraudStatus call = new FraudStatus();
        ObjectUtility.printJavaObjectOnColsole(call.fraudStatus("2742", "985kxk9a-5o2t-kt8a-cta9-eqw7fvref87r", "337338121801728"));
    }

    /**
     * Retrieves the status of a fraud case from the confirmed fraud API.
     * This method queries the API using the provided identifiers to fetch
     * current status information for a specific fraud case.
     *
     * @param ica the Interbank Card Association number identifying the issuer
     * @param refId the reference ID of the fraud case to query
     * @param acn the auditControlnumber associated with the fraud case
     * @return a Fraud object containing the current status and details, or null if query fails
     * @throws RuntimeException if there are issues with API communication or I/O operations
     *
     * @see Fraud
     * @see ConfirmedFraudManagementApi#fraudRequestStatusCall(String, String, String, okhttp3.Callback)
     */
    public Fraud fraudStatus(String ica, String refId, String acn) {

        helper.initiateNonEncryptClient();
        ConfirmedFraudManagementApi fraudApi = new ConfirmedFraudManagementApi(helper.getClient());
        try {
            return ObjectUtility.returnResponseAndPrintOnColsole(Constants.CONFIRMED_FRAUD_API,
                fraudApi.getApiClient().getBasePath() + "/fraud-statuses/icas/" + ica + "?ref_id=" + refId + "&acn=" + acn, "get",
                helper.apiCall(fraudApi.fraudRequestStatusCall(ica, refId, acn, helper.getCallback())), Fraud.class);
        } catch (ApiException | IOException | IllegalStateException exception) {
            logger.error(exception);
            return null;
        }
    }
}
