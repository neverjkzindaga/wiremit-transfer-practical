package com.wiremit.transfer.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Calculates the transfer fee in USD using the rule from the practical. */
@Service
public class TransferFeeCalculator {

    private static final BigDecimal MINIMUM_AMOUNT = new BigDecimal("10.00");
    private static final BigDecimal MAXIMUM_AMOUNT = new BigDecimal("1000.00");
    private static final BigDecimal FEE_RATE = new BigDecimal("0.03");
    private static final BigDecimal MINIMUM_FEE = new BigDecimal("2.00");

    /** Applies the three-percent fee with a USD 2 minimum and cent rounding. */
    public BigDecimal calculateFee(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Transfer amount is required.");
        }

        if (amount.compareTo(MINIMUM_AMOUNT) < 0 || amount.compareTo(MAXIMUM_AMOUNT) > 0) {
            throw new IllegalArgumentException("Transfer amount must be between USD 10.00 and USD 1,000.00.");
        }

        // Round the percentage fee to cents before comparing it with the minimum fee.
        BigDecimal percentageFee = amount.multiply(FEE_RATE).setScale(2, RoundingMode.HALF_UP);
        return percentageFee.max(MINIMUM_FEE);
    }
}
