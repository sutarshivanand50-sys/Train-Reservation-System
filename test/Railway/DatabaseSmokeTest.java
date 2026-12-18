package Railway;

import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class DatabaseSmokeTest {

    private DatabaseSmokeTest() {
    }

    public static void main(String[] args) throws Exception {
        require(Database.authenticate("Admin", "1234", "ADMIN"), "admin login");
        require(Database.authenticate("user", "user123", "USER"), "demo passenger login");
        require(!Database.authenticate("user", "user123", "ADMIN"), "role-based login");
        boolean pastJourneyRejected = false;
        try {
            BookingService.book("user", "12952", LocalDate.now().minusDays(1).toString(),
                    java.util.Collections.singletonList(
                            new BookingService.Passenger("Test Passenger", 30, "Other", "Lower")));
        } catch (IllegalArgumentException ex) {
            pastJourneyRejected = ex.getMessage().contains("past");
        }
        require(pastJourneyRejected, "past journey rejected by booking service");
        boolean invalidPassengerRejected = false;
        try {
            BookingService.book("user", "12952", LocalDate.now().plusDays(1).toString(),
                    java.util.Collections.singletonList(
                            new BookingService.Passenger(" ", 30, "Other", "Lower")));
        } catch (IllegalArgumentException ex) {
            invalidPassengerRejected = ex.getMessage().contains("Passenger 1");
        }
        require(invalidPassengerRejected, "invalid passenger rejected by booking service");
        try (Connection connection = Database.connect();
                PreparedStatement insert = connection.prepareStatement(
                        "INSERT OR IGNORE INTO registration "
                        + "(name, username, email, phone, password, role) VALUES (?, ?, ?, ?, ?, 'USER')")) {
            insert.setString(1, "Smoke Test");
            insert.setString(2, "smoke-test-user");
            insert.setString(3, "smoke@example.test");
            insert.setString(4, "0000000000");
            insert.setString(5, PasswordUtil.hash("smoke-password"));
            insert.executeUpdate();
        }
        require(Database.authenticate("smoke-test-user", "smoke-password", "USER"),
                "hashed account registration");
        try (Connection connection = Database.connect();
                PreparedStatement query = connection.prepareStatement(
                        "SELECT password FROM registration WHERE username=?")) {
            query.setString(1, "smoke-test-user");
            try (ResultSet result = query.executeQuery()) {
                require(result.next() && result.getString(1).startsWith("$2"),
                        "hashed password persistence");
            }
        }

        String date = LocalDate.now().plusDays(40).toString();
        List<BookingService.Passenger> passengers = new ArrayList<>();
        passengers.add(new BookingService.Passenger("Test Passenger", 35, "Other", "Lower"));
        passengers.add(new BookingService.Passenger("Second Passenger", 28, "Female", "Upper"));
        BookingService.Booking booking = BookingService.book("user", "12952", date, passengers);
        require(booking.pnr.startsWith("PNR"), "PNR generation");
        require(booking.passengerCount == 2, "passenger count");
        require(BookingService.availableSeats("12952", date) == 98, "seat decrement");
        require(booking.passengers.size() == 2, "passenger roster");
        require(!booking.passengers.get(0).seatNumber.equals(booking.passengers.get(1).seatNumber),
                "unique seats within booking");

        boolean rejected = false;
        try {
            BookingService.book("user", "12952", date, tooManyPassengers());
        } catch (IllegalArgumentException ex) {
            rejected = true;
        } catch (SQLException ex) {
            rejected = ex.getMessage().contains("Insufficient seats");
        }
        require(rejected, "seat limit");

        String fullDate = LocalDate.now().plusDays(41).toString();
        List<BookingService.Booking> batch = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            batch.add(BookingService.book("user", "12952", fullDate, sixPassengers()));
        }
        require(BookingService.availableSeats("12952", fullDate) == 4, "seat inventory decrement");
        java.util.Set<String> assignedSeats = new java.util.HashSet<>();
        for (BookingService.Booking batchBooking : batch) {
            for (BookingService.Passenger passenger : batchBooking.passengers) {
                require(assignedSeats.add(passenger.seatNumber), "unique seat across bookings");
            }
        }
        boolean overbookingRejected = false;
        try {
            BookingService.book("user", "12952", fullDate, sixPassengers());
        } catch (SQLException ex) {
            overbookingRejected = ex.getMessage().contains("Insufficient seats");
        }
        require(overbookingRejected, "overbooking prevention");
        for (BookingService.Booking batchBooking : batch) {
            BookingService.cancel("user", batchBooking.pnr);
        }
        require(BookingService.availableSeats("12952", fullDate) == 100, "batch seat restoration");

        String concurrentDate = LocalDate.now().plusDays(42).toString();
        ExecutorService writers = Executors.newFixedThreadPool(12);
        try {
            List<Future<BookingService.Booking>> concurrentBookings = new ArrayList<>();
            for (int i = 0; i < 30; i++) {
                final int passengerNumber = i;
                concurrentBookings.add(writers.submit(() -> BookingService.book("user", "12952",
                        concurrentDate, java.util.Collections.singletonList(
                                new BookingService.Passenger("Concurrent " + passengerNumber,
                                        30, "Other", "No preference")))));
            }
            java.util.Set<String> concurrentSeats = new java.util.HashSet<>();
            List<BookingService.Booking> completedBookings = new ArrayList<>();
            for (Future<BookingService.Booking> future : concurrentBookings) {
                BookingService.Booking concurrentBooking = future.get();
                completedBookings.add(concurrentBooking);
                require(concurrentSeats.add(concurrentBooking.passengers.get(0).seatNumber),
                        "unique seat with parallel bookings");
            }
            require(BookingService.availableSeats("12952", concurrentDate) == 70,
                    "parallel seat inventory");
            for (BookingService.Booking concurrentBooking : completedBookings) {
                BookingService.cancel("user", concurrentBooking.pnr);
            }
            require(BookingService.availableSeats("12952", concurrentDate) == 100,
                    "parallel booking cancellation");
        } finally {
            writers.shutdownNow();
        }

        boolean ownershipProtected = false;
        try {
            BookingService.cancel("another-user", booking.pnr);
        } catch (SQLException ex) {
            ownershipProtected = ex.getMessage().contains("own bookings");
        }
        require(ownershipProtected, "booking ownership");
        BookingService.cancel("user", booking.pnr);
        require(BookingService.availableSeats("12952", date) == 100, "seat restoration");
        System.out.println("Database smoke tests passed.");
    }

    private static List<BookingService.Passenger> tooManyPassengers() {
        List<BookingService.Passenger> passengers = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            passengers.add(new BookingService.Passenger("Passenger " + i, 30, "Other", "No preference"));
        }
        return passengers;
    }

    private static List<BookingService.Passenger> sixPassengers() {
        List<BookingService.Passenger> passengers = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            passengers.add(new BookingService.Passenger("Passenger " + i, 30, "Other", "No preference"));
        }
        return passengers;
    }

    private static void require(boolean condition, String check) {
        if (!condition) {
            throw new IllegalStateException("Failed check: " + check);
        }
    }
}
