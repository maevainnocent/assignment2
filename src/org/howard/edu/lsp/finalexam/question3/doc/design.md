# Question 3 – Part B: Proposed Improved Design (CRC Cards)

The redesign splits the responsibilities in `ReservationProcessor` into cohesive domain classes and small, replaceable service abstractions. Functionality is preserved:
* the same rates and discounts
* the same confirmation output
* the same CSV line appended to `reservations.txt`
* the same notification and timestamp messages

---

**Class:** Facility (abstract)
**Responsibilities:**
- Know its name
- Know its hourly rate (abstract; each subclass defines its own)
- Calculate the base cost for a given number of hours (hourly rate × hours)

**Collaborators:**
- *(none)*

---

**Class:** Classroom (subclass of Facility)
**Responsibilities:**
- Provide the classroom hourly rate ($50.00)

**Collaborators:**
- Facility (inherits from)

---

**Class:** ConferenceRoom (subclass of Facility)
**Responsibilities:**
- Provide the conference room hourly rate ($100.00)

**Collaborators:**
- Facility (inherits from)

---

**Class:** Auditorium (subclass of Facility)
**Responsibilities:**
- Provide the auditorium hourly rate ($250.00)

**Collaborators:**
- Facility (inherits from)

---

**Class:** Requester
**Responsibilities:**
- Know the requester's name and email address
- Know the requester's discount policy

**Collaborators:**
- DiscountPolicy

---

**Class:** DiscountPolicy (interface; Strategy)
**Responsibilities:**
- Apply a discount to a base cost and return the discounted total

**Collaborators:**
- *(none)*

---

**Class:** StudentDiscount (implements DiscountPolicy)
**Responsibilities:**
- Apply a 50% discount (total × 0.50)

**Collaborators:**
- DiscountPolicy (implements)

---

**Class:** FacultyDiscount (implements DiscountPolicy)
**Responsibilities:**
- Apply a 25% discount (total × 0.75)

**Collaborators:**
- DiscountPolicy (implements)

---

**Class:** NoDiscount (implements DiscountPolicy)
**Responsibilities:**
- Return the base cost unchanged, for all other requesters such as staff or the public

**Collaborators:**
- DiscountPolicy (implements)

---

**Class:** Reservation
**Responsibilities:**
- Know its requester, facility, and number of hours
- Validate that the number of hours is positive
- Know its total cost

**Collaborators:**
- Requester
- Facility

---

**Class:** PricingService
**Responsibilities:**
- Calculate the total cost of a reservation: get the base cost from the facility, then apply the requester's discount policy

**Collaborators:**
- Reservation
- Facility
- Requester
- DiscountPolicy

---

**Class:** ReservationRepository (interface)
**Responsibilities:**
- Save a reservation record
- Provide access to saved reservation records

**Collaborators:**
- Reservation

---

**Class:** FileReservationRepository (implements ReservationRepository)
**Responsibilities:**
- Append each reservation to `reservations.txt` as `name,facility,hours,total`
- Handle file I/O errors

**Collaborators:**
- Reservation
- ReservationRepository (implements)

---

**Class:** ConfirmationFormatter
**Responsibilities:**
- Build the reservation confirmation text: requester, facility, hours, total

**Collaborators:**
- Reservation

---

**Class:** NotificationService (interface)
**Responsibilities:**
- Deliver a confirmation message to a requester

**Collaborators:**
- Requester

---

**Class:** ConsoleNotificationService (implements NotificationService)
**Responsibilities:**
- Display the confirmation and "Sending confirmation to <email>" on the console

**Collaborators:**
- Requester
- NotificationService (implements)

---

**Class:** ReservationService
**Responsibilities:**
- Coordinate processing of a reservation request:
  1. have the total priced
  2. record the reservation
  3. send the confirmation
  4. record the processing time
- Contain no pricing, storage or output details itself

**Collaborators:**
- Reservation
- PricingService
- ReservationRepository
- ConfirmationFormatter
- NotificationService
- java.time.Clock

---

### Summary of Relationships
- `Classroom`, `ConferenceRoom` and `Auditorium` **inherit from** `Facility`.
- `StudentDiscount`, `FacultyDiscount` and `NoDiscount` **implement** `DiscountPolicy` (Strategy).
- A `Reservation` **has a** `Requester` and **has a** `Facility`. A `Requester` **has a** `DiscountPolicy`.
- `ReservationService` **depends on abstractions**: `ReservationRepository`, `NotificationService` and an injected `Clock`. Concrete implementations are passed in through its constructor.
