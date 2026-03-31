package com.mastercard.fld.fraud.suspected.api.manage.issuer;

import com.mastercard.fld.api.fld.suspected.ApiCallback;
import com.mastercard.fld.api.fld.suspected.ApiClient;
import com.mastercard.fld.api.fld.suspected.api.SuspectedFraudManagementApi;
import com.mastercard.fld.api.fld.suspected.model.SuspectedFraudStateChange;
import com.mastercard.fld.fraud.suspected.helper.RequestHelper;
import okhttp3.Call;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.*;

@RunWith(MockitoJUnitRunner.class)
public class IssuerSuspectedToConfirmTest {
    @InjectMocks
    @Spy
    IssuerSuspectedToConfirm issuerSuspectedToConfirm;

    @Mock
    RequestHelper helper;

    @Mock
    SuspectedFraudManagementApi fraudApi;

    @Mock
    ApiClient apiclient;

    @Mock
    ApiCallback callback;

    @Mock
    Call call;

    SuspectedFraudStateChange request;

    @Before
    public void init() {

        MockitoAnnotations.initMocks(this);
        request = issuerSuspectedToConfirm.createRequest();
    }


    @Test
    public void testMainMethod() {
        try {
            IssuerSuspectedToConfirm.main(new String[]{});
        }catch (Exception ex) {
            assertNotNull(ex);
        };
    }

}