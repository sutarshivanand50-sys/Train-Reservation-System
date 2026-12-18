package Railway;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import org.sqlite.SQLiteConfig;

public final class Database {

    private static final String URL = System.getProperty(
            "railway.db.url", "jdbc:sqlite:railway_reservation_system.db");
    private static boolean initialized;

    private Database() {
    }

    public static synchronized Connection connect() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("SQLite JDBC driver is missing from the lib folder.", ex);
        }

        SQLiteConfig config = new SQLiteConfig();
        config.setBusyTimeout(15000);
        config.setJournalMode(SQLiteConfig.JournalMode.WAL);
        config.setTransactionMode(SQLiteConfig.TransactionMode.IMMEDIATE);
        config.enforceForeignKeys(true);
        Connection connection = config.createConnection(URL);
        if (!initialized) {
            initialize(connection);
            initialized = true;
        }
        return connection;
    }

    private static void initialize(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS registration ("
                    + "name TEXT NOT NULL, username TEXT PRIMARY KEY, email TEXT, "
                    + "phone TEXT, password TEXT NOT NULL, role TEXT NOT NULL DEFAULT 'USER')");
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS train ("
                    + "trainId TEXT PRIMARY KEY, trainName TEXT NOT NULL, "
                    + "startPlace TEXT NOT NULL, destinationPlace TEXT NOT NULL, "
                    + "Price TEXT NOT NULL)");
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS train_seats_availability ("
                    + "train_id TEXT NOT NULL, journey_date TEXT NOT NULL, "
                    + "class_code TEXT NOT NULL DEFAULT 'SL', total_seats INTEGER NOT NULL, "
                    + "available_seats INTEGER NOT NULL, "
                    + "PRIMARY KEY (train_id, journey_date, class_code), "
                    + "CHECK (available_seats >= 0 AND available_seats <= total_seats))");
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS bookings ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, pnr TEXT NOT NULL UNIQUE, "
                    + "username TEXT NOT NULL, train_id TEXT NOT NULL, train_name TEXT NOT NULL, "
                    + "source TEXT NOT NULL, destination TEXT NOT NULL, journey_date TEXT NOT NULL, "
                    + "class_code TEXT NOT NULL, passenger_count INTEGER NOT NULL, "
                    + "base_fare INTEGER NOT NULL, total_fare INTEGER NOT NULL, "
                    + "status TEXT NOT NULL DEFAULT 'CONFIRMED', created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)");
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS passengers ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, booking_id INTEGER NOT NULL, "
                    + "name TEXT NOT NULL, age INTEGER NOT NULL, gender TEXT NOT NULL, "
                    + "seat_number TEXT NOT NULL, berth_preference TEXT NOT NULL, "
                    + "FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE)");
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS seat_assignments ("
                    + "train_id TEXT NOT NULL, journey_date TEXT NOT NULL, "
                    + "class_code TEXT NOT NULL, seat_number TEXT NOT NULL, booking_id INTEGER NOT NULL, "
                    + "PRIMARY KEY (train_id, journey_date, class_code, seat_number))");
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS reservation ("
                    + "reservationId INTEGER PRIMARY KEY AUTOINCREMENT, id TEXT NOT NULL, "
                    + "startPlace TEXT NOT NULL, destinationPlace TEXT NOT NULL, "
                    + "trainId TEXT NOT NULL, trainName TEXT NOT NULL, Price TEXT NOT NULL, "
                    + "Date TEXT NOT NULL, Ticket TEXT NOT NULL, Total TEXT NOT NULL)");
            addColumnIfMissing(connection, "registration", "role",
                    "ALTER TABLE registration ADD COLUMN role TEXT NOT NULL DEFAULT 'USER'");
            statement.executeUpdate(
                    "UPDATE registration SET role='ADMIN' WHERE username='Admin'");
            try (PreparedStatement seedUser = connection.prepareStatement(
                    "INSERT OR IGNORE INTO registration "
                    + "(name, username, email, phone, password, role) VALUES (?, ?, ?, ?, ?, ?)")) {
                seedUser.setString(1, "Demo Passenger");
                seedUser.setString(2, "user");
                seedUser.setString(3, "user@example.com");
                seedUser.setString(4, "");
                seedUser.setString(5, PasswordUtil.hash("user123"));
                seedUser.setString(6, "USER");
                seedUser.executeUpdate();
                seedUser.setString(1, "System Administrator");
                seedUser.setString(2, "Admin");
                seedUser.setString(3, "admin@railway.com");
                seedUser.setString(5, PasswordUtil.hash("1234"));
                seedUser.setString(6, "ADMIN");
                seedUser.executeUpdate();
            }
            statement.executeUpdate(
                    "INSERT OR IGNORE INTO train "
                    + "(trainId, trainName, startPlace, destinationPlace, Price) VALUES "
                    + "('1001', 'Southern Express', 'Chennai', 'Bengaluru', '450'), "
                    + "('1002', 'Southern Return', 'Bengaluru', 'Chennai', '450'), "
                    + "('2001', 'National Express', 'Delhi', 'Mumbai', '750'), "
                    + "('2002', 'Western Return', 'Mumbai', 'Delhi', '750'), "
                    + "('12952', 'Mumbai Rajdhani Express', 'New Delhi', 'Mumbai Central', '2150'), "
                    + "('12002', 'Bhopal Shatabdi Express', 'New Delhi', 'Bhopal Jn', '1250'), "
                    + "('22436', 'Vande Bharat Express', 'New Delhi', 'Varanasi Jn', '1750'), "
                    + "('12626', 'Kerala Express', 'New Delhi', 'Thiruvananthapuram', '2450'), "
                    + "('12301', 'Howrah Rajdhani Express', 'Howrah Jn', 'New Delhi', '2200'), "
                    + "('12840', 'Howrah Mail', 'Chennai Central', 'Howrah Jn', '1650')");
        } catch (SQLException ex) {
            throw new SQLException("Could not initialize the local railway database.", ex);
        }
    }

    private static void addColumnIfMissing(Connection connection, String table, String column,
            String alterSql) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet columns = statement.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (columns.next()) {
                if (column.equalsIgnoreCase(columns.getString("name"))) {
                    return;
                }
            }
        }
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(alterSql);
        }
    }

    public static boolean authenticate(String username, String password, String role) throws SQLException {
        try (Connection connection = connect();
                java.sql.PreparedStatement statement = connection.prepareStatement(
                        "SELECT password, role FROM registration WHERE username=?")) {
            statement.setString(1, username.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next() || !role.equalsIgnoreCase(result.getString("role"))) {
                    return false;
                }
                String stored = result.getString("password");
                if (!PasswordUtil.matches(password, stored)) {
                    return false;
                }
                if (!stored.startsWith("$2")) {
                    try (java.sql.PreparedStatement update = connection.prepareStatement(
                            "UPDATE registration SET password=? WHERE username=?")) {
                        update.setString(1, PasswordUtil.hash(password));
                        update.setString(2, username.trim());
                        update.executeUpdate();
                    }
                }
                return true;
            }
        }
    }

    public static String explain(SQLException exception) {
        String message = exception.getMessage();
        if (exception.getErrorCode() == 5 || exception.getErrorCode() == 6
                || (message != null && (message.toLowerCase().contains("database is locked")
                || message.toLowerCase().contains("database is busy")))) {
            return "The local database is busy with another operation. SQLite now waits up to 15 "
                    + "seconds for other bookings to finish. Close any other app window or database "
                    + "viewer using this file, then retry. Your reservation was not confirmed.";
        }
        return message == null ? "Database operation failed." : message;
    }
}
