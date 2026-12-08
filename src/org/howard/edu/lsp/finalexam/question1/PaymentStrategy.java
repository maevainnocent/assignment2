package org.howard.edu.lsp.finalexam.question1;

/**
 * Strategy interface for processing a tuition payment.
 * Each payment method (Credit Card, PayPal, Bank Transfer, ...) is a
 * separate implementation of this interface, so new payment methods can
 * be added without changing existing ones or the {@link PaymentProcessor}.
 */
public interface PaymentStrategy {

    /**
     * Processes a payment of the given amount.
     *
     * @param amount the payment amount (no validation is performed)
     * @return a message describing the processed payment
     */
    String pay(double amount);
}
