package com.fiserv.fld;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OAuth1SignerTest {

    @Test
    void percentEncode_shouldEncodeOAuthReservedChars() {
        assertEquals("A%20B%2B~", OAuth1Signer.percentEncode("A B+~"));
    }
}

