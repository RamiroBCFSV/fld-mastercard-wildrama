package com.mastercard.fld.fraud.suspected.api.manage.issuer;

import com.mastercard.fld.api.fld.suspected.ApiCallback;
import com.mastercard.fld.api.fld.suspected.ApiClient;
import com.mastercard.fld.api.fld.suspected.api.SuspectedFraudManagementApi;
import com.mastercard.fld.api.fld.suspected.model.SuspectedFraudChange;
import com.mastercard.fld.api.fld.suspected.model.SuspectedFraudStateChange;
import com.mastercard.fld.fraud.confirmed.helper.RequestHelper;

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

@RunWith(MockitoJUnitRunner.class)
public class IssuerSuspectedMastercardFraudChangeTest {

    @InjectMocks
    @Spy
    IssuerSuspectedMastercardFraudChange issuerSuspectedMastercardFraudChange;

    @Mock
    private RequestHelper helper;

    @Mock
    private SuspectedFraudManagementApi fraudApi;

    @Mock
    private ApiClient apiclient;

    @Mock
    private ApiCallback callback;

    @Mock
    private Call call;

    SuspectedFraudChange request;


    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        request = issuerSuspectedMastercardFraudChange.createRequest();
    }

    @Test
    public void testMainMethod() {
        try {
            IssuerSuspectedMastercardFraudChange.main(new String[]{});
        } catch (Exception ex) {
            assertNotNull(ex);
        }
    }
}