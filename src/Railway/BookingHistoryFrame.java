package Railway;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class BookingHistoryFrame extends JFrame {

    private final String username;
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"PNR", "Train", "From", "To", "Travel Date", "Class",
                "Passengers", "Total Fare", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private List<BookingService.Booking> bookings;

    public BookingHistoryFrame(String username) {
        super("My Railway Bookings");
        this.username = username;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton view = new JButton("View / Print Ticket");
        view.addActionListener(event -> showSelected());
        JButton cancel = new JButton("Cancel Selected Ticket");
        cancel.addActionListener(event -> cancelSelected());
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(event -> loadBookings());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(view);
        buttons.add(cancel);
        buttons.add(refresh);
        add(buttons, BorderLayout.SOUTH);

        setSize(950, 420);
        setLocationRelativeTo(null);
        loadBookings();
    }

    private void loadBookings() {
        try {
            bookings = BookingService.listForUser(username);
            model.setRowCount(0);
            for (BookingService.Booking booking : bookings) {
                model.addRow(new Object[]{booking.pnr, booking.trainName, booking.source,
                    booking.destination, booking.journeyDate, booking.classCode,
                    booking.passengerCount, "Rs. " + booking.totalFare, booking.status});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Database.explain(ex), "Booking Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private BookingService.Booking selectedFromModel() {
        int row = table.getSelectedRow();
        if (row < 0 || bookings == null || row >= bookings.size()) {
            JOptionPane.showMessageDialog(this, "Select a booking first.");
            return null;
        }
        return bookings.get(row);
    }

    private void showSelected() {
        BookingService.Booking booking = selectedFromModel();
        if (booking == null) {
            return;
        }
        TicketDialog dialog = new TicketDialog(this,
                ticketText(booking));
        dialog.setVisible(true);
    }

    private void cancelSelected() {
        BookingService.Booking booking = selectedFromModel();
        if (booking == null) {
            return;
        }
        if (!"CONFIRMED".equals(booking.status)) {
            JOptionPane.showMessageDialog(this, "This ticket is already cancelled.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Cancel ticket " + booking.pnr + "?", "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            BookingService.cancel(username, booking.pnr);
            JOptionPane.showMessageDialog(this, "Ticket cancelled and seats released.");
            loadBookings();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Database.explain(ex), "Cancellation Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    static String ticketText(BookingService.Booking booking) {
        String date = booking.journeyDate;
        try {
            date = new SimpleDateFormat("dd-MM-yyyy").format(
                    new SimpleDateFormat("yyyy-MM-dd").parse(date));
        } catch (ParseException ignored) {
        }
        return String.format(
                "RAILWAY RESERVATION SYSTEM%n"
                + "========================================%n"
                + "PNR          : %s%n"
                + "Passenger ID : %s%n"
                + "Train        : %s (%s)%n"
                + "From         : %s%n"
                + "To           : %s%n"
                + "Travel date  : %s%n"
                + "Class        : %s%n"
                + "Passengers   : %d%n"
                + "Fare/ticket  : Rs. %d%n"
                + "Total fare   : Rs. %d%n"
                + "Status       : %s%n"
                + "========================================%n"
                + "Please keep this ticket for your journey.",
                booking.pnr, booking.username, booking.trainName, booking.trainId,
                booking.source, booking.destination, date, booking.classCode,
                booking.passengerCount, booking.fare, booking.totalFare, booking.status)
                + passengerText(booking);
    }

    static String passengerText(BookingService.Booking booking) {
        StringBuilder text = new StringBuilder("\nPassenger details:\n");
        for (int i = 0; i < booking.passengers.size(); i++) {
            BookingService.Passenger passenger = booking.passengers.get(i);
            text.append(i + 1).append(". ").append(passenger.name)
                    .append(", age ").append(passenger.age)
                    .append(", ").append(passenger.gender)
                    .append(", seat ").append(passenger.seatNumber)
                    .append(", berth ").append(passenger.berthPreference).append('\n');
        }
        return text.toString();
    }
}
