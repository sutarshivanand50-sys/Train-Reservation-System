package Railway;

import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public final class PassengerDetailsDialog {

    private PassengerDetailsDialog() {
    }

    public static List<BookingService.Passenger> collect(JFrame owner, int count,
            String accountName) {
        JPanel form = new JPanel(new GridLayout(count + 1, 5, 6, 6));
        form.add(new JLabel("Passenger"));
        form.add(new JLabel("Full name"));
        form.add(new JLabel("Age"));
        form.add(new JLabel("Gender"));
        form.add(new JLabel("Berth"));

        List<JTextField> names = new ArrayList<>();
        List<JTextField> ages = new ArrayList<>();
        List<JComboBox<String>> genders = new ArrayList<>();
        List<JComboBox<String>> berths = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            form.add(new JLabel("Passenger " + (i + 1)));
            JTextField name = new JTextField(i == 0 ? accountName : "");
            JTextField age = new JTextField();
            JComboBox<String> gender = new JComboBox<>(new String[]{"Other", "Female", "Male"});
            JComboBox<String> berth = new JComboBox<>(new String[]{
                "No preference", "Lower", "Middle", "Upper", "Side Lower", "Side Upper"});
            names.add(name);
            ages.add(age);
            genders.add(gender);
            berths.add(berth);
            form.add(name);
            form.add(age);
            form.add(gender);
            form.add(berth);
        }

        int answer = JOptionPane.showConfirmDialog(owner, form, "Passenger Details",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return null;
        }

        List<BookingService.Passenger> passengers = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String name = names.get(i).getText().trim();
            int age;
            try {
                age = Integer.parseInt(ages.get(i).getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(owner, "Enter a valid age for Passenger " + (i + 1) + ".");
                return null;
            }
            if (name.isEmpty() || age < 1 || age > 120) {
                JOptionPane.showMessageDialog(owner,
                        "Enter a name and age between 1 and 120 for Passenger " + (i + 1) + ".");
                return null;
            }
            passengers.add(new BookingService.Passenger(name, age,
                    (String) genders.get(i).getSelectedItem(),
                    (String) berths.get(i).getSelectedItem()));
        }
        return passengers;
    }
}
