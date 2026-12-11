package com.wiremit.transfer.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferFeeCalculatorTest {

    private final TransferFeeCalculator calculator = new TransferFeeCalculator();

    /** Compares the fee result with the practical's expected examples. */
    @ParameterizedTest
    @CsvSource({
            "10.00, 2.00",
            "50.00, 2.00",
            "66.67, 2.00",
            "100.00, 3.00",
            "1000.00, 30.00"
    })
    void calculatesTheExpectedFee(String amount, String expectedFee) {
        BigDecimal fee = calculator.calculateFee(new BigDecimal(amount));

        assertEquals(new BigDecimal(expectedFee), fee);
    }

    /** Verifies the minimum amount is enforced. */
    @Test
    void rejectsAmountsBelowTheAllowedMinimum() {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateFee(new BigDecimal("9.99"))
        );

        assertEquals("Transfer amount must be between USD 10.00 and USD 1,000.00.", error.getMessage());
    }

    /** Verifies the maximum amount is enforced. */
    @Test
    void rejectsAmountsAboveTheAllowedMaximum() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateFee(new BigDecimal("1000.01")));
    }

    /** Verifies callers cannot calculate a fee without an amount. */
    @Test
    void rejectsAMissingAmount() {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateFee(null)
        );

        assertEquals("Transfer amount is required.", error.getMessage());
    }
}
