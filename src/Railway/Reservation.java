/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Railway;

import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

/**
 *
 * @author Rahul Vijayan
 */
public class Reservation extends javax.swing.JFrame {

    /**
     * Creates new form Reservation
     */
    public Reservation() {
        initComponents();
        date.setDate(new java.util.Date());
        seatStatus = new javax.swing.JLabel("Select a route and date to check seats.");
        seatStatus.setFont(new java.awt.Font("Times New Roman", 1, 16));
        seatStatus.setForeground(new java.awt.Color(0, 0, 120));
        getContentPane().add(seatStatus);
        seatStatus.setBounds(520, 285, 420, 30);
        trainid.setEditable(false);
        trainname.setEditable(false);
        price.setEditable(false);
        LoadStartPlace();
        LoadDestinationPlace();
        start.addActionListener(event -> clearSelectedTrain());
        destination.addActionListener(event -> clearSelectedTrain());
        date.addPropertyChangeListener("date", event -> clearSelectedTrain());
    }

    public Reservation(String username) {
        this();
        userid.setText(username);
        userid.setEditable(false);
    }
    
    
    public void LoadStartPlace()
    {
        loadPlaces(start, "SELECT DISTINCT startPlace FROM train ORDER BY startPlace");
    }
    
    
    public void LoadDestinationPlace()
    {
        loadPlaces(destination, "SELECT DISTINCT destinationPlace FROM train ORDER BY destinationPlace");
    }
    
