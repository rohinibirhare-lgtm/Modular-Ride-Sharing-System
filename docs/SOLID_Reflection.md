# SOLID Reflection

## S — Single Responsibility Principle

Each class has exactly one reason to change:

- `RiderService` only changes if rider registration/lookup rules change.
- `DriverService` only changes if driver registration/availability rules
  change.
- `RideService` only changes if the ride life-cycle orchestration changes
  (it delegates *what algorithm* to use to the injected strategies, so it
  doesn't change when a new matching or pricing algorithm is added).
- `IdGenerator` only changes if ID formatting changes — pulling this out
  of the three services also satisfies DRY, since all three previously
  would have needed near-identical counter logic.
- Model classes (`Rider`, `Driver`, `Ride`, `FareReceipt`, `Location`)
  only change if their data shape changes.

## O — Open/Closed Principle

`RideService` is closed for modification but open for extension: adding a
third matching strategy (say, `HighestRatedDriverStrategy`) or a third
fare strategy (say, `WeekendSurchargeFareStrategy`) requires writing one
new class that implements `RideMatchingStrategy` or `FareStrategy` —
`RideService`, `Main`'s menu wiring aside, needs zero changes.
`PeakHourFareStrategy` demonstrates this twice over: it is itself an
extension point, since it can wrap *any* `FareStrategy`, including future
ones, without being rewritten.

## L — Liskov Substitution Principle

`NearestDriverStrategy` and `LeastActiveDriverStrategy` are fully
interchangeable wherever a `RideMatchingStrategy` is expected — both
honour the same contract (return an available driver from the supplied
list, or `null` if none qualifies), and `RideService` behaves correctly
regardless of which one it holds. The same holds for `DefaultFareStrategy`
and `PeakHourFareStrategy` against `FareStrategy`: both take a `Ride` and
return a `double`, with no implementation imposing stronger preconditions
or weaker postconditions than the interface promises.

## I — Interface Segregation Principle

`RideMatchingStrategy` and `FareStrategy` are deliberately kept as two
separate, single-method interfaces rather than one combined
`RideStrategy` interface. A class that only needs to calculate fares (for
example, a future reporting/analytics tool) can depend on `FareStrategy`
alone, without being forced to also implement driver-matching behaviour it
has no use for.

## D — Dependency Inversion Principle

`RideService` depends on the `RideMatchingStrategy` and `FareStrategy`
interfaces, never on `NearestDriverStrategy`, `LeastActiveDriverStrategy`,
`DefaultFareStrategy`, or `PeakHourFareStrategy` directly. The concrete
choice is made by `Main` at start-up (and can be changed later through
`RideService.setMatchingStrategy(...)`), so the high-level orchestration
logic in `RideService` does not depend on low-level algorithmic details —
the dependency points from concrete classes towards the abstraction, not
the other way around.

## Supporting Design Principles

- **DRY** — ID generation lives only in `IdGenerator`; per-km vehicle
  rates live only inside `DefaultFareStrategy`.
- **KISS** — `Location` is a plain `(x, y)` pair with one `distanceTo`
  method; no geo/mapping library was introduced for a console MVP.
- **YAGNI** — no persistence layer, no REST API, no authentication were
  built, since the brief explicitly scopes this as a console LLD exercise.
- **Law of Demeter** — `RideService` calls methods directly on the
  `Rider`, `Driver`, and `Ride` objects it is handed (e.g.
  `driver.setAvailable(true)`), and never chains through a second
  collaborator (e.g. it never does something like
  `ride.getDriver().getCurrentLocation().getX()`). The one borderline
  case, `NearestDriverStrategy` calling
  `rider.getLocation().distanceTo(driver.getCurrentLocation())`, is
  treated as acceptable because `Location` is a simple value object (akin
  to calling a method on a `String` or `BigDecimal` returned by a
  getter), not a service-layer collaborator.
