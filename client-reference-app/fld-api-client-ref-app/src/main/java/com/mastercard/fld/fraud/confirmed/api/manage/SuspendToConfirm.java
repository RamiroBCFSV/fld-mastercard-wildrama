package com.mastercard.fld.fraud.confirmed.api.manage;

import java.io.IOException;

import com.mastercard.fld.api.fld.confirmed.ApiException;
import com.mastercard.fld.api.fld.confirmed.api.ConfirmedFraudManagementApi;
import com.mastercard.fld.api.fld.confirmed.model.Fraud;
import com.mastercard.fld.api.fld.confirmed.model.FraudDeleteAndConfirm;
import com.mastercard.fld.api.fld.confirmed.model.FraudState;
import com.mastercard.fld.fraud.confirmed.helper.RequestHelper;
import com.mastercard.fld.fraud.constants.Constants;
import com.mastercard.fld.utility.ObjectUtility;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Service class for confirming suspected fraud cases by changing their state from suspended to confirmed
 * in the Mastercard FLD (Fraud Loss Database) API. This class handles the transition of fraud cases
 * from suspected status to confirmed fraud status through the fraud state management API.
 *
 * <p>The class handles the complete workflow of:
 * <ul>
 *   <li>Creating properly formatted fraud confirmation requests</li>
 *   <li>Initializing non-encrypted API client for state change operations</li>
 *   <li>Submitting fraud state change requests to confirm suspected cases</li>
 *   <li>Processing and logging API responses</li>
 * </ul>
 *
 * <p>Fraud confirmation is typically performed when:
 * <ul>
 *   <li>Investigation confirms that a suspected fraud case is legitimate fraud</li>
 *   <li>Additional evidence supports the fraudulent nature of transactions</li>
 *   <li>Administrative processes require moving cases from suspected to confirmed status</li>
 *   <li>Compliance requirements mandate formal confirmation of fraud cases</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * SuspendToConfirm fraudConfirmer = new SuspendToConfirm();
 * FraudDeleteAndConfirm confirmRequest = fraudConfirmer.createRequest();
 * Fraud response = fraudConfirmer.confirmFraud(confirmRequest);
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see ConfirmedFraudManagementApi
 * @see FraudDeleteAndConfirm
 * @see FraudState#FDE
 */
public class SuspendToConfirm {

    /**
     * Logger instance for logging fraud confirmation operations and errors.
     */
    private static final Logger logger = LogManager.getLogger(SuspendToConfirm.class);

    /**
     * Helper instance for handling API requests and client setup.
     */
    private RequestHelper helper = new RequestHelper();

    /**
     * Main method demonstrating the usage of SuspendToConfirm class.
     * Creates a sample fraud confirmation request and processes the response.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        SuspendToConfirm call = new SuspendToConfirm();
        ObjectUtility.printJavaObjectOnColsole(call.confirmFraud(call.createRequest()));
    }

    /**
     * Confirms a suspected fraud case by changing its state to FDE (Fraud Confirmed).
     * This method handles the complete confirmation process including client setup,
     * API authentication, request submission, and response processing.
     *
     * @param request the FraudDeleteAndConfirm object containing all details for the fraud confirmation
     * @return a Fraud object representing the API response after confirmation, or null if confirmation fails
     * @throws RuntimeException if there are issues with API communication or I/O operations
     *
     * @see FraudDeleteAndConfirm
     * @see Fraud
     * @see ConfirmedFraudManagementApi#fraudStateCall(FraudDeleteAndConfirm, okhttp3.Callback)
     */
    public Fraud confirmFraud(FraudDeleteAndConfirm request) {

        helper.initiateNonEncryptClient();
        try {
            ConfirmedFraudManagementApi fraudApi = new ConfirmedFraudManagementApi(helper.getClient());
            return ObjectUtility.returnResponseAndPrintOnColsole(Constants.CONFIRMED_FRAUD_API,
                fraudApi.getApiClient().getBasePath() + "/fraud-states", "put",
                helper.apiCall(fraudApi.fraudStateCall(request, helper.getCallback())), Fraud.class);
        } catch (ApiException | IOException exception) {
            logger.error(exception);
            return null;
        }
    }

    /**
     * Creates a sample FraudDeleteAndConfirm request object with predefined test data for confirmation.
     * This method demonstrates how to properly construct a fraud confirmation request
     * with all required fields including audit control number, reference ID, and operation type.
     *
     * <p>The created request includes:
     * <ul>
     *   <li>Audit control number for tracking the existing suspected fraud case</li>
     *   <li>Reference ID identifying the specific fraud case to confirm</li>
     *   <li>Timestamp indicating when the confirmation was requested</li>
     *   <li>ICA number and provider ID for authentication</li>
     *   <li>Operation type set to FDE (Fraud Confirmed)</li>
     *   <li>Descriptive memo explaining the confirmation reason</li>
     * </ul>
     *
     * @return a fully populated FraudDeleteAndConfirm object ready for confirmation submission
     *
     * @see FraudDeleteAndConfirm
     * @see FraudState#FDE
     */
    public FraudDeleteAndConfirm createRequest() {

        FraudDeleteAndConfirm request = new FraudDeleteAndConfirm();
        request.setAuditControlNumber("758007786739712");
        request.setRefId("abq3d943-eabd-41y6-87wd-69c19792bdd6");
        request.setTimestamp("2025-08-21T08:53:07-05:00");
        request.setIcaNumber("30743");
        request.setOperationType(FraudState.FDE);
        request.setProviderId("10");
        request.setMemo("Request Description");
        return request;
    }
}
