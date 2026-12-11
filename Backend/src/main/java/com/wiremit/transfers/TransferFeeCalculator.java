package com.wiremit.transfers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class TransferFeeCalculator {
    private static final BigDecimal MINIMUM_FEE = new BigDecimal("2.00");
    private static final BigDecimal FEE_RATE = new BigDecimal("0.03");

    public BigDecimal calculateFee(BigDecimal amountUsd) {
        if (amountUsd == null) {
            throw new IllegalArgumentException("Transfer amount must not be null");
        }
        if (amountUsd.signum() < 0) {
            throw new IllegalArgumentException("Transfer amount must not be negative");
        }

        BigDecimal percentageFee = amountUsd.multiply(FEE_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        return percentageFee.max(MINIMUM_FEE);
    }
}
