package com.wiremit.transfers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TransferFeeCalculatorTest {
    private final TransferFeeCalculator calculator = new TransferFeeCalculator();

    @Test
    void calculatesExpectedFeesForSpecifiedAmounts() {
        assertFee("10.00", "2.00");
        assertFee("50.00", "2.00");
        assertFee("66.67", "2.00");
        assertFee("100.00", "3.00");
        assertFee("1000.00", "30.00");
    }

    @Test
    void roundsPercentageFeeToNearestCentUsingHalfUp() {
        assertFee("83.33", "2.50");
        assertFee("83.50", "2.51");
    }

    @Test
    void rejectsNullOrNegativeAmounts() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateFee(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateFee(new BigDecimal("-0.01")));
    }

    private void assertFee(String amount, String expectedFee) {
        assertEquals(
                new BigDecimal(expectedFee),
                calculator.calculateFee(new BigDecimal(amount)));
    }
}
