package com.mastercard.fld.fraud.confirmed.api.submit;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.mastercard.developer.encryption.EncryptionException;
import com.mastercard.fld.api.fld.confirmed.ApiException;
import com.mastercard.fld.api.fld.confirmed.api.ConfirmedFraudSubmissionApi;
import com.mastercard.fld.api.fld.confirmed.model.CfcIndicator;
import com.mastercard.fld.api.fld.confirmed.model.Fraud;
import com.mastercard.fld.api.fld.confirmed.model.MastercardFraud;
import com.mastercard.fld.api.fld.confirmed.model.TransactionIdentifier;
import com.mastercard.fld.fraud.confirmed.helper.RequestHelper;
import com.mastercard.fld.fraud.constants.Constants;
import com.mastercard.fld.utility.ObjectUtility;

import okhttp3.Call;
import okhttp3.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Service class for submitting Mastercard fraud reports to the FLD (Fraud Loss Database) API.
 * This class provides functionality to create and submit confirmed fraud cases reported by Mastercard.
 *
 * <p>The class handles the complete workflow of:
 * <ul>
 *   <li>Creating properly formatted Mastercard fraud requests</li>
 *   <li>Initializing encryption and authentication</li>
 *   <li>Submitting fraud data to the confirmed fraud API</li>
 *   <li>Processing and logging API responses</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * MastercardFraudSubmit fraudSubmitter = new MastercardFraudSubmit();
 * MastercardFraud fraudRequest = fraudSubmitter.createRequest();
 * Fraud response = fraudSubmitter.submitMastercardFraud(fraudRequest);
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see ConfirmedFraudSubmissionApi
 * @see MastercardFraud
 * @see Fraud
 */
public class MastercardFraudSubmit {

    /**
     * Logger instance for logging fraud submission operations and errors.
     */
    private static final Logger logger = LogManager.getLogger(MastercardFraudSubmit.class);

    /**
     * Default date constant used for various date fields in test requests.
     */
    private static final String DEFAULT_DATE = "20240305";

    /**
     * Helper instance for handling API requests, authentication, and encryption.
     */
    private RequestHelper helper = new RequestHelper();

    /**
     * Main method demonstrating the usage of MastercardFraudSubmit class.
     * Creates a sample fraud submission request and processes the response.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        MastercardFraudSubmit call = new MastercardFraudSubmit();
        ObjectUtility.printJavaObjectOnColsole(call.submitMastercardFraud(call.createRequest()));
    }

    /**
     * Submits a Mastercard fraud report to the confirmed fraud API.
     * This method handles the complete submission process including encryption setup,
     * API authentication, request submission, and response processing.
     *
     * @param request the MastercardFraud object containing all fraud details to be submitted
     * @return a Fraud object representing the API response, or null if submission fails
     * @throws RuntimeException if there are issues with encryption, API communication, or I/O operations
     *
     * @see MastercardFraud
     * @see Fraud
     * @see ConfirmedFraudSubmissionApi#submitMastercardFraudCall(MastercardFraud, okhttp3.Callback)
     */
    public Fraud submitMastercardFraud(MastercardFraud request) {

        try {
            helper.initiateEncryptClient();
            ConfirmedFraudSubmissionApi fraudApi = new ConfirmedFraudSubmissionApi(helper.getClient());
            return ObjectUtility.returnResponseAndPrintOnColsole(Constants.CONFIRMED_FRAUD_API,
                fraudApi.getApiClient().getBasePath() + "/mastercard-frauds", "post",
                helper.apiCall(fraudApi.submitMastercardFraudCall(request, helper.getCallback())), Fraud.class);
        } catch (ApiException | IOException | EncryptionException exception) {
            logger.error(exception);
            return null;
        }
    }

    /**
     * Executes a Mastercard fraud update API call.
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
     * Creates a sample MastercardFraud request object with predefined test data.
     * This method demonstrates how to properly construct a Mastercard fraud submission
     * with all required fields and transaction identifiers.
     *
     * <p>The created request includes:
     * <ul>
     *   <li>Reference ID and timestamp</li>
     *   <li>ICA number and provider ID</li>
     *   <li>Card and transaction details</li>
     *   <li>Fraud type and subtype codes</li>
     *   <li>Authentication and security indicators</li>
     *   <li>Transaction identifiers (ARN and BRN)</li>
     * </ul>
     *
     * @return a fully populated MastercardFraud object ready for submission
     *
     * @see MastercardFraud
     * @see TransactionIdentifier
     * @see CfcIndicator
     */
    public MastercardFraud createRequest() {

        MastercardFraud request = new MastercardFraud();
        request.setRefId("wkd2d1a6-5pblo-16l6-uvwd-00m1p0g9dc5");
        request.setTimestamp("2025-08-21T20:34:37-06:00");
        request.setIcaNumber("2742");
        request.setProviderId("10");
        request.setCardNumber("5411050011111111100");
        request.setTransactionAmount("2100");
        request.setTransactionDate(DEFAULT_DATE);
        request.setFraudPostedDate(DEFAULT_DATE);
        request.setFraudTypeCode("04");
        request.setFraudSubTypeCode("K");
        request.setAccountDeviceType("1");
        request.setCardholderReportedDate(DEFAULT_DATE);
        request.setCardInPossession("Y");
        request.setAvsResponseCode("U");
        request.setAuthResponseCode("00");
        request.setMemo("Request Description");
        List<TransactionIdentifier> transactionIdentofoers = new ArrayList<>();
        //ARN ID
        TransactionIdentifier ser = new TransactionIdentifier();
        ser.setCfcKey(CfcIndicator.ARN);
        ser.setCfcValue("01111111007000000033297");
        transactionIdentofoers.add(ser);
        //BRN ID
        TransactionIdentifier trc = new TransactionIdentifier();
        trc.setCfcKey(CfcIndicator.BRN);
        trc.setCfcValue("756QR7");
        transactionIdentofoers.add(trc);

        request.setTransactionIdentifiers(transactionIdentofoers);
        request.setIssuerSCAExemption("06");
        return request;
    }
}
