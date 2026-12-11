package com.wiremit.transfers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SensitiveDataCryptoTest {
    private static final String KEY = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";

    @Test
    void encryptsWithUniqueCiphertextAndDecryptsToOriginalValue() {
        SensitiveDataCrypto crypto = new SensitiveDataCrypto(KEY);
        String plaintext = "Recipient Name";

        String first = crypto.encrypt(plaintext);
        String second = crypto.encrypt(plaintext);

        assertTrue(first.startsWith("enc:v1:"));
        assertNotEquals(plaintext, first);
        assertNotEquals(first, second);
        assertEquals(plaintext, crypto.decrypt(first));
        assertEquals(first, crypto.encrypt(first));
    }

    @Test
    void destinationReferenceHashIsStableButKeyed() {
        SensitiveDataCrypto crypto = new SensitiveDataCrypto(KEY);
        SensitiveDataCrypto otherKey = new SensitiveDataCrypto(
                "AQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQE=");

        assertEquals(crypto.destinationRefHash("destination-1"),
                crypto.destinationRefHash("destination-1"));
        assertNotEquals(crypto.destinationRefHash("destination-1"),
                otherKey.destinationRefHash("destination-1"));
    }

    @Test
    void refusesInvalidKeyAndCiphertext() {
        assertThrows(IllegalArgumentException.class,
                () -> new SensitiveDataCrypto("not-base64"));
        assertThrows(IllegalArgumentException.class,
                () -> new SensitiveDataCrypto("AQID"));
        assertThrows(IllegalStateException.class,
                () -> new SensitiveDataCrypto(KEY).decrypt("enc:v1:invalid"));
    }
}
