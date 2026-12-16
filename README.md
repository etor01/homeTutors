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

- **Atomic, isolated writes:** each repository's write operations run one at a time (`synchronized`) over a `ConcurrentHashMap`. The booking repository checks for a clash and saves in a single step, so two bookings can't take the same teacher's slot.
- **Consistent:** domain records reject invalid data when they're created, and repositories enforce unique fields such as phone numbers.
- **Isolated reads:** lists that come back can't be modified, and the records in them are immutable.
- **Durable:** not provided. The data lives only in memory.

### Booking rules

Every session lasts exactly one hour and starts on the hour. A teacher can't have two confirmed bookings with the same date and start time.
