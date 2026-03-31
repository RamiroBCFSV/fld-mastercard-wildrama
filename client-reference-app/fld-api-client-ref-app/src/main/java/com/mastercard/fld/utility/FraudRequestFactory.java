package com.mastercard.fld.utility;

import com.mastercard.fld.api.fld.suspected.model.SuspectedFraudStateChange;

/**
 * Factory class for creating fraud request objects with standardized configurations.
 * This utility class provides factory methods to create properly initialized fraud
 * request objects with common parameters, reducing code duplication and ensuring
 * consistent request structure across the application.
 *
 * <p>The factory pattern is used to encapsulate the creation logic and provide
 * a clean interface for generating request objects with various parameter combinations.
 * This approach helps maintain consistency and reduces the likelihood of errors
 * when creating complex request objects.
 *
 * <p>Example usage:
 * <pre>
 * SuspectedFraudStateChange request = FraudRequestFactory.createBaseRequest(
 *     "123456789",
 *     "ref-id-123",
 *     "2025-01-01T12:00:00Z",
 *     "2742",
 *     "UPDATE",
 *     "provider123",
 *     "Fraud state change memo"
 * );
 * </pre>
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 * @see SuspectedFraudStateChange
 */
public class FraudRequestFactory {

    /**
     * Creates a base SuspectedFraudStateChange request object with the provided parameters.
     * This factory method initializes a new request object with all the essential fields
     * required for suspected fraud state change operations.
     *
     * @param auditControlNumber the audit control number for tracking and auditing purposes
     * @param refId the reference ID that uniquely identifies the fraud case
     * @param timestamp the timestamp indicating when the state change occurred (ISO 8601 format)
     * @param icaNumber the Interbank Card Association number identifying the issuer
     * @param operationType the type of operation being performed (e.g., "UPDATE", "DELETE")
     * @param providerId the identifier of the provider making the state change request
     * @param memo a descriptive memo explaining the reason for the state change
     * @return a fully initialized SuspectedFraudStateChange object ready for API submission
     *
     * @see SuspectedFraudStateChange
     */
    public static SuspectedFraudStateChange createBaseRequest(String auditControlNumber, String refId, String timestamp,
                                                              String icaNumber, String operationType, String providerId, String memo) {
        SuspectedFraudStateChange request = new SuspectedFraudStateChange();
        request.setAuditControlNumber(auditControlNumber);
        request.setRefId(refId);
        request.setTimestamp(timestamp);
        request.setIcaNumber(icaNumber);
        request.setOperationType(operationType);
        request.setProviderId(providerId);
        request.setMemo(memo);
        return request;
    }

}
