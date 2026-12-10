# Class Model

## Package Overview

```
com.airtribe.ridewise
├── Main                      (console entry point)
├── model                     (plain data holders, no business logic)
│   ├── Rider
│   ├── Driver
│   ├── Ride
│   ├── FareReceipt
│   ├── Location
│   ├── RideStatus            (enum)
│   └── VehicleType           (enum)
├── strategy                  (pluggable algorithms)
│   ├── RideMatchingStrategy  (interface)
│   ├── NearestDriverStrategy
│   ├── LeastActiveDriverStrategy
│   ├── FareStrategy          (interface)
│   ├── DefaultFareStrategy
│   └── PeakHourFareStrategy
├── service                   (business logic / orchestration)
│   ├── RiderService
│   ├── DriverService
│   └── RideService
├── exception
│   ├── NoDriverAvailableException
│   ├── RiderNotFoundException
│   ├── DriverNotFoundException
│   └── RideNotFoundException
└── util
    └── IdGenerator
```

## Class Diagram (Mermaid)

```mermaid
classDiagram
    class Rider {
        -String id
        -String name
        -Location location
        +getLocation() Location
    }

    class Driver {
        -String id
        -String name
        -Location currentLocation
        -boolean available
        -VehicleType vehicleType
        -int completedRideCount
        +isAvailable() boolean
        +incrementCompletedRideCount()
    }

    class Ride {
        -String id
        -Rider rider
        -Driver driver
        -double distance
        -RideStatus status
        +getStatus() RideStatus
    }

    class FareReceipt {
        -String rideId
        -double amount
        -LocalDateTime generatedAt
    }

    class Location {
        -double x
        -double y
        +distanceTo(Location) double
    }

    class RideMatchingStrategy {
        <<interface>>
        +findDriver(Rider, List~Driver~) Driver
    }

    class FareStrategy {
        <<interface>>
        +calculateFare(Ride) double
    }

    class NearestDriverStrategy
    class LeastActiveDriverStrategy
    class DefaultFareStrategy
    class PeakHourFareStrategy {
        -FareStrategy baseStrategy
    }

    class RiderService {
        +registerRider(String, Location) Rider
        +getRiderById(String) Rider
    }

    class DriverService {
        +registerDriver(String, Location, VehicleType) Driver
        +getAvailableDrivers() List~Driver~
    }

    class RideService {
        -RideMatchingStrategy matchingStrategy
        -FareStrategy fareStrategy
        +requestRide(Rider, double, List~Driver~) Ride
        +completeRide(String) FareReceipt
        +cancelRide(String)
    }

    RideMatchingStrategy <|.. NearestDriverStrategy
    RideMatchingStrategy <|.. LeastActiveDriverStrategy
    FareStrategy <|.. DefaultFareStrategy
    FareStrategy <|.. PeakHourFareStrategy
    PeakHourFareStrategy o-- FareStrategy : composes

    Ride "1" --> "1" Rider : association
    Ride "1" --> "0..1" Driver : association
    Ride "1" *-- "0..1" FareReceipt : composition
    Rider "1" --> "1" Location
    Driver "1" --> "1" Location

    RideService o-- RideMatchingStrategy : composition
    RideService o-- FareStrategy : composition
    RideService --> Ride : creates
    RideService --> FareReceipt : creates

    RiderService --> Rider : creates
    DriverService --> Driver : creates
```

## Key Design Notes

- **Model classes are intentionally "anaemic."** They hold state and
  expose simple getters/setters; all decision-making lives in the
  `strategy` and `service` packages. This keeps SRP clean: a model class
  changes only when its data shape changes, a strategy changes only when
  an algorithm changes, a service changes only when an orchestration rule
  changes.
- **`RideService` never instantiates a strategy itself.** It receives
  both strategies through its constructor, so the concrete algorithm used
  is a decision made by the caller (`Main`), not by `RideService`. This is
  what makes the matching/pricing logic swappable without editing
  `RideService`.
- **`PeakHourFareStrategy` composes a `FareStrategy`** rather than
  extending `DefaultFareStrategy`. It can wrap any current or future
  `FareStrategy` implementation, which a subclassing approach could not do
  as cleanly.
