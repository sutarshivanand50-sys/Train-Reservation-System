-- Optional SQLite schema reference. The application creates these tables
-- automatically on first run. This script intentionally contains no DROP
-- statements, so it will not delete existing data.

CREATE TABLE IF NOT EXISTS registration (
    name TEXT NOT NULL,
    username TEXT PRIMARY KEY,
    email TEXT,
    phone TEXT,
    password TEXT NOT NULL,
    role TEXT NOT NULL DEFAULT 'USER'
);

CREATE TABLE IF NOT EXISTS train (
    trainId TEXT PRIMARY KEY,
    trainName TEXT NOT NULL,
    startPlace TEXT NOT NULL,
    destinationPlace TEXT NOT NULL,
    Price TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS train_seats_availability (
    train_id TEXT NOT NULL,
    journey_date TEXT NOT NULL,
    class_code TEXT NOT NULL DEFAULT 'SL',
    total_seats INTEGER NOT NULL,
    available_seats INTEGER NOT NULL,
    PRIMARY KEY (train_id, journey_date, class_code),
    CHECK (available_seats >= 0 AND available_seats <= total_seats)
);

CREATE TABLE IF NOT EXISTS bookings (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    pnr TEXT NOT NULL UNIQUE,
    username TEXT NOT NULL,
    train_id TEXT NOT NULL,
    train_name TEXT NOT NULL,
    source TEXT NOT NULL,
    destination TEXT NOT NULL,
    journey_date TEXT NOT NULL,
    class_code TEXT NOT NULL,
    passenger_count INTEGER NOT NULL,
    base_fare INTEGER NOT NULL,
    total_fare INTEGER NOT NULL,
    status TEXT NOT NULL DEFAULT 'CONFIRMED',
    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS passengers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    booking_id INTEGER NOT NULL,
    name TEXT NOT NULL,
    age INTEGER NOT NULL,
    gender TEXT NOT NULL,
    seat_number TEXT NOT NULL,
    berth_preference TEXT NOT NULL,
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS seat_assignments (
    train_id TEXT NOT NULL,
    journey_date TEXT NOT NULL,
    class_code TEXT NOT NULL,
    seat_number TEXT NOT NULL,
    booking_id INTEGER NOT NULL,
    PRIMARY KEY (train_id, journey_date, class_code, seat_number)
);

CREATE TABLE IF NOT EXISTS reservation (
    reservationId INTEGER PRIMARY KEY AUTOINCREMENT,
    id TEXT NOT NULL,
    startPlace TEXT NOT NULL,
    destinationPlace TEXT NOT NULL,
    trainId TEXT NOT NULL,
    trainName TEXT NOT NULL,
    Price TEXT NOT NULL,
    Date TEXT NOT NULL,
    Ticket TEXT NOT NULL,
    Total TEXT NOT NULL
);
