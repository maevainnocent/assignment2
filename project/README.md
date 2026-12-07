# Howard University Event Registration System

CSCI 363 – Large Scale Programming, Semester Capstone (Option 2)

A Java application that manages campus events, attendees, and event registrations for Howard University Student Affairs. Per the project requirements, functionality is demonstrated through JUnit 5 tests; there is no GUI, menu, or driver program.

## Deliverables

| File | Contents |
|---|---|
| `project/LSP_Project.zip` | Official software submission: project source (`src/org/howard/edu/lsp/project`) and JUnit 5 tests (`test/org/howard/edu/lsp/project`) only |
| `project/README.md` | This file |
| `project/CloudArchitecture.pdf` | Cloud deployment architecture (AWS) |

## Requirements

- Java 17 or later (developed and tested with Java 20)
- JUnit 5 (Jupiter, including `junit-jupiter-params` for parameterized tests)

## Package structure

```
src/org/howard/edu/lsp/project/
    model/        Event, Attendee, Registration, EventStatus, RegistrationStatus,
                  Identifiable (interface), Validation (package-private helper)
    exception/    EventSystemException (abstract base) and 11 specific exceptions
    repository/   Repository<T> (interface), InMemoryRepository<T>
    service/      EventService, AttendeeService, RegistrationService
test/org/howard/edu/lsp/project/
    model/        AttendeeTest, EventTest, RegistrationTest
    repository/   InMemoryRepositoryTest
    service/      EventServiceTest, AttendeeServiceTest, RegistrationServiceTest
```

## How to run the tests

### Option A: Eclipse or IntelliJ IDEA

1. Import the repository as a Java project with `src` and `test` as source folders.
2. Add JUnit 5 to the build path (Eclipse: *Build Path → Add Libraries → JUnit → JUnit 5*).
3. Right-click `test/org/howard/edu/lsp/project` and choose *Run As → JUnit Test*.

### Option B: Command line

Download the JUnit Platform Console Standalone JAR (it includes Jupiter and the params module):

```sh
curl -LO https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.2/junit-platform-console-standalone-1.10.2.jar
```

From the folder containing `src` and `test` (the repository root, or the unzipped `LSP_Project.zip`):

```sh
javac -d out -cp junit-platform-console-standalone-1.10.2.jar \
    $(find src/org/howard/edu/lsp/project test/org/howard/edu/lsp/project -name '*.java')

java -jar junit-platform-console-standalone-1.10.2.jar execute \
    -cp out --select-package org.howard.edu.lsp.project
```

Expected result: **100 tests successful, 0 failed**. Measured with JaCoCo, the tests cover about 99% of instructions and 97% of branches in the project code.

## Using the API

```java
EventService events = new EventService();
AttendeeService attendees = new AttendeeService();
RegistrationService registrations = new RegistrationService(events, attendees);

events.createEvent("E1", "Yardfest", "Homecoming festival", "The Yard",
        LocalDateTime.of(2027, 10, 22, 12, 0), 500);
attendees.createAttendee("A1", "Ada", "Lovelace", "ada@howard.edu");

Registration r = registrations.register("A1", "E1");
registrations.getAttendeesForEvent("E1");   // [Ada Lovelace]
registrations.getEventsForAttendee("A1");   // [Yardfest]
registrations.cancelRegistration(r.getId()); // frees the seat

events.closeEvent("E1");                     // no new registrations
events.cancelEvent("E1");
```

All invalid operations throw a checked subclass of `EventSystemException`.

## Requirements coverage

| Requirement | Where it is implemented |
|---|---|
| Create, retrieve, update, close, cancel events | `EventService.createEvent / getEvent / updateEvent / closeEvent / cancelEvent` |
| Modify only before the event date | `Event.updateDetails` compares against the current time from an injected `Clock` |
| Create and retrieve attendees | `AttendeeService.createAttendee / getAttendee` |
| Register (attendee exists, event exists, OPEN, not full, not already registered) | `RegistrationService.register` → `Event.register` |
| Cancel a registration | `RegistrationService.cancelRegistration` → `Registration.cancel` |
| Attendees for an event / events for an attendee | `RegistrationService.getAttendeesForEvent / getEventsForAttendee` |
| No duplicate event or attendee IDs | `DuplicateEventException`, `DuplicateAttendeeException` |
| No duplicate registration | `DuplicateRegistrationException` |
| Capacity never exceeded | `EventCapacityExceededException` |
| CLOSED or CANCELED events accept no registrations | `EventNotOpenException` |
| Canceling frees capacity | Seats in use are computed from active registrations, so a canceled registration releases its seat immediately |

## Design notes

- **The Event enforces the registration rules.** `Registration`'s constructor is package-private, so a registration can only be created through `Event.register`, which checks status, duplicates, and capacity. This means the rules cannot be skipped.
- **Seat usage is derived, not stored.** Available seats are always computed from active registrations, so there is no separate counter to fall out of sync.
- **Services coordinate; the model holds the rules.** Services look up objects by ID, generate registration IDs and timestamps, and store results.
- **Storage sits behind an interface.** Services depend on `Repository<T>`, not on `InMemoryRepository`, so a database-backed repository can be added for cloud deployment without changing business logic (see `CloudArchitecture.pdf`).
- **Time is injected.** Services accept a `java.time.Clock`, which makes the "modify only before the event date" rule testable with a fixed clock.

### Behaviors the specification does not define

The specification does not cover these cases. The choices below can be changed easily if the instructor clarifies otherwise.

- Closing is allowed only from OPEN; canceling is allowed from OPEN or CLOSED; canceling twice is an error.
- A CANCELED event cannot be modified. A CLOSED event can still be modified before its date.
- An event's capacity cannot be lowered below its current number of active registrations.
- Canceling an event does not automatically cancel its existing registrations.
- An attendee who cancels a registration may register again for the same event.
- When an attendee is both already registered and the event is full, the duplicate registration error is reported.
- Event dates are not required to be in the future at creation time.
