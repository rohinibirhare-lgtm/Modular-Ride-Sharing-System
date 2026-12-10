package com.airtribe.ridewise;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.exception.RideNotFoundException;
import com.airtribe.ridewise.exception.RiderNotFoundException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.service.DriverService;
import com.airtribe.ridewise.service.RideService;
import com.airtribe.ridewise.service.RiderService;
import com.airtribe.ridewise.strategy.DefaultFareStrategy;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.LeastActiveDriverStrategy;
import com.airtribe.ridewise.strategy.NearestDriverStrategy;
import com.airtribe.ridewise.strategy.PeakHourFareStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;

import java.util.List;
import java.util.Scanner;

/**
 * Console entry point. Main talks to the service layer only - it never
 * touches strategy internals directly except to wire dependencies at
 * start-up, and never bypasses a service to reach a model object's
 * internals.
 */
public class Main {

    private static final RiderService riderService = new RiderService();
    private static final DriverService driverService = new DriverService();

    private static final RideMatchingStrategy DEFAULT_MATCHING_STRATEGY = new NearestDriverStrategy();
    private static final FareStrategy DEFAULT_FARE_STRATEGY = new PeakHourFareStrategy(new DefaultFareStrategy());

    private static final RideService rideService =
            new RideService(DEFAULT_MATCHING_STRATEGY, DEFAULT_FARE_STRATEGY);

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   Welcome to RideWise - Ride Sharing System");
        System.out.println("=========================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        addRider();
                        break;
                    case "2":
                        addDriver();
                        break;
                    case "3":
                        viewAvailableDrivers();
                        break;
                    case "4":
                        requestRide();
                        break;
                    case "5":
                        completeRide();
                        break;
                    case "6":
                        viewRides();
                        break;
                    case "7":
                        cancelRide();
                        break;
                    case "8":
                        chooseMatchingStrategy();
                        break;
                    case "9":
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }

        System.out.println("Thank you for using RideWise. Goodbye!");
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("------ MAIN MENU ------");
        System.out.println("1. Add Rider");
        System.out.println("2. Add Driver");
        System.out.println("3. View Available Drivers");
        System.out.println("4. Request Ride");
        System.out.println("5. Complete Ride");
        System.out.println("6. View Rides");
        System.out.println("7. Cancel Ride");
        System.out.println("8. Change Driver Matching Strategy");
        System.out.println("9. Exit");
        System.out.print("Choose an option: ");
    }

    private static void addRider() {
        System.out.print("Enter rider name: ");
        String name = scanner.nextLine().trim();
        Location location = readLocation();
        Rider rider = riderService.registerRider(name, location);
        System.out.println("Rider registered successfully: " + rider);
    }
 
    private static void addDriver() {
        System.out.print("Enter driver name: ");
        String name = scanner.nextLine().trim();
        Location location = readLocation();
        VehicleType vehicleType = readVehicleType();
        Driver driver = driverService.registerDriver(name, location, vehicleType);
        System.out.println("Driver registered successfully: " + driver);
    }

    private static void viewAvailableDrivers() {
        List<Driver> available = driverService.getAvailableDrivers();
        if (available.isEmpty()) {
            System.out.println("No drivers are currently available.");
            return;
        }
        System.out.println("Available drivers:");
        for (Driver driver : available) {
            System.out.println("  " + driver);
        }
    }

    private static void requestRide() {
        System.out.print("Enter rider ID: ");
        String riderId = scanner.nextLine().trim();

        Rider rider;
        try {
            rider = riderService.getRiderById(riderId);
        } catch (RiderNotFoundException e) {
            System.out.println(e.getMessage());
            return;
        }

        System.out.print("Enter trip distance (km): ");
        double distance = readDouble();

        List<Driver> availableDrivers = driverService.getAvailableDrivers();
        try {
            Ride ride = rideService.requestRide(rider, distance, availableDrivers);
            System.out.println("Ride requested and assigned successfully: " + ride);
        } catch (NoDriverAvailableException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void completeRide() {
        System.out.print("Enter ride ID to complete: ");
        String rideId = scanner.nextLine().trim();
        try {
            FareReceipt receipt = rideService.completeRide(rideId);
            System.out.println("Ride completed. " + receipt);
        } catch (RideNotFoundException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void cancelRide() {
        System.out.print("Enter ride ID to cancel: ");
        String rideId = scanner.nextLine().trim();
        try {
            rideService.cancelRide(rideId);
            System.out.println("Ride " + rideId + " cancelled successfully.");
        } catch (RideNotFoundException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void viewRides() {
        if (rideService.getAllRides().isEmpty()) {
            System.out.println("No rides have been recorded yet.");
            return;
        }
        System.out.println("All rides:");
        for (Ride ride : rideService.getAllRides()) {
            System.out.println("  " + ride);
        }
    }

    private static void chooseMatchingStrategy() {
        System.out.println("Select driver matching strategy:");
        System.out.println("  1. Nearest Driver");
        System.out.println("  2. Least Active Driver");
        System.out.print("Choice: ");
        String choice = scanner.nextLine().trim();
        if ("1".equals(choice)) {
            rideService.setMatchingStrategy(new NearestDriverStrategy());
            System.out.println("Matching strategy set to: Nearest Driver");
        } else if ("2".equals(choice)) {
            rideService.setMatchingStrategy(new LeastActiveDriverStrategy());
            System.out.println("Matching strategy set to: Least Active Driver");
        } else {
            System.out.println("Invalid choice. Strategy unchanged.");
        }
    }

    private static Location readLocation() {
        double x = readDoublePrompt("Enter location X coordinate: ");
        double y = readDoublePrompt("Enter location Y coordinate: ");
        return new Location(x, y);
    }

    private static VehicleType readVehicleType() {
        System.out.println("Select vehicle type:");
        System.out.println("  1. BIKE");
        System.out.println("  2. AUTO");
        System.out.println("  3. CAR");
        System.out.print("Choice: ");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                return VehicleType.BIKE;
            case "2":
                return VehicleType.AUTO;
            case "3":
                return VehicleType.CAR;
            default:
                System.out.println("Invalid choice, defaulting to CAR.");
                return VehicleType.CAR;
        }
    }

    private static double readDoublePrompt(String prompt) {
        System.out.print(prompt);
        return readDouble();
    }

    private static double readDouble() {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.print("Invalid number, please try again: ");
            }
        }
    }
}
