# Requirements

## A. Functional Requirements

1. Register Riders
2. Register Drivers
3. Show available drivers
4. Request a ride
5. Match a ride to a driver using a pluggable matching strategy
6. Calculate fare using a pluggable pricing strategy
7. Track ride status across its life-cycle: `REQUESTED → ASSIGNED → COMPLETED`,
   with `CANCELLED` reachable from `REQUESTED` or `ASSIGNED`

In addition to the menu options named in the brief, two extra options were
added to fully exercise requirement 7 (status tracking) and to make the
strategy pattern visibly swappable at runtime:

- **Cancel Ride** — the only way to reach `CANCELLED` from the console,
  since the four-state life-cycle is incomplete without it.
- **Change Driver Matching Strategy** — lets the same `RideService`
  instance be reconfigured between `NearestDriverStrategy` and
  `LeastActiveDriverStrategy` without any code change or restart,
  demonstrating OCP/DIP live rather than only by code inspection.

## B. Non-Functional Requirements

- Easily extendable pricing algorithm — new `FareStrategy` implementations
  can be added (or composed, see `PeakHourFareStrategy`) without touching
  `RideService`.
- Easily changeable driver matching logic — same argument applies to
  `RideMatchingStrategy`.
- Low coupling between services — `RiderService`, `DriverService`, and
  `RideService` do not hold references to each other; `Main` reads from
  `RiderService`/`DriverService` and passes plain model objects into
  `RideService`.
- Maintainable and readable code — small, single-purpose classes,
  consistent naming, no deep call chains.

## C. Domain Entities (`model/`)

| Class | Fields |
|---|---|
| `Rider` | id, name, location |
| `Driver` | id, name, currentLocation, available, vehicleType, completedRideCount |
| `Ride` | id, rider, driver, distance, status, requestedAt |
| `FareReceipt` | rideId, amount, generatedAt |
| `Location` | x, y *(supporting value object, see note below)* |

Enums: `RideStatus` (`REQUESTED`, `ASSIGNED`, `COMPLETED`, `CANCELLED`),
`VehicleType` (`BIKE`, `AUTO`, `CAR`).

> **Note on additions beyond the brief's entity list:** the brief described
> `location` / `currentLocation` as fields without specifying a type. To
> make `NearestDriverStrategy` do genuine distance-based matching (rather
> than string comparison), a small immutable `Location(x, y)` value object
> was added. `Driver.completedRideCount` was added so
> `LeastActiveDriverStrategy` has something concrete to compare. Three
> additional unchecked exceptions (`RiderNotFoundException`,
> `DriverNotFoundException`, `RideNotFoundException`) were added alongside
> `NoDriverAvailableException` for consistent, specific error handling
> across all three services.

## D. Strategy & Composition Design

- `RideMatchingStrategy.findDriver(Rider, List<Driver>) : Driver`
  — implemented by `NearestDriverStrategy`, `LeastActiveDriverStrategy`.
- `FareStrategy.calculateFare(Ride) : double`
  — implemented by `DefaultFareStrategy`, `PeakHourFareStrategy`.

Both interfaces are injected into `RideService`'s constructor and can be
swapped via setters at runtime. `PeakHourFareStrategy` additionally
*composes* another `FareStrategy` instance (decorator-style) rather than
extending `DefaultFareStrategy`, which is a second, smaller example of
composition over inheritance inside the strategy layer itself.

## E. Service Layer (`service/`)

- `RiderService` — register riders, get rider by id.
- `DriverService` — register drivers, update availability, list available
  drivers, get driver by id.
- `RideService` — request a ride, assign a driver via the injected
  `RideMatchingStrategy`, calculate fare via the injected `FareStrategy`,
  complete a ride, cancel a ride.

## F. Console Application

See `Main.java`. Every menu option calls into the service layer only,
wraps the call in a `try/catch` to handle invalid input and domain
exceptions gracefully, and never reaches past a service to mutate a model
object directly.
