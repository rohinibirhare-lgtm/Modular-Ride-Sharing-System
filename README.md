# RideWise — Modular Ride-Sharing System

A simplified, console-based Ride-Sharing (Uber/Ola style) system built as
a Low-Level Design (LLD) exercise. The goal is not a full app, but a
clean demonstration of composition over inheritance, the Strategy
pattern, SOLID principles, low coupling / high cohesion, and the Law of
Demeter.

## Features

- Register riders and drivers
- View currently available drivers
- Request a ride, auto-matched to a driver via a pluggable matching
  strategy (**Nearest Driver** or **Least Active Driver**, switchable at
  runtime)
- Complete a ride and generate a fare receipt via a pluggable pricing
  strategy (**Default** fare, optionally decorated with a **Peak Hour**
  surge multiplier)
- Cancel a ride
- Track full ride life-cycle: `REQUESTED → ASSIGNED → COMPLETED`, with
  `CANCELLED` reachable from either of the first two states
- Friendly console menu with input validation and graceful error
  messages (no stack traces shown to the user)

## File Structure

```
RideWise/
├── src/
│   └── com/airtribe/ridewise/
│       ├── Main.java
│       ├── model/
│       │   ├── Rider.java
│       │   ├── Driver.java
│       │   ├── Ride.java
│       │   ├── FareReceipt.java
│       │   ├── Location.java
│       │   ├── RideStatus.java
│       │   └── VehicleType.java
│       ├── strategy/
│       │   ├── RideMatchingStrategy.java
│       │   ├── NearestDriverStrategy.java
│       │   ├── LeastActiveDriverStrategy.java
│       │   ├── FareStrategy.java
│       │   ├── DefaultFareStrategy.java
│       │   └── PeakHourFareStrategy.java
│       ├── service/
│       │   ├── RiderService.java
│       │   ├── DriverService.java
│       │   └── RideService.java
│       ├── exception/
│       │   ├── NoDriverAvailableException.java
│       │   ├── RiderNotFoundException.java
│       │   ├── DriverNotFoundException.java
│       │   └── RideNotFoundException.java
│       └── util/
│           └── IdGenerator.java
└── docs/
    ├── Requirements.md
    ├── Class_Model.md
    ├── SOLID_Reflection.md
    └── Object_Relationships.md
```

This mirrors the file structure from the project brief, with a handful of
small, documented additions (see "Design decisions beyond the brief"
below and `docs/Requirements.md`).

## How to Build and Run

Requires JDK 11 or later (developed and tested on JDK 21).

From the `RideWise/` directory:

```bash
# Compile
find src -name "*.java" > sources.txt
javac -d out @sources.txt

# Run
java -cp out com.airtribe.ridewise.Main
```

Or, without the temporary file list, on most shells:

```bash
javac -d out $(find src -name "*.java")
java -cp out com.airtribe.ridewise.Main
```

## Example Session

```
1. Add Rider          -> register "Amrit" at location (0, 0)
2. Add Driver         -> register "Karthik" (CAR) at (3, 4)
2. Add Driver         -> register "Suresh"  (BIKE) at (1, 1)
3. View Available Drivers
4. Request Ride       -> rider R-1, distance 5 km
                          -> NearestDriverStrategy assigns Suresh (closer)
5. Complete Ride      -> RIDE-1 -> fare receipt generated, Suresh freed up
6. View Rides
7. Cancel Ride         (only reachable way to test the CANCELLED state)
8. Change Driver Matching Strategy -> switch to Least Active Driver
9. Exit
```

## Design Decisions Beyond the Brief

The brief intentionally leaves a few field types and edge cases open.
These were resolved as follows, in the interest of building something
that actually runs correctly rather than just compiles:

- **`Location` value object.** `Rider.location` / `Driver.currentLocation`
  needed a concrete type for `NearestDriverStrategy` to compute real
  distances. A minimal `(x, y)` coordinate pair was added instead of a
  full mapping/geocoding dependency (KISS, YAGNI).
- **`Driver.completedRideCount`.** Added so `LeastActiveDriverStrategy`
  has a concrete, meaningful signal to compare drivers on.
- **Three extra unchecked exceptions** (`RiderNotFoundException`,
  `DriverNotFoundException`, `RideNotFoundException`) alongside the
  brief's `NoDriverAvailableException`, for consistent, specific
  not-found handling in each service rather than reusing generic
  exceptions.
- **Two extra menu options** — *Cancel Ride* (needed to ever reach the
  `CANCELLED` status from the console) and *Change Driver Matching
  Strategy* (makes the Strategy pattern's runtime swappability visible,
  not just inferable from source code).

Full rationale for the SOLID and composition choices lives in
`docs/SOLID_Reflection.md` and `docs/Object_Relationships.md`.

## Possible Future Extensions (not built — YAGNI)

- A `HighestRatedDriverStrategy` or `SurgeAreaFareStrategy` — both would
  be a single new class with zero changes to `RideService`.
- Persisting riders/drivers/rides to a file or database instead of
  in-memory maps.
- A `RatingService` if rider/driver ratings were introduced.
