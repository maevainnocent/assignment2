package org.howard.edu.lsp.finalexam.question1;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Context class of the Strategy pattern. Processes tuition payments by
 * delegating to the currently selected {@link PaymentStrategy}.
 * <p>
 * The payment strategy can be changed at runtime on the same instance by
 * calling {@link #setPaymentType(String)}. {@link #processPayment(double)}
 * contains no payment-type conditional logic; it simply delegates to the
 * selected strategy.
 */
public class PaymentProcessor {

    /** Supported payment types, keyed by upper-case payment type name. */
    private final Map<String, PaymentStrategy> strategies = new HashMap<>();

    /** The currently selected payment strategy, or null if none selected. */
    private PaymentStrategy currentStrategy;

    /**
     * Creates a payment processor that supports the "CREDIT", "PAYPAL",
     * and "BANK" payment types. No payment type is selected initially.
     */
    public PaymentProcessor() {
        registerPaymentType("CREDIT", new CreditCardPayment());
        registerPaymentType("PAYPAL", new PayPalPayment());
        registerPaymentType("BANK", new BankTransferPayment());
    }

    /**
     * Registers a payment strategy under the given payment type name,
     * allowing new payment methods to be supported without modifying this
     * class or any existing strategy. Registering an existing name replaces
     * its strategy.
     *
     * @param paymentType the case-insensitive payment type name
     * @param strategy the strategy that processes payments of this type
     * @throws IllegalArgumentException if either argument is null
     */
    public void registerPaymentType(String paymentType, PaymentStrategy strategy) {
        if (paymentType == null || strategy == null) {
            throw new IllegalArgumentException("Payment type and strategy must not be null");
        }
        strategies.put(paymentType.toUpperCase(Locale.ROOT), strategy);
    }

    /**
     * Selects the payment-processing behavior used by subsequent calls to
     * {@link #processPayment(double)}.
     *
     * @param paymentType the case-insensitive payment type name, such as
     *                    "CREDIT", "PAYPAL", or "BANK"
     * @throws IllegalArgumentException with the message
     *         "Unsupported payment type" if the type is not supported
     */
    public void setPaymentType(String paymentType) {
        PaymentStrategy strategy = (paymentType == null)
                ? null
                : strategies.get(paymentType.toUpperCase(Locale.ROOT));
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported payment type");
        }
        currentStrategy = strategy;
    }

    /**
     * Processes a payment using the currently selected payment type.
     *
     * @param amount the payment amount (no validation is performed)
     * @return a message describing the processed payment
     * @throws IllegalStateException if no payment type has been selected
     */
    public String processPayment(double amount) {
        if (currentStrategy == null) {
            throw new IllegalStateException("No payment type selected");
        }
        return currentStrategy.pay(amount);
    }
}
