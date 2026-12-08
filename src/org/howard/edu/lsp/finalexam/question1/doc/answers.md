# Question 1 – Answers

## Part C – Design Explanation and Justification

### A. Pattern Identification

I used the **Strategy pattern**. Here is how each part of the pattern maps to my classes:

| Strategy pattern role | Implementation |
|---|---|
| Strategy (common interface) | `PaymentStrategy`, which declares `String pay(double amount)` |
| Concrete strategies | `CreditCardPayment`, `PayPalPayment`, `BankTransferPayment` |
| Context | `PaymentProcessor` |

Each payment method's behavior sits in its own class that implements `PaymentStrategy`. `PaymentProcessor` holds a reference to the current strategy (`currentStrategy`). `setPaymentType(String)` swaps that reference at runtime. It looks up the case-insensitive name in a `Map<String, PaymentStrategy>` that the constructor fills in. `processPayment(double)` does not decide anything about payment types. It just delegates: `return currentStrategy.pay(amount);`. So the same `PaymentProcessor` instance can process a Credit Card payment, switch to PayPal, and then switch to Bank Transfer.

### B. Design Justification

The problem matches what Strategy is designed for. There is a family of interchangeable algorithms (ways to process a payment), and the client needs to choose and change among them at runtime. My design improves on the original in several ways:

* **No conditional logic in `processPayment()`.** The original `if / else if` chain is replaced by polymorphism. The method calls `pay()` on whichever `PaymentStrategy` is selected.
* **Open/Closed Principle.** You add a new payment method by writing a new `PaymentStrategy` class. `CreditCardPayment`, `PayPalPayment`, `BankTransferPayment` and `processPayment()` stay closed to modification. `registerPaymentType(String, PaymentStrategy)` even lets a new type be added from outside `PaymentProcessor`, so that class does not have to be edited either.
* **Single Responsibility and encapsulation.** Each concrete strategy knows exactly one payment message format. `PaymentProcessor` only has to select and delegate. In the original, one method held every payment format.
* **Runtime switching.** The strategy is a field that `setPaymentType()` changes. The client keeps one `PaymentProcessor` and never needs a new one.
* **Behavior preserved.** Each strategy builds its message with the same string concatenation as the original (`"Credit Card payment: $" + amount`). That keeps the format exactly the same, including `0.0` and `-10.0`, and no new amount validation was added. An unsupported name still throws `IllegalArgumentException("Unsupported payment type")`. Calling `processPayment()` before a type is selected throws `IllegalStateException`.
* **Testability.** Each strategy can be tested on its own, and the processor can be tested separately from any specific payment method.

## Part D – Requirements Evolution (Apple Pay and Google Pay)

**Classes to add (no existing strategy changes):**

1. `ApplePayPayment implements PaymentStrategy`, whose `pay(double amount)` returns something like `"Apple Pay payment: $" + amount`.
2. `GooglePayPayment implements PaymentStrategy`, whose `pay(double amount)` returns something like `"Google Pay payment: $" + amount`.

**Registering the new types (two options):**

* **Option 1, no changes to `PaymentProcessor`.** The client registers them at runtime with the existing public method:
  ```java
  processor.registerPaymentType("APPLEPAY", new ApplePayPayment());
  processor.registerPaymentType("GOOGLEPAY", new GooglePayPayment());
  processor.setPaymentType("applepay");
  ```
* **Option 2, built-in support.** If Apple Pay and Google Pay should be available by default, add two lines to the `PaymentProcessor()` constructor:
  ```java
  registerPaymentType("APPLEPAY", new ApplePayPayment());
  registerPaymentType("GOOGLEPAY", new GooglePayPayment());
  ```
  This only changes the constructor's setup of the map.

**What stays unchanged:** the `PaymentStrategy` interface, `CreditCardPayment`, `PayPalPayment`, `BankTransferPayment`, `setPaymentType()`, and `processPayment()`. No conditional logic is added anywhere. I would also add JUnit tests for the two new strategies, for example a test that selects `"APPLEPAY"` and checks the message.
