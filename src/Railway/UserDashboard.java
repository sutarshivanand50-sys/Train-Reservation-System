package Railway;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class UserDashboard extends JFrame {

    private final String username;
    private final JLabel summary = new JLabel("Loading bookings...");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"PNR", "Train", "Route", "Date", "Passengers", "Total", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public UserDashboard(String username) {
        super("Railway Reservation - Passenger Dashboard");
        this.username = username;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));

        JLabel heading = new JLabel("Welcome, " + username);
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        JPanel top = new JPanel(new BorderLayout());
        top.add(heading, BorderLayout.NORTH);
        top.add(summary, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        JButton search = new JButton("Search & Book Trains");
        search.addActionListener(event -> new Reservation(username).setVisible(true));
        JButton bookings = new JButton("My Bookings / Cancel / Print");
        bookings.addActionListener(event -> new BookingHistoryFrame(username).setVisible(true));
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(event -> refreshBookings());
        JButton logout = new JButton("Log Out");
        logout.addActionListener(event -> {
            dispose();
            new Home().setVisible(true);
        });

        JPanel actions = new JPanel(new GridLayout(1, 4, 8, 8));
        actions.add(search);
        actions.add(bookings);
        actions.add(refresh);
        actions.add(logout);
        add(actions, BorderLayout.SOUTH);
        setSize(900, 520);
        setLocationRelativeTo(null);
        refreshBookings();
    }

    private void refreshBookings() {
        try {
            List<BookingService.Booking> bookings = BookingService.listForUser(username);
            tableModel.setRowCount(0);
            int confirmed = 0;
            int cancelled = 0;
            for (BookingService.Booking booking : bookings) {
                tableModel.addRow(new Object[]{booking.pnr, booking.trainName,
                    booking.source + " to " + booking.destination, booking.journeyDate,
                    booking.passengerCount, "Rs. " + booking.totalFare, booking.status});
                if ("CONFIRMED".equals(booking.status)) {
                    confirmed++;
                } else {
                    cancelled++;
                }
            }
            summary.setText("Total bookings: " + bookings.size() + "   |   Confirmed: "
                    + confirmed + "   |   Cancelled: " + cancelled);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Error",
                    JOptionPane.ERROR_MESSAGE);
            summary.setText("Could not load bookings.");
        }
    }
}
