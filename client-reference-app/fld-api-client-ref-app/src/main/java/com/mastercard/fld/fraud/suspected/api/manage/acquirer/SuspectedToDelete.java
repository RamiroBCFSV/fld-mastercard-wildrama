package com.mastercard.fld.fraud.suspected.api.manage.acquirer;

import java.io.IOException;

import com.mastercard.developer.encryption.EncryptionException;
import com.mastercard.fld.api.fld.suspected.ApiException;
import com.mastercard.fld.api.fld.suspected.api.SuspectedFraudManagementApi;
import com.mastercard.fld.api.fld.suspected.model.Fraud;
import com.mastercard.fld.api.fld.suspected.model.SuspectedFraudStateChange;
import com.mastercard.fld.fraud.constants.Constants;
import com.mastercard.fld.fraud.suspected.helper.RequestHelper;
import com.mastercard.fld.utility.ObjectUtility;
import com.mastercard.fld.utility.FraudRequestFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Service class for deleting suspected fraud cases from the Mastercard FLD (Fraud Loss Database) API.
 * This class provides acquirer-specific functionality to perform fraud deletion operations by changing
 * the fraud state through the suspected fraud management API.
 *
 * <p>The class handles the complete workflow of:
 * <ul>
 *   <li>Creating properly formatted suspected fraud deletion requests</li>
 *   <li>Initializing encrypted API client for secure deletion operations</li>
 *   <li>Submitting fraud state change requests to delete suspected cases</li>
 *   <li>Processing and logging API responses</li>
 * </ul>
 *
 * <p>Suspected fraud deletion is typically performed by acquirers when:
 * <ul>
 *   <li>A suspected fraud case was submitted in error</li>
 *   <li>Investigation reveals the transaction was legitimate</li>
 *   <li>Administrative corrections are needed in the suspected fraud database</li>
 *   <li>Compliance requirements mandate removal of incorrectly flagged cases</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * SuspectedToDelete fraudDeleter = new SuspectedToDelete();
 * SuspectedFraudStateChange deleteRequest = fraudDeleter.createRequest();
 * Fraud response = fraudDeleter.deleteFraud(deleteRequest);
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see SuspectedFraudManagementApi
 * @see SuspectedFraudStateChange
 * @see FraudRequestFactory
 */
public class SuspectedToDelete {

    /**
     * Logger instance for logging suspected fraud deletion operations and errors.
     */
    private static final Logger logger = LogManager.getLogger(SuspectedToDelete.class);

    /**
     * Helper instance for handling API requests, authentication, and encryption.
     */
    private RequestHelper helper = new RequestHelper();

    /**
     * Main method demonstrating the usage of SuspectedToDelete class.
     * Creates a sample suspected fraud deletion request and processes the response.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        SuspectedToDelete call = new SuspectedToDelete();
        ObjectUtility.printJavaObjectOnColsole(call.deleteFraud(call.createRequest()));
    }

    /**
     * Deletes a suspected fraud case by changing its state through the suspected fraud management API.
     * This method handles the complete deletion process including encryption setup,
     * API authentication, request submission, and response processing.
     *
     * @param request the SuspectedFraudStateChange object containing all details for the fraud deletion
     * @return a Fraud object representing the API response after deletion, or null if deletion fails
     * @throws RuntimeException if there are issues with encryption, API communication, or I/O operations
     *
     * @see SuspectedFraudStateChange
     * @see Fraud
     * @see SuspectedFraudManagementApi#fraudStateCall(SuspectedFraudStateChange, okhttp3.Callback)
     */
    public Fraud deleteFraud(SuspectedFraudStateChange request) {

        try {
            helper.initiateEncryptClient();
            SuspectedFraudManagementApi fraudApi = new SuspectedFraudManagementApi(helper.getClient());
            return ObjectUtility.returnResponseAndPrintOnColsole(Constants.SUSPECTED_FRAUD_API,
                fraudApi.getApiClient().getBasePath() + "/fraud-states", "put",
                helper.apiCall(fraudApi.fraudStateCall(request, helper.getCallback())), Fraud.class);
        } catch (ApiException | IOException | EncryptionException exception) {
            logger.error(exception);
            return null;
        }
    }

    /**
     * Creates a sample SuspectedFraudStateChange request object with predefined test data for deletion.
     * This method demonstrates how to properly construct a suspected fraud deletion request
     * using the FraudRequestFactory with all required fields.
     *
     * <p>The created request includes:
     * <ul>
     *   <li>Audit control number for tracking the existing suspected fraud case</li>
     *   <li>Reference ID identifying the specific fraud case to delete</li>
     *   <li>Timestamp indicating when the deletion was requested</li>
     *   <li>ICA number and provider ID for authentication</li>
     *   <li>Operation type set to DELETE</li>
     *   <li>Descriptive memo explaining the deletion reason</li>
     * </ul>
     *
     * @return a fully populated SuspectedFraudStateChange object ready for deletion submission
     *
     * @see SuspectedFraudStateChange
     * @see FraudRequestFactory#createBaseRequest(String, String, String, String, String, String, String)
     */
    public SuspectedFraudStateChange createRequest() {
        return FraudRequestFactory.createBaseRequest(
                "137140225332114",
                "ewq4d943-vpbd-41y6-89wd-69b19792bdd7",
                "2025-11-07T20:34:37",
                "5313",
                "DELETE",
                "20",
                "Request Description"
        );
    }
}
