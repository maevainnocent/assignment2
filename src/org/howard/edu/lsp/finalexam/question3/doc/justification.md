# Question 3 – Part C: Justification of Proposed Design

The proposed design fixes each deficiency from Part A. The CRC cards address them as follows:

1. **Single Responsibility / God Class.** The six jobs crammed into `processReservation()` now each belong to one class:
   * rate lookup: `Facility` subclasses
   * discounting: `DiscountPolicy` implementations
   * cost calculation: `PricingService`
   * confirmation text: `ConfirmationFormatter`
   * persistence: `FileReservationRepository`
   * notification: `ConsoleNotificationService`

   `ReservationService` only coordinates them. Each class now has one reason to change. For example, switching to a database affects only the repository.

2. **Encapsulation.** The public fields are gone. Requester data lives in `Requester`, facility data in `Facility`, and reservation data in `Reservation`. Each class keeps its state private and exposes behavior. `Reservation` can enforce rules such as "hours must be positive", which the original class could not guarantee.

3. **Missing domain abstractions.** `Requester`, `Facility` and `Reservation` model the real problem-domain objects. They replace loose strings and integers, and they replace a class named after a verb. The type strings `"CLASSROOM"` and `"STUDENT"` become real types the compiler checks.

4. **Conditional logic replaced by polymorphism (Open/Closed).** Inheritance replaces the facility `if/else` chain: each `Facility` subclass supplies its own hourly rate. The Strategy pattern replaces the requester chain: each requester has a `DiscountPolicy`. Adding a "Lab" facility or an "Alumni" discount means adding a new subclass or strategy without changing `PricingService` or any existing class. The hard-coded values now sit in the classes they describe.

5. **Dependency Inversion and loose coupling.** `ReservationService` depends on the `ReservationRepository` and `NotificationService` interfaces and on an injected `Clock`. It no longer uses `FileWriter`, `System.out` and `LocalDateTime.now()` directly. Concrete implementations can be swapped (database, email, SMS) without changing the business logic. Tests can pass in fake repositories and notifiers plus a fixed clock, so they can verify the logic without touching the file system or console.

6. **Separation of abstraction levels and presentation.** Pricing policy (`PricingService`, `Facility`, `DiscountPolicy`) is now separate from formatting (`ConfirmationFormatter`) and from I/O details (`FileReservationRepository`, `ConsoleNotificationService`). The cost calculation can be reused, for example on a web front end, without printing anything.

7. **Reusability and extensibility.** Each piece can be used independently. `PricingService` can quote a cost without saving it, and `ReservationRepository` provides the reservation records the application must maintain. This prepares the application for the expansion the university plans.

**Functionality is preserved.** The same rates and discount factors produce the same totals. `ConfirmationFormatter` produces the same confirmation lines. `FileReservationRepository` writes the same CSV line to `reservations.txt`. `ConsoleNotificationService` and `ReservationService` print the same "Sending confirmation to…" and "Reservation processed at…" messages. The design is more cohesive, less coupled, encapsulated, and open for extension, which are the qualities the course's design principles and heuristics aim for.
