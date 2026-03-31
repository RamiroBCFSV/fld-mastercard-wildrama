package com.mastercard.fld.fraud.confirmed.api.manage;

import java.io.IOException;

import com.google.gson.JsonSyntaxException;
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
 * Service class for deleting confirmed fraud cases from the Mastercard FLD (Fraud Loss Database) API.
 * This class provides functionality to perform fraud deletion operations by changing the fraud state
 * to FDD (Fraud Delete) through the confirmed fraud management API.
 *
 * <p>The class handles the complete workflow of:
 * <ul>
 *   <li>Creating properly formatted fraud deletion requests</li>
 *   <li>Initializing non-encrypted API client for deletion operations</li>
 *   <li>Submitting fraud state change requests to delete fraud cases</li>
 *   <li>Processing and logging API responses</li>
 * </ul>
 *
 * <p>Fraud deletion is typically performed when:
 * <ul>
 *   <li>A fraud case was submitted in error</li>
 *   <li>Additional investigation reveals the transaction was legitimate</li>
 *   <li>Administrative corrections are needed in the fraud database</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * DeleteFraud fraudDeleter = new DeleteFraud();
 * FraudDeleteAndConfirm deleteRequest = fraudDeleter.createRequest();
 * Fraud response = fraudDeleter.deleteFraud(deleteRequest);
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see ConfirmedFraudManagementApi
 * @see FraudDeleteAndConfirm
 * @see FraudState
 */
public class DeleteFraud {

    /**
     * Logger instance for logging fraud deletion operations and errors.
     */
    private static final Logger logger = LogManager.getLogger(DeleteFraud.class);

    /**
     * Helper instance for handling API requests and client setup.
     */
    private RequestHelper helper = new RequestHelper();

    /**
     * Main method demonstrating the usage of DeleteFraud class.
     * Creates a sample fraud deletion request and processes the response.
     *
     * @param args command line arguments (not used)
     * @throws JsonSyntaxException if there's an error parsing JSON responses
     */
    public static void main(String[] args) throws JsonSyntaxException {

        DeleteFraud call = new DeleteFraud();
        ObjectUtility.printJavaObjectOnColsole(call.deleteFraud(call.createRequest()));
    }

    /**
     * Deletes a confirmed fraud case by changing its state to FDD (Fraud Delete).
     * This method handles the complete deletion process including client setup,
     * API authentication, request submission, and response processing.
     *
     * @param request the FraudDeleteAndConfirm object containing all details for the fraud deletion
     * @return a Fraud object representing the API response after deletion, or null if deletion fails
     * @throws RuntimeException if there are issues with API communication or I/O operations
     *
     * @see FraudDeleteAndConfirm
     * @see Fraud
     * @see ConfirmedFraudManagementApi#fraudStateCall(FraudDeleteAndConfirm, okhttp3.Callback)
     */
    public Fraud deleteFraud(FraudDeleteAndConfirm request) {

        helper.initiateNonEncryptClient();
        ConfirmedFraudManagementApi fraudApi = new ConfirmedFraudManagementApi(helper.getClient());
        try {
            return ObjectUtility.returnResponseAndPrintOnColsole(Constants.CONFIRMED_FRAUD_API,
                fraudApi.getApiClient().getBasePath() + "/fraud-states", "put",
                helper.apiCall(fraudApi.fraudStateCall(request, helper.getCallback())), Fraud.class);
        } catch (ApiException | IOException  | IllegalStateException exception) {
            logger.error(exception);
            return null;
        }
    }

    /**
     * Creates a sample FraudDeleteAndConfirm request object with predefined test data.
     * This method demonstrates how to properly construct a fraud deletion request
     * with all required fields including audit control number, reference ID, and operation type.
     *
     * <p>The created request includes:
     * <ul>
     *   <li>Timestamp indicating when the deletion was requested</li>
     *   <li>Audit control number for tracking and auditing purposes</li>
     *   <li>Reference ID identifying the specific fraud case to delete</li>
     *   <li>ICA number and provider ID for authentication</li>
     *   <li>Operation type set to FDD (Fraud Delete)</li>
     *   <li>Descriptive memo explaining the deletion reason</li>
     * </ul>
     *
     * @return a fully populated FraudDeleteAndConfirm object ready for deletion submission
     *
     * @see FraudDeleteAndConfirm
     * @see FraudState#FDD
     */
    public FraudDeleteAndConfirm createRequest() {

        FraudDeleteAndConfirm request = new FraudDeleteAndConfirm();
        request.setTimestamp("2025-08-21T08:50:50-05:00");
        request.setAuditControlNumber("337338121801728");
        request.setRefId("aab34943-e1sd-42y6-87wd-69c19792bdd6");
        request.setIcaNumber("2742");
        request.setProviderId("10");
        request.setOperationType(FraudState.FDD);
        request.setMemo("Request Description");
        return request;
    }
}
