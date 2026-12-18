package Railway;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class BookingService {

    private BookingService() {
    }

    public static final class Booking {
        public int id;
        public String pnr;
        public String username;
        public String trainId;
        public String trainName;
        public String source;
        public String destination;
        public String journeyDate;
        public String classCode;
        public int passengerCount;
        public int fare;
        public int totalFare;
        public String status;
        public final List<Passenger> passengers = new ArrayList<>();
    }

    public static final class Passenger {
        public final String name;
        public final int age;
        public final String gender;
        public final String berthPreference;
        public final String seatNumber;

        public Passenger(String name, int age, String gender, String berthPreference) {
            this(name, age, gender, berthPreference, "");
        }

        public Passenger(String name, int age, String gender, String berthPreference,
                String seatNumber) {
            this.name = name;
            this.age = age;
            this.gender = gender;
            this.berthPreference = berthPreference;
            this.seatNumber = seatNumber;
        }
    }

    public static Booking book(String username, String trainId, String journeyDate,
            List<Passenger> passengers) throws SQLException {
        if (username == null || username.trim().isEmpty()
                || trainId == null || trainId.trim().isEmpty()) {
            throw new IllegalArgumentException("Sign in and select a train before booking.");
        }
        if (journeyDate == null) {
            throw new IllegalArgumentException("Select a valid journey date.");
        }
        try {
            if (LocalDate.parse(journeyDate).isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Journey date cannot be in the past.");
            }
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Journey date must use yyyy-MM-dd format.", ex);
        }
        if (passengers == null) {
            throw new IllegalArgumentException("Enter passenger details before booking.");
        }
        int passengerCount = passengers.size();
        if (passengerCount < 1 || passengerCount > 6) {
            throw new IllegalArgumentException("Bookings must contain 1 to 6 passengers.");
        }
        List<Passenger> validatedPassengers = new ArrayList<>();
        for (int i = 0; i < passengers.size(); i++) {
            Passenger passenger = passengers.get(i);
            if (passenger == null || passenger.name == null || passenger.name.trim().isEmpty()
                    || passenger.age < 1 || passenger.age > 120
                    || passenger.gender == null || passenger.gender.trim().isEmpty()
                    || passenger.berthPreference == null || passenger.berthPreference.trim().isEmpty()) {
                throw new IllegalArgumentException("Enter valid name, age, gender, and berth details "
                        + "for Passenger " + (i + 1) + ".");
            }
            validatedPassengers.add(new Passenger(passenger.name.trim(), passenger.age,
                    passenger.gender.trim(), passenger.berthPreference.trim()));
        }
        username = username.trim();
        trainId = trainId.trim();

        try (Connection connection = Database.connect()) {
            connection.setAutoCommit(false);
            try {
                String trainName;
                String source;
                String destination;
                int fare;
                try (PreparedStatement query = connection.prepareStatement(
                        "SELECT trainName, startPlace, destinationPlace, Price FROM train WHERE trainId=?")) {
                    query.setString(1, trainId);
                    try (ResultSet result = query.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("The selected train no longer exists.");
                        }
                        trainName = result.getString("trainName");
                        source = result.getString("startPlace");
                        destination = result.getString("destinationPlace");
                        try {
                            fare = Integer.parseInt(result.getString("Price"));
                        } catch (NumberFormatException ex) {
                            throw new SQLException("The selected train has an invalid fare.", ex);
                        }
                        if (fare < 1) {
                            throw new SQLException("The selected train has an invalid fare.");
                        }
                    }
                }

                try (PreparedStatement insertInventory = connection.prepareStatement(
                        "INSERT OR IGNORE INTO train_seats_availability "
                        + "(train_id, journey_date, class_code, total_seats, available_seats) "
                        + "VALUES (?, ?, 'SL', 100, 100)")) {
                    insertInventory.setString(1, trainId);
                    insertInventory.setString(2, journeyDate);
                    insertInventory.executeUpdate();
                }

                try (PreparedStatement reserveSeats = connection.prepareStatement(
                        "UPDATE train_seats_availability SET available_seats=available_seats-? "
                        + "WHERE train_id=? AND journey_date=? AND class_code='SL' AND available_seats>=?")) {
                    reserveSeats.setInt(1, passengerCount);
                    reserveSeats.setString(2, trainId);
                    reserveSeats.setString(3, journeyDate);
                    reserveSeats.setInt(4, passengerCount);
                    if (reserveSeats.executeUpdate() != 1) {
                        int available = availableSeats(connection, trainId, journeyDate);
                        throw new SQLException("Insufficient seats available. Only " + available + " seat(s) remain.");
                    }
                }

                Booking booking = new Booking();
                booking.pnr = "PNR" + UUID.randomUUID().toString().replace("-", "")
                        .substring(0, 8).toUpperCase();
                booking.username = username;
                booking.trainId = trainId;
                booking.trainName = trainName;
                booking.source = source;
                booking.destination = destination;
                booking.journeyDate = journeyDate;
                booking.classCode = "SL";
                booking.passengerCount = passengerCount;
                booking.fare = fare;
                booking.totalFare = Math.multiplyExact(fare, passengerCount);
                booking.status = "CONFIRMED";

                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO bookings (pnr, username, train_id, train_name, source, destination, "
                        + "journey_date, class_code, passenger_count, base_fare, total_fare) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                    insert.setString(1, booking.pnr);
                    insert.setString(2, username);
                    insert.setString(3, trainId);
                    insert.setString(4, trainName);
                    insert.setString(5, source);
                    insert.setString(6, destination);
                    insert.setString(7, journeyDate);
                    insert.setString(8, booking.classCode);
                    insert.setInt(9, passengerCount);
                    insert.setInt(10, fare);
                    insert.setInt(11, booking.totalFare);
                    insert.executeUpdate();
                }

                try (Statement statement = connection.createStatement();
                        ResultSet generated = statement.executeQuery("SELECT last_insert_rowid()")) {
                    if (!generated.next()) {
                        throw new SQLException("Could not retrieve the new booking ID.");
                    }
                    booking.id = generated.getInt(1);
                }

                java.util.Set<Integer> occupiedSeats = new java.util.HashSet<>();
                try (PreparedStatement query = connection.prepareStatement(
                        "SELECT seat_number FROM seat_assignments "
                        + "WHERE train_id=? AND journey_date=? AND class_code=?")) {
                    query.setString(1, trainId);
                    query.setString(2, journeyDate);
                    query.setString(3, booking.classCode);
                    try (ResultSet result = query.executeQuery()) {
                        while (result.next()) {
                            occupiedSeats.add(Integer.parseInt(
                                    result.getString(1).substring(result.getString(1).lastIndexOf('-') + 1)));
                        }
                    }
                }

                for (int i = 0; i < passengerCount; i++) {
                    int seat = 1;
                    while (occupiedSeats.contains(seat)) {
                        seat++;
                    }
                    occupiedSeats.add(seat);
                    String seatNumber = "S1-" + seat;
                    try (PreparedStatement assignment = connection.prepareStatement(
                            "INSERT INTO seat_assignments "
                            + "(train_id, journey_date, class_code, seat_number, booking_id) "
                            + "VALUES (?, ?, ?, ?, ?)")) {
                        assignment.setString(1, trainId);
                        assignment.setString(2, journeyDate);
                        assignment.setString(3, booking.classCode);
                        assignment.setString(4, seatNumber);
                        assignment.setInt(5, booking.id);
                        assignment.executeUpdate();
                    }
                    try (PreparedStatement passenger = connection.prepareStatement(
                            "INSERT INTO passengers (booking_id, name, age, gender, seat_number, berth_preference) "
                            + "VALUES (?, ?, ?, ?, ?, ?)")) {
                        passenger.setInt(1, booking.id);
                        passenger.setString(2, validatedPassengers.get(i).name);
                        passenger.setInt(3, validatedPassengers.get(i).age);
                        passenger.setString(4, validatedPassengers.get(i).gender);
                        passenger.setString(5, seatNumber);
                        passenger.setString(6, validatedPassengers.get(i).berthPreference);
                        passenger.executeUpdate();
                    }
                }

                try (PreparedStatement legacy = connection.prepareStatement(
                        "INSERT INTO reservation (id,startPlace,destinationPlace,trainId,trainName,"
                        + "Price,Date,Ticket,Total) VALUES (?,?,?,?,?,?,?,?,?)")) {
                    legacy.setString(1, username);
                    legacy.setString(2, source);
                    legacy.setString(3, destination);
                    legacy.setString(4, trainId);
                    legacy.setString(5, trainName);
                    legacy.setString(6, String.valueOf(fare));
                    legacy.setString(7, journeyDate);
                    legacy.setString(8, String.valueOf(passengerCount));
                    legacy.setString(9, String.valueOf(booking.totalFare));
                    legacy.executeUpdate();
                }

                loadPassengers(connection, booking);
                connection.commit();
                return booking;
            } catch (Exception ex) {
                connection.rollback();
                if (ex instanceof SQLException) {
                    throw (SQLException) ex;
                }
                if (ex instanceof IllegalArgumentException) {
                    throw (IllegalArgumentException) ex;
                }
                throw new SQLException("Could not complete the booking.", ex);
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public static List<Booking> listForUser(String username) throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        try (Connection connection = Database.connect();
                PreparedStatement query = connection.prepareStatement(
                        "SELECT * FROM bookings WHERE username=? ORDER BY id DESC")) {
            query.setString(1, username);
            try (ResultSet result = query.executeQuery()) {
                while (result.next()) {
                    Booking booking = readBooking(result);
                    loadPassengers(connection, booking);
                    bookings.add(booking);
                }
            }
        }
        return bookings;
    }

    public static List<Booking> listAll() throws SQLException {
        List<Booking> bookings = new ArrayList<>();
        try (Connection connection = Database.connect();
                PreparedStatement query = connection.prepareStatement(
                        "SELECT * FROM bookings ORDER BY id DESC");
                ResultSet result = query.executeQuery()) {
            while (result.next()) {
                Booking booking = readBooking(result);
                loadPassengers(connection, booking);
                bookings.add(booking);
            }
        }
        return bookings;
    }

    public static void cancel(String username, String pnr) throws SQLException {
        try (Connection connection = Database.connect()) {
            connection.setAutoCommit(false);
            try {
                Booking booking;
                try (PreparedStatement query = connection.prepareStatement(
                        "SELECT * FROM bookings WHERE pnr=?")) {
                    query.setString(1, pnr);
                    try (ResultSet result = query.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("No booking was found for that PNR.");
                        }
                        booking = readBooking(result);
                        loadPassengers(connection, booking);
                    }
                }

                if (username != null && !booking.username.equals(username)) {
                    throw new SQLException("You can only cancel your own bookings.");
                }
                if (!"CONFIRMED".equals(booking.status)) {
                    throw new SQLException("This ticket is already cancelled.");
                }

                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE bookings SET status='CANCELLED' WHERE id=? AND status='CONFIRMED'")) {
                    update.setInt(1, booking.id);
                    if (update.executeUpdate() != 1) {
                        throw new SQLException("This ticket could not be cancelled.");
                    }
                }
                try (PreparedStatement restore = connection.prepareStatement(
                        "UPDATE train_seats_availability SET available_seats="
                        + "MIN(total_seats, available_seats+?) "
                        + "WHERE train_id=? AND journey_date=? AND class_code=?")) {
                    restore.setInt(1, booking.passengerCount);
                    restore.setString(2, booking.trainId);
                    restore.setString(3, booking.journeyDate);
                    restore.setString(4, booking.classCode);
                    if (restore.executeUpdate() != 1) {
                        throw new SQLException("Seat inventory is missing; cancellation was not completed.");
                    }
                }
                try (PreparedStatement releaseSeats = connection.prepareStatement(
                        "DELETE FROM seat_assignments WHERE booking_id=?")) {
                    releaseSeats.setInt(1, booking.id);
                    releaseSeats.executeUpdate();
                }
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public static int availableSeats(String trainId, String journeyDate) throws SQLException {
        try (Connection connection = Database.connect()) {
            ensureInventory(connection, trainId, journeyDate);
            return availableSeats(connection, trainId, journeyDate);
        }
    }

    private static void ensureInventory(Connection connection, String trainId, String journeyDate)
            throws SQLException {
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT OR IGNORE INTO train_seats_availability "
                + "(train_id, journey_date, class_code, total_seats, available_seats) "
                + "VALUES (?, ?, 'SL', 100, 100)")) {
            insert.setString(1, trainId);
            insert.setString(2, journeyDate);
            insert.executeUpdate();
        }
    }

    private static int availableSeats(Connection connection, String trainId, String journeyDate)
            throws SQLException {
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT available_seats FROM train_seats_availability "
                + "WHERE train_id=? AND journey_date=? AND class_code='SL'")) {
            query.setString(1, trainId);
            query.setString(2, journeyDate);
            try (ResultSet result = query.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }

    private static Booking readBooking(ResultSet result) throws SQLException {
        Booking booking = new Booking();
        booking.id = result.getInt("id");
        booking.pnr = result.getString("pnr");
        booking.username = result.getString("username");
        booking.trainId = result.getString("train_id");
        booking.trainName = result.getString("train_name");
        booking.source = result.getString("source");
        booking.destination = result.getString("destination");
        booking.journeyDate = result.getString("journey_date");
        booking.classCode = result.getString("class_code");
        booking.passengerCount = result.getInt("passenger_count");
        booking.fare = result.getInt("base_fare");
        booking.totalFare = result.getInt("total_fare");
        booking.status = result.getString("status");
        return booking;
    }

    private static void loadPassengers(Connection connection, Booking booking) throws SQLException {
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT name, age, gender, berth_preference, seat_number FROM passengers "
                + "WHERE booking_id=? ORDER BY id")) {
            query.setInt(1, booking.id);
            try (ResultSet result = query.executeQuery()) {
                while (result.next()) {
                    booking.passengers.add(new Passenger(result.getString("name"),
                            result.getInt("age"), result.getString("gender"),
                            result.getString("berth_preference"), result.getString("seat_number")));
                }
            }
        }
    }
}
