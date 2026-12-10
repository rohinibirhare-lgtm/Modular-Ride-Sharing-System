# Object Relationships

| Relationship | Type | Notes |
|---|---|---|
| Rider → Ride | Association | A `Ride` holds a reference to the `Rider` who requested it. A `Rider` does not hold a back-reference to its rides — the relationship is navigated one way, from `Ride`, since only `RideService` ever needs to go from a ride to its rider. |
| Driver → Ride | Association | A `Ride` holds a reference to the assigned `Driver` (nullable until matched). Same one-way reasoning as above. |
| Ride → FareReceipt | Composition | A `FareReceipt` is created only when a `Ride` is completed, is keyed by that ride's id, and has no independent lifecycle or meaning outside of the ride it was generated for. If the ride record were discarded, its receipt would be meaningless. |
| RideService → Strategies | Composition | `RideService` holds a `RideMatchingStrategy` and a `FareStrategy` as fields, injected through its constructor and replaceable through setters. `RideService` cannot perform its core responsibilities without them, but the strategy objects themselves are independent, reusable, swappable units with no knowledge of `RideService`. |
| Rider → Location | Association/Aggregation | A `Rider`'s location can be reassigned (`setLocation`) without the `Rider` itself being destroyed; the `Location` value object has no behaviour tying it exclusively to one rider. |
| Driver → Location | Association/Aggregation | Same reasoning as Rider → Location — a driver's current location is updatable and not exclusively owned. |
| PeakHourFareStrategy → FareStrategy | Composition (decorator) | `PeakHourFareStrategy` holds a reference to another `FareStrategy` and delegates to it before applying its own surge logic. This is composition used a second time, inside the strategy layer itself, instead of subclassing `DefaultFareStrategy`. |

## Why Association (not Composition) for Rider/Driver ↔ Ride

A `Rider` and a `Driver` both exist independently of any particular ride —
a rider who has never booked a ride is still a valid `Rider`, and a driver
between rides is still a valid `Driver`. Only the `Ride` object's
existence is conditional on having a rider; the reverse is not true. That
asymmetry, plus the fact that riders/drivers are not destroyed when a ride
ends, is what makes this an association rather than a composition.

## Why Composition for Ride ↔ FareReceipt

The brief explicitly calls this out as composition, and the implementation
honours it structurally: `FareReceipt` is only ever constructed inside
`RideService.completeRide(...)`, scoped to one specific `rideId`, and is
never created, stored, or passed around independently of the ride that
produced it.

## Why Composition for RideService ↔ Strategies

This is the textbook "composition over inheritance" instance the brief
asks for. An alternative, weaker design might have made `RideService` an
abstract class with `findDriver(...)` and `calculateFare(...)` as
abstract methods, requiring a new `RideService` subclass for every
matching/pricing combination (e.g. `NearestDriverDefaultFareRideService`,
`LeastActiveDriverPeakHourRideService`, ...) — an exponential blow-up.
Composing two independently-swappable strategy objects avoids that
entirely and is why `RideService` needed zero changes when
`PeakHourFareStrategy` was added on top of `DefaultFareStrategy`.
