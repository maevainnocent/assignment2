package org.howard.edu.lsp.finalexam.question1;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the refactored {@link PaymentProcessor}.
 */
public class PaymentProcessorTest {

    private PaymentProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new PaymentProcessor();
    }

    /**
     * Verifies that a Credit Card payment of $100.0
     * returns the expected payment message.
     */
    @Test
    void testCreditCardPayment() {
        processor.setPaymentType("CREDIT");
        assertEquals("Credit Card payment: $100.0", processor.processPayment(100.0));
    }

    /**
     * Verifies that a PayPal payment of $50.5
     * returns the expected payment message.
     */
    @Test
    void testPayPalPayment() {
        processor.setPaymentType("PAYPAL");
        assertEquals("PayPal payment: $50.5", processor.processPayment(50.5));
    }

    /**
     * Verifies that a Bank Transfer payment of $250.0
     * returns the expected payment message.
     */
    @Test
    void testBankTransferPayment() {
        processor.setPaymentType("BANK");
        assertEquals("Bank Transfer payment: $250.0", processor.processPayment(250.0));
    }

    /**
     * Verifies that the same PaymentProcessor instance
     * can switch from Credit Card to PayPal and then
     * to Bank Transfer at runtime.
     * Process a payment of $100.0 using each payment
     * type and verify all three results.
     */
    @Test
    void testSwitchingPaymentTypes() {
        processor.setPaymentType("CREDIT");
        String credit = processor.processPayment(100.0);
        processor.setPaymentType("PAYPAL");
        String payPal = processor.processPayment(100.0);
        processor.setPaymentType("BANK");
        String bank = processor.processPayment(100.0);

        assertEquals("Credit Card payment: $100.0", credit);
        assertEquals("PayPal payment: $100.0", payPal);
        assertEquals("Bank Transfer payment: $100.0", bank);
    }

    /**
     * Verifies that a previously selected payment type
     * can be selected again. Using the same instance,
     * process a $200.0 Credit Card payment, switch to PayPal,
     * process another $200.0 payment, then switch back to
     * Credit Card and process a third payment. Verify all three results.
     */
    @Test
    void testSwitchBackToOriginalPaymentType() {
        processor.setPaymentType("CREDIT");
        String first = processor.processPayment(200.0);
        processor.setPaymentType("PAYPAL");
        String second = processor.processPayment(200.0);
        processor.setPaymentType("CREDIT");
        String third = processor.processPayment(200.0);

        assertEquals("Credit Card payment: $200.0", first);
        assertEquals("PayPal payment: $200.0", second);
        assertEquals("Credit Card payment: $200.0", third);
    }

    /**
     * Verifies that the original behavior is preserved
     * for zero and negative payment amounts.
     * Process a $0.0 Credit Card payment and a
     * $-10.0 PayPal payment. Verify both results.
     */
    @Test
    void testZeroAndNegativeAmounts() {
        processor.setPaymentType("CREDIT");
        assertEquals("Credit Card payment: $0.0", processor.processPayment(0.0));
        processor.setPaymentType("PAYPAL");
        assertEquals("PayPal payment: $-10.0", processor.processPayment(-10.0));
    }

    /**
     * Verifies that payment type names are case-insensitive.
     * Select "credit" and process a $100.0 payment.
     * Verify the expected Credit Card payment message.
     */
    @Test
    void testCaseInsensitivePaymentType() {
        processor.setPaymentType("credit");
        assertEquals("Credit Card payment: $100.0", processor.processPayment(100.0));
    }

    /**
     * Verifies that selecting an unsupported payment
     * type throws IllegalArgumentException with the
     * required exception message.
     */
    @Test
    void testUnsupportedPaymentType() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> processor.setPaymentType("BITCOIN"));
        assertEquals("Unsupported payment type", ex.getMessage());
    }

    /**
     * Verifies that attempting to process a payment
     * before selecting a payment type throws IllegalStateException.
     */
    @Test
    void testPaymentWithoutSelectingType() {
        assertThrows(IllegalStateException.class, () -> processor.processPayment(100.0));
    }

}
