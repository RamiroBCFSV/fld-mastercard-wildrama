package com.mastercard.fld.fraud.constants;

/**
 * Constants class containing static final variables used throughout the FLD (Fraud Loss Database) API client.
 * This class provides centralized access to API type identifiers and other constant values.
 *
 * @author Mastercard
 * @version 1.0
 * @since 1.0
 */
public class Constants {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private Constants() {
        // Utility class - no instantiation allowed
    }

    /**
     * Constant identifier for the confirmed fraud API.
     * Used to distinguish between confirmed and suspected fraud API operations.
     */
    public static final String CONFIRMED_FRAUD_API = "confirmed";

    /**
     * Constant identifier for the suspected fraud API.
     * Used to distinguish between confirmed and suspected fraud API operations.
     */
    public static final String SUSPECTED_FRAUD_API = "suspected";
}
