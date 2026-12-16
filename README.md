# Home Tutors

A Java console application that lets clients (parents and guardians) book home tutors for their wards.
All data is held in memory, so it is lost when the program exits.

## Subjects

Mathematics, English, Science, Social Studies, Creative Arts, Ghanaian Language (Twi) and Computing.
Each teacher teaches one subject and charges a flat fee in Ghana cedis (GHS) per one-hour session.

## Requirements

- Java 21
- Maven 3.9+

## Build, test and run

```bash
mvn verify          # compile and run the tests
mvn -q exec:java    # start the console app
```

## Using the app

Choose options by typing their number. Entering `0` goes back or exits.

**Main menu**
1. **Browse teachers:** each teacher's subject, specialisation and rate per session.
2. **Check a teacher's availability:** pick a teacher and a date to see their free one-hour slots.
3. **Sign in or register:** enter your phone number. If it isn't registered yet, you'll be asked for your name and address.

**Client menu** (after signing in)
1. **View my wards.**
2. **Add a ward:** the child's name and class, e.g. `JHS 2`.
3. **Book a session:**
   1. Pick a ward and a teacher.
   2. Enter a date as `dd/MM/yyyy`.
   3. Pick one of the teacher's free slots.
   4. Confirm the summary, which includes the fee.
4. **View my bookings:** all your sessions in date order, with the total fee for upcoming ones.
5. **Cancel a booking:** choose one of your upcoming sessions.

If you enter something invalid, such as a wrong date format, an option that doesn't exist or a badly formatted phone number, the app explains the problem and asks again.

## Architecture

The app has three layers. Each one depends only on the interfaces of the layer beneath it:

| Layer | Package | Responsibility |
|---|---|---|
| Presentation | `com.hometutors.ui.console` | Reads input and prints output |
| Business | `com.hometutors.service` | Booking rules and workflows |
| Data | `com.hometutors.repository` | Stores and retrieves entities (in memory) |

Shared packages:

- `domain`: immutable records that check their own rules when created
- `exception`: the application's exception types
- `util`: helpers such as the ID generator

`Main` is the composition root. It creates every object and passes in each object's dependencies through its constructor.

### Data integrity in memory

- **Atomic, isolated writes:** each repository's write operations run one at a time (`synchronized`) over a `ConcurrentHashMap`. The booking repository checks for a clash and saves in a single step, so two bookings can't take the same teacher's or ward's slot.
- **Consistent:** domain records reject invalid data when they're created, and repositories enforce unique fields such as phone numbers.
- **Isolated reads:** lists that come back can't be modified, and the records in them are immutable.
- **Durable:** not provided. The data lives only in memory.

### Booking rules

Times are Ghana local time (`Africa/Accra`).

- Every session lasts exactly one hour and starts on the hour.
- A session can start at any hour from 07:00 to 19:00, on any day. The last session ends at 20:00.
- A new booking must be for a future time.
- The subject comes from the teacher. The fee is the teacher's rate at the time of booking, so later rate changes don't affect existing bookings.
- A ward can be booked only by the client it's registered under.
- No double-booking: a teacher can't have two confirmed sessions at the same date and start time, and neither can a ward. The repository checks both in the same atomic step as the save.
- A booking can be cancelled only before it starts, and only once. Cancelling frees the slot.

The time rules live in `BookingPolicy`, which reads the current time from an injected `Clock` so tests can use a fixed time.
