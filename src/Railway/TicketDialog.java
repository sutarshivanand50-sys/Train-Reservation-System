package Railway;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.print.PrinterException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class TicketDialog extends JDialog {

    private final JTextArea ticketText;

    public TicketDialog(JFrame owner, String details) {
        super(owner, "Railway Ticket", true);
        ticketText = new JTextArea(details);
        ticketText.setEditable(false);
        ticketText.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        ticketText.setCaretPosition(0);

        JButton printButton = new JButton("Print Ticket");
        printButton.addActionListener(event -> printTicket());

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(event -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(printButton);
        buttons.add(closeButton);

        setLayout(new BorderLayout(8, 8));
        add(new JScrollPane(ticketText), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setSize(480, 420);
        setLocationRelativeTo(owner);
    }

    private void printTicket() {
        try {
            if (ticketText.print()) {
                JOptionPane.showMessageDialog(this, "Ticket sent to the printer.");
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Could not print ticket: " + ex.getMessage(),
                    "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
