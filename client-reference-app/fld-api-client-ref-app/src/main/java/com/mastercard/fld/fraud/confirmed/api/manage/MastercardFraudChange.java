package com.mastercard.fld.fraud.confirmed.api.manage;

import java.io.IOException;

import com.mastercard.developer.encryption.EncryptionException;
import com.mastercard.fld.api.fld.confirmed.ApiException;
import com.mastercard.fld.api.fld.confirmed.api.ConfirmedFraudManagementApi;
import com.mastercard.fld.api.fld.confirmed.model.Fraud;
import com.mastercard.fld.api.fld.confirmed.model.UpdatedMastercardFraud;
import com.mastercard.fld.fraud.confirmed.helper.RequestHelper;
import com.mastercard.fld.fraud.constants.Constants;
import com.mastercard.fld.utility.ObjectUtility;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Service class for updating existing Mastercard fraud cases in the FLD (Fraud Loss Database) API.
 * This class provides functionality to modify confirmed fraud cases by submitting updated fraud information
 * through the confirmed fraud management API.
 *
 * <p>The class handles the complete workflow of:
 * <ul>
 *   <li>Creating properly formatted fraud update requests</li>
 *   <li>Initializing encrypted API client for secure data transmission</li>
 *   <li>Submitting fraud modification data to the API</li>
 *   <li>Processing and logging API responses</li>
 * </ul>
 *
 * <p>Fraud updates are typically performed when:
 * <ul>
 *   <li>Additional information about a fraud case becomes available</li>
 *   <li>Fraud type or subtype classifications need correction</li>
 *   <li>Security indicators or exemption codes require updates</li>
 *   <li>Administrative corrections are needed for existing cases</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * MastercardFraudChange fraudUpdater = new MastercardFraudChange();
 * UpdatedMastercardFraud updateRequest = fraudUpdater.createRequest();
 * Fraud response = fraudUpdater.submitFraudChange(updateRequest);
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see ConfirmedFraudManagementApi
 * @see UpdatedMastercardFraud
 * @see Fraud
 */
public class MastercardFraudChange {

    /**
     * Logger instance for logging fraud update operations and errors.
     */
    private static final Logger logger = LogManager.getLogger(MastercardFraudChange.class);

    /**
     * Helper instance for handling API requests, authentication, and encryption.
     */
    private RequestHelper helper = new RequestHelper();

    /**
     * Main method demonstrating the usage of MastercardFraudChange class.
     * Creates a sample fraud update request and processes the response.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        MastercardFraudChange call = new MastercardFraudChange();
        ObjectUtility.printJavaObjectOnColsole(call.submitFraudChange(call.createRequest()));
    }

    /**
     * Submits an updated Mastercard fraud case to the confirmed fraud management API.
     * This method handles the complete update process including encryption setup,
     * API authentication, request submission, and response processing.
     *
     * @param request the UpdatedMastercardFraud object containing all updated fraud details
     * @return a Fraud object representing the API response after the update, or null if update fails
     * @throws RuntimeException if there are issues with encryption, API communication, or I/O operations
     *
     * @see UpdatedMastercardFraud
     * @see Fraud
     * @see ConfirmedFraudManagementApi#updateMastercardFraudCall(UpdatedMastercardFraud, okhttp3.Callback)
     */
    public Fraud submitFraudChange(UpdatedMastercardFraud request) {

        try {
            helper.initiateEncryptClient();
            ConfirmedFraudManagementApi fraudApi = new ConfirmedFraudManagementApi(helper.getClient());
            return ObjectUtility.returnResponseAndPrintOnColsole(Constants.CONFIRMED_FRAUD_API,
                fraudApi.getApiClient().getBasePath() + "/mastercard-frauds", "put",
                helper.apiCall(fraudApi.updateMastercardFraudCall(request, helper.getCallback())), Fraud.class);
        } catch (ApiException | EncryptionException | IOException exception) {
            logger.error(exception);
            return null;
        }
    }

    /**
     * Creates a sample UpdatedMastercardFraud request object with predefined test data.
     * This method demonstrates how to properly construct a fraud update request
     * with all required fields and updated fraud information.
     *
     * <p>The created request includes:
     * <ul>
     *   <li>Audit control number for tracking the existing fraud case</li>
     *   <li>Reference ID and timestamp for the update operation</li>
     *   <li>ICA number identifying the issuer</li>
     *   <li>Updated fraud type and subtype codes</li>
     *   <li>Modified account device type and possession indicators</li>
     *   <li>Updated fraud posting date and SCA exemption codes</li>
     *   <li>Descriptive memo explaining the changes made</li>
     * </ul>
     *
     * @return a fully populated UpdatedMastercardFraud object ready for submission
     *
     * @see UpdatedMastercardFraud
     */
    public UpdatedMastercardFraud createRequest() {

        UpdatedMastercardFraud request = new UpdatedMastercardFraud();
        request.setAuditControlNumber("337338121801728");
        request.setRefId("nnnd943-eacd-42y6-87wd-69c19792bdea0");
        request.setTimestamp("2025-08-21T20:34:37-06:00");
        request.setIcaNumber("2742");
        request.setFraudTypeCode("01");
        request.setFraudSubTypeCode("K");
        request.setAccountDeviceType("1");
        request.setCardInPossession("Y");
        request.setFraudPostedDate("20250821");
        request.setMemo("Request Description");
        request.setIssuerSCAExemption("04");
        return request;
    }
}
