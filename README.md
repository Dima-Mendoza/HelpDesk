# CampusBooking — Room Booking System

A Java 17 university room-booking application refactored from a supplied starter project. It demonstrates pragmatic design patterns, regression testing and integration boundaries without a database or framework.

## Features
- Lecture, exam, lab and hybrid room selection, with smallest available suitable room preferred.
- Two interchangeable timetable providers (legacy text and modern structured slots).
- Conflict detection against external schedules and local bookings using half-open intervals.
- Cancellation, deterministic receipts and independent notification/audit listeners.

## Architecture
- **Strategy:** `RoomSelectionPolicy` and four implementations. `DefaultPolicies` assembles an event-to-policy map; `BookingService` handles availability and booking, not event-specific rules.
- **Adapter:** `TimetablePort`, `LegacyTimetableAdapter`, `ModernTimetableAdapter`. Both expose internal `BusyInterval` values. Vendor classes are unchanged.
- **Observer:** `BookingListener`, `NotificationListener`, `AuditListener`. Subscribers can be registered without editing booking logic.
- **No extra pattern:** `ReceiptFormatter` is unchanged because its format is small and stable.

The original two-argument legacy constructor remains as a compatibility bridge for the unchanged starter tests. New code uses the `TimetablePort` constructor. To add a policy, implement `RoomSelectionPolicy`, register it in the map and pass it to the service. If a new event type is needed, extend `EventType` too; `book()` does not change.

## Build and run
Requires JDK 17+ and Maven (JUnit dependencies are downloaded on first use).

```bash
mvn clean test
mvn -q -DskipTests package
java -cp target/classes ru.edu.campus.App
java -cp target/classes ru.edu.campus.App legacy hybrid
java -cp target/classes ru.edu.campus.App modern hybrid
```

Without Maven:

```bash
sh scripts/run.sh legacy hybrid
sh scripts/run.sh modern hybrid
sh scripts/check.sh
```

The original demonstration returns A101, D401 and B201. Both hybrid demonstrations return A101 at 11:00 and E201 at 09:30 (A101 is occupied). All examples use 2026-12-01.

## Tests and verification
The nine original JUnit tests are unchanged; eight JUnit tests were added in `PatternExtensionTest`. A separate standalone runner (`SmokeChecks`) covers the same main scenarios. Compilation with `javac --release 17` and 17/17 standalone checks were verified. Maven/JUnit execution was unavailable in the preparation environment, so run `mvn clean test` locally to verify all 17 JUnit tests.

## Limitations
Bookings and audit records are in memory. The sample APIs are deterministic local stubs, not network integrations. Single-process, sequential usage is assumed; concurrent booking would require atomic conflict checks and durable storage. Observer callbacks are synchronous and best-effort, not a durable event queue.
