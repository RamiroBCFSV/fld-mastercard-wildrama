package com.mastercard.fld.fraud.confirmed.api.submit;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.mastercard.developer.encryption.EncryptionException;
import com.mastercard.fld.api.fld.confirmed.ApiException;
import com.mastercard.fld.api.fld.confirmed.api.ConfirmedFraudSubmissionApi;
import com.mastercard.fld.api.fld.confirmed.model.*;
import com.mastercard.fld.fraud.confirmed.helper.RequestHelper;
import com.mastercard.fld.fraud.constants.Constants;
import com.mastercard.fld.utility.ObjectUtility;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Service class for submitting issuer fraud reports to the Mastercard FLD (Fraud Loss Database) API.
 * This class provides functionality to create and submit confirmed fraud cases reported by card issuers.
 *
 * <p>The class handles the complete workflow of:
 * <ul>
 *   <li>Creating properly formatted issuer fraud requests</li>
 *   <li>Initializing encryption and authentication</li>
 *   <li>Submitting fraud data to the confirmed fraud API</li>
 *   <li>Processing and logging API responses</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>
 * IssuerFraudSubmit fraudSubmitter = new IssuerFraudSubmit();
 * IssuerFraud fraudRequest = fraudSubmitter.createRequest();
 * Fraud response = fraudSubmitter.submitIssuerFraud(fraudRequest);
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see ConfirmedFraudSubmissionApi
 * @see IssuerFraud
 * @see Fraud
 */
public class IssuerFraudSubmit {

    /**
     * Logger instance for logging fraud submission operations and errors.
     */
    private static final Logger logger = LogManager.getLogger(IssuerFraudSubmit.class);

    /**
     * Helper instance for handling API requests, authentication, and encryption.
     */
    private RequestHelper helper = new RequestHelper();

    /**
     * Main method demonstrating the usage of IssuerFraudSubmit class.
     * Creates a sample fraud submission request and processes the response.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        IssuerFraudSubmit call = new IssuerFraudSubmit();
        ObjectUtility.printJavaObjectOnColsole(call.submitIssuerFraud(call.createRequest()));
    }

    /**
     * Submits an issuer fraud report to the confirmed fraud API.
     * This method handles the complete submission process including encryption setup,
     * API authentication, request submission, and response processing.
     *
     * @param additionIssuer the IssuerFraud object containing all fraud details to be submitted
     * @return a Fraud object representing the API response, or null if submission fails
     * @throws RuntimeException if there are issues with encryption, API communication, or I/O operations
     *
     * @see IssuerFraud
     * @see Fraud
     * @see ConfirmedFraudSubmissionApi#submitIssuerFraudCall(IssuerFraud, okhttp3.Callback)
     */
    public Fraud submitIssuerFraud(IssuerFraud additionIssuer) {

        try {
            helper.initiateEncryptClient();
            ConfirmedFraudSubmissionApi submissionApi = new ConfirmedFraudSubmissionApi(helper.getClient());
            return ObjectUtility.returnResponseAndPrintOnColsole(Constants.CONFIRMED_FRAUD_API,
                submissionApi.getApiClient().getBasePath() + "/issuer-frauds", "post",
                helper.apiCall(submissionApi.submitIssuerFraudCall(additionIssuer, helper.getCallback())), Fraud.class);
        } catch (ApiException | EncryptionException | IOException exception) {
            logger.error(exception);
            return null;
        }
    }

    /**
     * Creates a sample IssuerFraud request object with predefined test data.
     * This method demonstrates how to properly construct an issuer fraud submission
     * with all required fields and transaction identifiers.
     *
     * <p>The created request includes:
     * <ul>
     *   <li>Reference ID and timestamp</li>
     *   <li>ICA number and acquirer ID</li>
     *   <li>Card and transaction details</li>
     *   <li>Fraud type and subtype codes</li>
     *   <li>Merchant information</li>
     *   <li>Terminal and transaction indicators</li>
     *   <li>Transaction identifiers (ARN and BRN)</li>
     * </ul>
     *
     * @return a fully populated IssuerFraud object ready for submission
     *
     * @see IssuerFraud
     * @see TransactionIdentifier
     * @see CfcIndicator
     */
    public IssuerFraud createRequest() {

        IssuerFraud request = new IssuerFraud();
        String requestDateField = "20250212";
        request.setRefId("985kxk9a-5o2t-bt8a-cta9-eqw7fvref87r");
        request.setTimestamp("2025-09-14T20:34:37-06:00");
        request.setIcaNumber("2742");
        request.setAcquirerId("5313");
 
        List<TransactionIdentifier> transactionIdentofoers = new ArrayList<>();
        request.setCardNumber("5411050011111111100");
        request.setFraudTypeCode("00");
        request.setFraudSubTypeCode("K");
        request.setCardProductCode("MCC");
        request.setTransactionDate("20250117");
        request.setFraudPostedDate(requestDateField);
        request.setSettlementDate(requestDateField);
        request.setCardholderReportedDate(requestDateField);
        request.setTransactionAmount("2300");
        request.setTransactionCurrencyCode("840");
        request.setBillingAmount("2100");
        request.setBillingCurrencyCode("840");
        request.setMerchantName("Webuto Infotech");
        request.setMerchantCity("New York");
        request.setMerchantId("TEST DE42");
        request.setMerchantCategoryCode("6012");
        request.setMerchantStateProvinceCode("CA ");
        request.setMerchantCountryCode("USA");
        request.setMerchantPostalCode("78786 ");
        request.setTerminalAttendanceIndicator("0");
        request.setTerminalId("T1234567");
        request.setTerminalCapabilityIndicator("0");
        request.setTerminalOperatingEnvironment("1");
        request.setAccountDeviceType("1");
        request.setCardholderPresenceIndicator("4");
        request.setCardPresenceIndicator("1");
        request.setCardInPossession("Y");
        request.setCvcInvalidIndicator("*");
        request.setCatLevelIndicator("9");
        request.setElectronicCommerceIndicator("21");
        request.setPosEntryMode("09");
        request.setAvsResponseCode("U");
        request.setAuthResponseCode("00");
        request.setSecureCode("2");
        request.setAcquirerRoutingTransitNumber("1111111111");
        request.setIssuerRoutingTransitNumber("1111111111");
        request.setMemo("Fraud Addition");
        request.setIssuerSCAExemption("04");
        request.setTransactionIndicator("M101");
        TransactionIdentifier arn = new TransactionIdentifier();
        arn.setCfcKey(CfcIndicator.ARN);
        arn.setCfcValue("01111111007000000011327");
        transactionIdentofoers.add(arn);
        TransactionIdentifier brn = new TransactionIdentifier();
        brn.setCfcKey(CfcIndicator.BRN);
        brn.setCfcValue("756QR7");
        transactionIdentofoers.add(brn);
        request.setTransactionIdentifiers(transactionIdentofoers);
        return request;
         }
      
}
