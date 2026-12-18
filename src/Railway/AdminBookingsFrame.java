package Railway;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class AdminBookingsFrame extends JFrame {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"PNR", "User", "Train", "Route", "Date", "Passengers", "Total", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private List<BookingService.Booking> bookings;

    public AdminBookingsFrame() {
        super("All Railway Bookings");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton view = new JButton("View / Print Ticket");
        view.addActionListener(event -> showSelected());
        JButton cancel = new JButton("Cancel Booking");
        cancel.addActionListener(event -> cancelSelected());
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(event -> loadBookings());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(view);
        actions.add(cancel);
        actions.add(refresh);
        add(actions, BorderLayout.SOUTH);

        setSize(950, 420);
        setLocationRelativeTo(null);
        loadBookings();
    }

    private void loadBookings() {
        try {
            bookings = BookingService.listAll();
            model.setRowCount(0);
            for (BookingService.Booking booking : bookings) {
                model.addRow(new Object[]{booking.pnr, booking.username, booking.trainName,
                    booking.source + " to " + booking.destination, booking.journeyDate,
                    booking.passengerCount, "Rs. " + booking.totalFare, booking.status});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Database.explain(ex), "Booking Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private BookingService.Booking selectedBooking() {
        int row = table.getSelectedRow();
        if (row < 0 || bookings == null || row >= bookings.size()) {
            JOptionPane.showMessageDialog(this, "Select a booking first.");
            return null;
        }
        return bookings.get(row);
    }

    private void showSelected() {
        BookingService.Booking booking = selectedBooking();
        if (booking == null) {
            return;
        }
        new TicketDialog(this, BookingHistoryFrame.ticketText(booking)).setVisible(true);
    }

    private void cancelSelected() {
        BookingService.Booking booking = selectedBooking();
        if (booking == null) {
            return;
        }
        if (!"CONFIRMED".equals(booking.status)) {
            JOptionPane.showMessageDialog(this, "This ticket is already cancelled.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Cancel ticket " + booking.pnr + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            BookingService.cancel(null, booking.pnr);
            JOptionPane.showMessageDialog(this, "Booking cancelled and seats released.");
            loadBookings();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Database.explain(ex), "Cancellation Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
