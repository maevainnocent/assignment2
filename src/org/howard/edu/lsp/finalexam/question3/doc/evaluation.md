# Question 3 – Part A: Object-Oriented Design Evaluation

`ReservationProcessor` is effectively a procedural script wrapped in a class. Its design has these deficiencies:

### 1. Violates the Single Responsibility Principle (a "God Class")
`processReservation()` does at least six unrelated jobs:
1. looks up the hourly rate for a facility type
2. calculates the cost
3. applies a discount based on requester type
4. formats and prints a confirmation
5. saves the reservation to `reservations.txt`
6. sends a confirmation notification and logs a timestamp

Each of these is a separate reason to change. New pricing, a new output format, moving from a text file to a database, or switching from console messages to email would each require editing this one method. That puts every responsibility at risk whenever any one changes, and it lowers cohesion.

### 2. Breaks encapsulation (public data, no behavior on the data)
`requesterName`, `requesterEmail`, `facilityName`, `facilityType`, `requesterType` and `hours` are all `public` fields. Any code can set or read them, so the class cannot protect its invariants. For example, nothing stops `hours` from being negative, and nothing guarantees a field is set before `processReservation()` runs. The data and the behavior that belongs to it are not kept together, which goes against the heuristic that "all data should be hidden within its class."

### 3. Missing domain abstractions (Primitive Obsession)
Several domain concepts are represented only as loose `String` and `int` fields on the processor:
* *requester* (name, email, type)
* *facility* (name, type, rate)
* *reservation* (who, what, how long, total)

There is no `Requester`, `Facility` or `Reservation` class. Facility and requester *types* are free-form strings (`"CLASSROOM"`, `"STUDENT"`) rather than types the compiler can check. The class is named after an action ("Processor") rather than modeling the objects in the problem domain.

### 4. Type-based conditional logic instead of polymorphism (violates Open/Closed)
Pricing uses `if / else if` chains on `facilityType`, and discounts use another chain on `requesterType`. The rates (`50.0`, `100.0`, `250.0`) and discount factors (`0.50`, `0.75`) are hard-coded inside the method. Adding a facility type such as "LAB" or a requester type such as "ALUMNI" means modifying this existing, tested method. These conditionals switch on type codes, a classic sign that subclasses or strategies, which we covered in class, should replace them.

### 5. Tight coupling to concrete infrastructure (violates Dependency Inversion)
Business logic depends directly on low-level details:
* `System.out` for confirmation and notification
* `FileWriter("reservations.txt", true)` for persistence
* `LocalDateTime.now()` for the timestamp

There are no abstractions (interfaces) for storage, notification or time. As a result:
* storage or notification cannot be swapped (for example, a database or real email) without editing the class
* the class is hard to unit test, because tests would write real files and print to the console
* the time is not predictable in tests

### 6. Mixed levels of abstraction and presentation coupled to the domain
The same method mixes high-level policy (pricing rules) with low-level details: string formatting, CSV row construction (`requesterName + "," + ...`), and exception printing. Presentation (the exact confirmation text) is tied to the domain calculation, so the cost cannot be reused, for example on a web page, without also printing to the console.

### 7. Low reusability and poor extensibility
Because everything is in one `void` method that returns nothing, no part of it can be reused on its own. You cannot ask "what would this reservation cost?" without saving and printing it. You also cannot keep a list of reservations in memory, which the description says the application should maintain. The university plans to expand the application, and this design makes every change more expensive and risky.