    private void loadPlaces(javax.swing.JComboBox<String> field, String sql) {
        field.removeAllItems();
        try (Connection connection = Database.connect();
                PreparedStatement query = connection.prepareStatement(sql);
                ResultSet result = query.executeQuery()) {
            while (result.next()) {
                field.addItem(result.getString(1));
            }
        } catch (SQLException ex) {
            Logger.getLogger(Reservation.class.getName()).log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this, Database.explain(ex), "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static final class TrainOption {
        private final String id;
        private final String name;
        private final String fare;

        private TrainOption(String id, String name, String fare) {
            this.id = id;
            this.name = name;
            this.fare = fare;
        }

        @Override
        public String toString() {
            return id + " - " + name + " (Rs. " + fare + ")";
        }
    }

    private String searchedSource;
    private String searchedDestination;
    private String searchedDate;

    private void clearSelectedTrain() {
        trainid.setText("");
        trainname.setText("");
        price.setText("");
        searchedSource = null;
        searchedDestination = null;
        searchedDate = null;
        if (seatStatus != null) {
            seatStatus.setText("Search again to check seats for this route and date.");
        }
    }
    
    public void load()
    {
        clearSelectedTrain();
        if (start.getSelectedItem() == null || destination.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No train routes are available.");
            return;
        }
        String StartPlace = start.getSelectedItem().toString();
        String DestinationPlace = destination.getSelectedItem().toString();
        if (date.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Select a travel date first.");
            return;
        }
        String journeyDate = new SimpleDateFormat("yyyy-MM-dd").format(date.getDate());
        List<TrainOption> trains = new ArrayList<>();
        try {
            try (Connection connection = Database.connect();
                    PreparedStatement query = connection.prepareStatement(
                            "SELECT trainId, trainName, Price FROM train "
                            + "WHERE startPlace=? AND destinationPlace=? ORDER BY trainName, trainId")) {
                query.setString(1, StartPlace);
                query.setString(2, DestinationPlace);
                try (ResultSet result = query.executeQuery()) {
                    while (result.next()) {
                        trains.add(new TrainOption(result.getString("trainId"),
                                result.getString("trainName"), result.getString("Price")));
                    }
                }
            }
            if (trains.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No train is available for this route.");
                return;
            }
            TrainOption selected = trains.get(0);
            if (trains.size() > 1) {
                Object choice = JOptionPane.showInputDialog(this, "Select a train:",
                        "Available Trains", JOptionPane.QUESTION_MESSAGE, null,
                        trains.toArray(), selected);
                if (choice == null) {
                    return;
                }
                selected = (TrainOption) choice;
            }
            trainid.setText(selected.id);
            trainname.setText(selected.name);
            price.setText(selected.fare);
            searchedSource = StartPlace;
            searchedDestination = DestinationPlace;
            searchedDate = journeyDate;
            int available = BookingService.availableSeats(selected.id, journeyDate);
            seatStatus.setText("Sleeper seats available: " + available);
        } catch (SQLException | NumberFormatException ex) {
            Logger.getLogger(Reservation.class.getName()).log(Level.SEVERE, null, ex);
            String message = ex instanceof SQLException
                    ? Database.explain((SQLException) ex) : "The selected train has an invalid fare.";
            JOptionPane.showMessageDialog(this, message, "Train Search Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        userid = new javax.swing.JTextField();
        start = new javax.swing.JComboBox<>();
        destination = new javax.swing.JComboBox<>();
        trainid = new javax.swing.JTextField();
        trainname = new javax.swing.JTextField();
        price = new javax.swing.JTextField();
        ticket = new javax.swing.JTextField();
        total = new javax.swing.JTextField();
        date = new com.toedter.calendar.JDateChooser();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(null);

        jLabel2.setFont(new java.awt.Font("Times New Roman", 3, 48)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 204));
        jLabel2.setText("RESERVATION");
        getContentPane().add(jLabel2);
        jLabel2.setBounds(610, 40, 420, 60);

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 255, 0));
        jLabel3.setText("Passenger ID");
        getContentPane().add(jLabel3);
        jLabel3.setBounds(320, 150, 160, 40);

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 255, 0));
        jLabel4.setText("Start Place");
        getContentPane().add(jLabel4);
        jLabel4.setBounds(320, 210, 140, 20);

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 255, 0));
        jLabel5.setText("Destination Place");
        getContentPane().add(jLabel5);
        jLabel5.setBounds(320, 250, 190, 30);

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 255, 0));
        jLabel6.setText("Train No");
        getContentPane().add(jLabel6);
        jLabel6.setBounds(320, 310, 110, 20);

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 255, 0));
        jLabel7.setText("Train Name");
        getContentPane().add(jLabel7);
        jLabel7.setBounds(320, 360, 150, 20);

        jLabel8.setBackground(new java.awt.Color(51, 51, 51));
        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 255, 0));
        jLabel8.setText("Price");
        getContentPane().add(jLabel8);
        jLabel8.setBounds(320, 400, 100, 40);

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 255, 0));
        jLabel9.setText("Date");
        getContentPane().add(jLabel9);
        jLabel9.setBounds(320, 450, 70, 30);

        jLabel10.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 255, 0));
        jLabel10.setText("Number of Tickets");
        getContentPane().add(jLabel10);
        jLabel10.setBounds(320, 500, 200, 20);

        jLabel12.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(0, 255, 0));
        jLabel12.setText("Total");
        getContentPane().add(jLabel12);
        jLabel12.setBounds(320, 540, 90, 40);

        userid.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        getContentPane().add(userid);
        userid.setBounds(570, 150, 230, 30);

        start.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        getContentPane().add(start);
        start.setBounds(570, 196, 230, 28);

        destination.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        getContentPane().add(destination);
        destination.setBounds(570, 250, 230, 30);

        trainid.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        getContentPane().add(trainid);
        trainid.setBounds(570, 300, 230, 30);

        trainname.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        getContentPane().add(trainname);
        trainname.setBounds(570, 350, 230, 30);

        price.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        getContentPane().add(price);
        price.setBounds(570, 400, 230, 30);

        ticket.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        ticket.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                ticketKeyPressed(evt);
            }
        });
        getContentPane().add(ticket);
        ticket.setBounds(570, 490, 230, 30);

        total.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        getContentPane().add(total);
        total.setBounds(570, 540, 230, 30);
        getContentPane().add(date);
        date.setBounds(570, 440, 230, 30);

        jButton1.setBackground(new java.awt.Color(51, 51, 0));
        jButton1.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jButton1.setText("Reserve");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton1);
        jButton1.setBounds(680, 610, 220, 80);

        jButton2.setBackground(new java.awt.Color(51, 51, 0));
        jButton2.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jButton2.setText("Search");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton2);
        jButton2.setBounds(900, 210, 120, 60);

        jLabel1.setIcon(new javax.swing.ImageIcon("images\\2.jpg")); // NOI18N
        jLabel1.setText("jLabel1");
        getContentPane().add(jLabel1);
        jLabel1.setBounds(-20, -50, 1430, 780);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        
        if (start.getSelectedItem() == null || destination.getSelectedItem() == null
                || date.getDate() == null || trainid.getText().trim().isEmpty()
                || searchedSource == null || searchedDestination == null || searchedDate == null) {
            JOptionPane.showMessageDialog(this, "Search for a train and select a travel date first.");
            return;
        }
        String journeyDate = new SimpleDateFormat("yyyy-MM-dd").format(date.getDate());
        if (!searchedSource.equals(start.getSelectedItem().toString())
                || !searchedDestination.equals(destination.getSelectedItem().toString())
                || !searchedDate.equals(journeyDate)) {
            clearSelectedTrain();
            JOptionPane.showMessageDialog(this, "The route or date changed. Search for the train again.");
            return;
        }

        int ticketCount;
        try {
            ticketCount = Integer.parseInt(ticket.getText().trim());
            if (ticketCount < 1 || ticketCount > 6) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a ticket count between 1 and 6.");
            return;
        }

        java.util.Date selectedDate = date.getDate();
        java.text.SimpleDateFormat day = new java.text.SimpleDateFormat("yyyy-MM-dd");
        if (day.format(selectedDate).compareTo(day.format(new java.util.Date())) < 0) {
            JOptionPane.showMessageDialog(this, "Journey date cannot be in the past.");
            return;
        }
        java.util.List<BookingService.Passenger> passengerList =
                PassengerDetailsDialog.collect(this, ticketCount, userid.getText().trim());
        if (passengerList == null) {
            return;
        }

        try {
            BookingService.Booking booking = BookingService.book(
                    userid.getText().trim(), trainid.getText().trim(), journeyDate, passengerList);
            total.setText(String.valueOf(booking.totalFare));
            StringBuilder details = new StringBuilder(String.format(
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
                    + "========================================%n",
                    booking.pnr, booking.username, booking.trainName, booking.trainId,
                    booking.source, booking.destination, booking.journeyDate,
                    booking.classCode, booking.passengerCount, booking.fare,
                    booking.totalFare, booking.status));
            for (int i = 0; i < booking.passengers.size(); i++) {
                BookingService.Passenger passenger = booking.passengers.get(i);
                details.append(i + 1).append(". ").append(passenger.name)
                        .append(" | age ").append(passenger.age)
                        .append(" | ").append(passenger.gender)
                        .append(" | seat ").append(passenger.seatNumber)
                        .append(" | berth ").append(passenger.berthPreference).append('\n');
            }
            JOptionPane.showMessageDialog(this, "Ticket booked successfully. PNR: " + booking.pnr);
            new TicketDialog(this, details.toString()).setVisible(true);
            seatStatus.setText("Sleeper seats available: "
                    + BookingService.availableSeats(booking.trainId, booking.journeyDate));
        } catch (SQLException | IllegalArgumentException ex) {
            Logger.getLogger(Reservation.class.getName()).log(Level.SEVERE, null, ex);
            String message = ex instanceof SQLException
                    ? Database.explain((SQLException) ex) : ex.getMessage();
            JOptionPane.showMessageDialog(this, message, "Reservation Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        load();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void ticketKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_ticketKeyPressed
        // TODO add your handling code here:
        
        if(evt.getKeyCode() == KeyEvent.VK_ENTER)
        {
            try {
                int count = Integer.parseInt(ticket.getText().trim());
                int fare = Integer.parseInt(price.getText().trim());
                if (count < 1 || count > 6) {
                    throw new NumberFormatException();
                }
                total.setText(String.valueOf(count * fare));
            } catch (NumberFormatException ex) {
                total.setText("");
            }
        }
        
    }//GEN-LAST:event_ticketKeyPressed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Reservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Reservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Reservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Reservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Reservation().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser date;
    private javax.swing.JComboBox<String> destination;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel seatStatus;
    private javax.swing.JTextField price;
    private javax.swing.JComboBox<String> start;
    private javax.swing.JTextField ticket;
    private javax.swing.JTextField total;
    private javax.swing.JTextField trainid;
    private javax.swing.JTextField trainname;
    private javax.swing.JTextField userid;
    // End of variables declaration//GEN-END:variables
}
