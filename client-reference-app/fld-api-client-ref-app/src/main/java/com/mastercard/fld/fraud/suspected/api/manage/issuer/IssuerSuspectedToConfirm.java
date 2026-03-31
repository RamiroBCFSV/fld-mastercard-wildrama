package com.mastercard.fld.fraud.suspected.api.manage.issuer;

import java.io.IOException;

import com.mastercard.developer.encryption.EncryptionException;
import com.mastercard.fld.api.fld.suspected.model.TransactionIdentifier;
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

public class IssuerSuspectedToConfirm {
    private static final Logger logger = LogManager.getLogger(IssuerSuspectedToConfirm.class);
    private RequestHelper helper = new RequestHelper();

    public static void main(String[] args) {

        IssuerSuspectedToConfirm call = new IssuerSuspectedToConfirm();
        ObjectUtility.printJavaObjectOnColsole(call.confirmFraud(call.createRequest()));
    }

    public SuspectedFraudStateChange createRequest() {

        SuspectedFraudStateChange request = FraudRequestFactory.createBaseRequest(
                "582962241143809",
                "enmkd953-mbbd-52y6-17wd-69b1979ccdd6",
                "2025-11-07T20:34:37",
                "9943",
                "CONFIRM_FRAUD",
                "10",
                "Request Description"
        );
        request.setFraudPostedDate("20251107");
        request.setFraudTypeCode("04");
        request.setFraudSubTypeCode("K");
        request.setAccountDeviceType("1");
        request.setCardholderReportedDate("20251107");
        request.setAuthResponseCode("40");
        request.setAvsResponseCode("U");

        TransactionIdentifier ser = new TransactionIdentifier();
        ser.setAcqRefNum("15500130112911009001155");
        ser.setBanknetRefNum("746QR7");
        request.setTransactionIdentifiers(ser);
        return request;
    }

    public Fraud confirmFraud(SuspectedFraudStateChange request) {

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
}
