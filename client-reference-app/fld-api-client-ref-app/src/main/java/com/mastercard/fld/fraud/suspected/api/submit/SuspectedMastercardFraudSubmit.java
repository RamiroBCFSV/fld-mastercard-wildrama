package com.mastercard.fld.fraud.suspected.api.submit;

import java.io.IOException;

import com.mastercard.developer.encryption.EncryptionException;
import com.mastercard.fld.api.fld.suspected.ApiException;
import com.mastercard.fld.api.fld.suspected.api.SuspectedFraudSubmissionApi;
import com.mastercard.fld.api.fld.suspected.model.Fraud;
import com.mastercard.fld.api.fld.suspected.model.SuspectedFraud;
import com.mastercard.fld.api.fld.suspected.model.TransactionIdentifier;
import com.mastercard.fld.fraud.constants.Constants;
import com.mastercard.fld.fraud.suspected.helper.RequestHelper;
import com.mastercard.fld.utility.ObjectUtility;

import okhttp3.Call;
import okhttp3.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Service class for submitting suspected Mastercard fraud reports to the FLD (Fraud Loss Database) API.
 * This class provides functionality to create and submit suspected fraud cases that require investigation
 * or confirmation before being moved to the confirmed fraud database.
 *
 * <p>The class handles the complete workflow of:
 * <ul>
 *   <li>Creating properly formatted suspected fraud requests</li>
 *   <li>Initializing encryption and authentication</li>
 *   <li>Submitting suspected fraud data to the API</li>
 *   <li>Processing and logging API responses</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * SuspectedMastercardFraudSubmit fraudSubmitter = new SuspectedMastercardFraudSubmit();
 * SuspectedFraud fraudRequest = fraudSubmitter.createRequest();
 * Fraud response = fraudSubmitter.submitMastercardFraud(fraudRequest);
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see SuspectedFraudSubmissionApi
 * @see SuspectedFraud
 * @see Fraud
 */
public class SuspectedMastercardFraudSubmit {

    /**
     * Logger instance for logging fraud submission operations and errors.
     */
    private static final Logger logger = LogManager.getLogger(SuspectedMastercardFraudSubmit.class);

    /**
     * Helper instance for handling API requests, authentication, and encryption.
     */
    private RequestHelper helper = new RequestHelper();

    /**
     * Main method demonstrating the usage of SuspectedMastercardFraudSubmit class.
     * Creates a sample suspected fraud submission request and processes the response.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        SuspectedMastercardFraudSubmit call = new SuspectedMastercardFraudSubmit();
        ObjectUtility.printJavaObjectOnColsole(call.submitMastercardFraud(call.createRequest()));
    }

    /**
     * Submits a suspected Mastercard fraud report to the suspected fraud API.
     * This method handles the complete submission process including encryption setup,
     * API authentication, request submission, and response processing.
     *
     * @param request the SuspectedFraud object containing all suspected fraud details to be submitted
     * @return a Fraud object representing the API response, or null if submission fails
     * @throws RuntimeException if there are issues with encryption, API communication, or I/O operations
     *
     * @see SuspectedFraud
     * @see Fraud
     * @see SuspectedFraudSubmissionApi#submitSuspectedFraudCall(SuspectedFraud, okhttp3.Callback)
     */
    public Fraud submitMastercardFraud(SuspectedFraud request) {

        SuspectedFraudSubmissionApi fraudApi = null;
        try {
            helper.initiateEncryptClient();
            fraudApi = new SuspectedFraudSubmissionApi(helper.getClient());
            return ObjectUtility.returnResponseAndPrintOnColsole(Constants.SUSPECTED_FRAUD_API,
                fraudApi.getApiClient().getBasePath() + "/mastercard-frauds", "post",
                helper.apiCall(fraudApi.submitSuspectedFraudCall(request, helper.getCallback())), Fraud.class);
        } catch (ApiException | IOException | EncryptionException exception) {
            logger.error(exception);
            return null;
        }
    }

    /**
     * Executes a suspected Mastercard fraud update API call.
     * This method is a utility for executing HTTP calls and returning the response.
     *
     * @param call the HTTP call to be executed
     * @return the HTTP response from the API call
     * @throws IOException if there's an error executing the HTTP call
     */
    public Response updateMastercardFraudCall(Call call) throws IOException {

        return call.execute();
    }

    /**
     * Creates a sample SuspectedFraud request object with predefined test data.
     * This method demonstrates how to properly construct a suspected fraud submission
     * with all required fields and transaction identifiers.
     *
     * <p>The created request includes:
     * <ul>
     *   <li>Reference ID and timestamp</li>
     *   <li>ICA number and provider ID</li>
     *   <li>Card and transaction details</li>
     *   <li>Fraud type and posting information</li>
     *   <li>Cardholder and security indicators</li>
     *   <li>Transaction identifiers (ARN and BRN)</li>
     * </ul>
     *
     * @return a fully populated SuspectedFraud object ready for submission
     *
     * @see SuspectedFraud
     * @see TransactionIdentifier
     */
    public SuspectedFraud createRequest() {

        SuspectedFraud request = new SuspectedFraud();
        request.setRefId("ecb1d817-fond-4286-87nd-80b19702vdo7");
        request.setTimestamp("2025-11-07T14:12:37");
        request.setIcaNumber("5313");
        request.setProviderId("20");
        request.setCardNumber("5411050000000000078");
        request.setTransactionAmount("1205");
        request.setTransactionDate("20251107");
        request.setFraudPostedDate("20251107");
        request.setFraudTypeCode("08");
        request.setAccountDeviceType("1");
        request.setCardholderReportedDate("20251107");
        request.setCardInPossession("Y");
        request.setMemo("Request Description");
        TransactionIdentifier arn = new TransactionIdentifier();
        arn.setAcqRefNum("15500130112911009001155");
        arn.setBanknetRefNum("756QR7");
        request.setTransactionIdentifiers(arn);
        return request;

    }
}
