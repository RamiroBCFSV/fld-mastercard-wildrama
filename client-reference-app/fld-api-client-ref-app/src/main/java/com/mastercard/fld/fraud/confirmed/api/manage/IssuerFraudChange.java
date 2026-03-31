package com.mastercard.fld.fraud.confirmed.api.manage;

import java.io.IOException;

import com.mastercard.developer.encryption.EncryptionException;
import com.mastercard.fld.api.fld.confirmed.ApiException;
import com.mastercard.fld.api.fld.confirmed.api.ConfirmedFraudManagementApi;
import com.mastercard.fld.api.fld.confirmed.model.Fraud;
import com.mastercard.fld.api.fld.confirmed.model.UpdatedIssuerFraud;
import com.mastercard.fld.fraud.confirmed.helper.RequestHelper;
import com.mastercard.fld.fraud.constants.Constants;
import com.mastercard.fld.utility.ObjectUtility;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Service class for updating existing issuer fraud cases in the FLD (Fraud Loss Database) API.
 * This class provides functionality to modify confirmed fraud cases reported by card issuers
 * through the confirmed fraud management API.
 *
 * <p>The class handles the complete workflow of:
 * <ul>
 *   <li>Creating properly formatted issuer fraud update requests</li>
 *   <li>Initializing encrypted API client for secure data transmission</li>
 *   <li>Submitting fraud modification data to the API</li>
 *   <li>Processing and logging API responses</li>
 * </ul>
 *
 * <p>Issuer fraud updates are typically performed when:
 * <ul>
 *   <li>Additional fraud investigation details become available</li>
 *   <li>Merchant information or transaction details need correction</li>
 *   <li>Fraud type classifications require updates</li>
 *   <li>Acquirer or merchant location data needs modification</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * IssuerFraudChange fraudUpdater = new IssuerFraudChange();
 * UpdatedIssuerFraud updateRequest = fraudUpdater.createChangeRequest("337338121801728", "2742");
 * Fraud response = fraudUpdater.submitIssuerFraudChange(updateRequest);
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see ConfirmedFraudManagementApi
 * @see UpdatedIssuerFraud
 * @see Fraud
 */
public class IssuerFraudChange {

    /**
     * Logger instance for logging issuer fraud update operations and errors.
     */
    private static final Logger logger = LogManager.getLogger(IssuerFraudChange.class);

    /**
     * Helper instance for handling API requests, authentication, and encryption.
     */
    private RequestHelper helper = new RequestHelper();

    /**
     * Main method demonstrating the usage of IssuerFraudChange class.
     * Executes a sample issuer fraud update request and processes the response.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        runChangeRequest();
    }

    /**
     * Static helper method to demonstrate issuer fraud change functionality.
     * This method creates an instance of IssuerFraudChange and executes a sample update
     * with predefined test parameters.
     */
    static void runChangeRequest() {
        IssuerFraudChange issuerFraudChange = new IssuerFraudChange();
        ObjectUtility.printJavaObjectOnColsole(
                issuerFraudChange.submitIssuerFraudChange(issuerFraudChange.createChangeRequest("337338121801728", "2742")));
    }

    /**
     * Submits an updated issuer fraud case to the confirmed fraud management API.
     * This method handles the complete update process including encryption setup,
     * API authentication, request submission, and response processing.
     *
     * @param changeIssuer the UpdatedIssuerFraud object containing all updated fraud details
     * @return a Fraud object representing the API response after the update, or null if update fails
     * @throws RuntimeException if there are issues with encryption, API communication, or I/O operations
     *
     * @see UpdatedIssuerFraud
     * @see Fraud
     * @see ConfirmedFraudManagementApi#updateIssuerFraudCall(UpdatedIssuerFraud, okhttp3.Callback)
     */
    public Fraud submitIssuerFraudChange(UpdatedIssuerFraud changeIssuer) {

        try {
            helper.initiateEncryptClient();
            ConfirmedFraudManagementApi manageApi = new ConfirmedFraudManagementApi(helper.getClient());
            return ObjectUtility.returnResponseAndPrintOnColsole(Constants.CONFIRMED_FRAUD_API,
                manageApi.getApiClient().getBasePath() + "/issuer-frauds", "put",
                helper.apiCall(manageApi.updateIssuerFraudCall(changeIssuer, helper.getCallback())), Fraud.class);
        } catch (ApiException | EncryptionException | IOException exception) {
            logger.error(exception);
            return null;
        }
    }

    /**
     * Creates a sample UpdatedIssuerFraud request object with the provided audit control number and ICA.
     * This method demonstrates how to properly construct an issuer fraud update request
     * with essential fields and updated fraud information.
     *
     * <p>The created request includes:
     * <ul>
     *   <li>ICA number and acquirer ID for identification</li>
     *   <li>Reference ID and timestamp for the update operation</li>
     *   <li>Audit control number for tracking the existing fraud case</li>
     *   <li>Updated fraud type code and merchant information</li>
     *   <li>Descriptive memo explaining the changes made</li>
     * </ul>
     *
     * @param acn the audit control number identifying the existing fraud case
     * @param ica the Interbank Card Association number identifying the issuer
     * @return a fully populated UpdatedIssuerFraud object ready for submission
     *
     * @see UpdatedIssuerFraud
     */
    public UpdatedIssuerFraud createChangeRequest(String acn, String ica) {

        UpdatedIssuerFraud request = new UpdatedIssuerFraud();
        request.setIcaNumber(ica);
        request.setRefId("khbib943-eakd-42y6-87wd-69i19514vjg2");
        request.setTimestamp("2025-08-21T08:46:28-05:00");
        request.setAcquirerId("2742");
        request.setAuditControlNumber(acn);
        request.setFraudTypeCode("01");
        request.setMerchantCity("city1");
        request.setMemo("Memo for FDC");
        return request;
    }
}
