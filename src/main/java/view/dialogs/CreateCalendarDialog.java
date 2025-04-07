package view.dialogs;
import java.awt.*;
import java.awt.event.*;
import java.time.ZoneId;
import java.util.TreeSet;
import javax.swing.*;

/**
 * A modal dialog to collect new calendar details.
 */
public class CreateCalendarDialog extends JDialog {

  private boolean submitted = false;
  private CreateCalendarResult result;

  // UI components
  private JTextField calendarNameField;
  private JComboBox<String> timezoneCombo;

  public CreateCalendarDialog(Frame parent) {
    super(parent, "Create New Calendar", true);
    initComponents();
    pack();
    setLocationRelativeTo(parent);
  }

  private void initComponents() {
    setLayout(new BorderLayout(10, 10));

    // Input panel with grid layout.
    JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
    calendarNameField = new JTextField();
    timezoneCombo = new JComboBox<>(getTimeZoneIDs());
    timezoneCombo.setSelectedItem(ZoneId.systemDefault().toString());

    panel.add(new JLabel("Calendar Name:"));
    panel.add(calendarNameField);
    panel.add(new JLabel("Timezone:"));
    panel.add(timezoneCombo);
    add(panel, BorderLayout.CENTER);

    // Buttons panel.
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    JButton submitButton = new JButton("Submit");
    JButton cancelButton = new JButton("Cancel");
    buttonPanel.add(submitButton);
    buttonPanel.add(cancelButton);
    add(buttonPanel, BorderLayout.SOUTH);

    // Submit button action.
    submitButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (validateInput()) {
          result = new CreateCalendarResult(
              calendarNameField.getText().trim(),
              (String) timezoneCombo.getSelectedItem());
          submitted = true;
          setVisible(false);
        }
      }
    });

    // Cancel button action.
    cancelButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        submitted = false;
        setVisible(false);
      }
    });
  }

  private boolean validateInput() {
    if (calendarNameField.getText().trim().isEmpty()) {
      JOptionPane.showMessageDialog(this,
          "Calendar Name is required.",
          "Validation Error", JOptionPane.ERROR_MESSAGE);
      return false;
    }
    return true;
  }

  private String[] getTimeZoneIDs() {
    TreeSet<String> zones = new TreeSet<>(ZoneId.getAvailableZoneIds());
    return zones.toArray(new String[0]);
  }

  /**
   * Shows the dialog and returns the result if submitted, or null if cancelled.
   */
  public CreateCalendarResult showDialog() {
    setVisible(true);
    return submitted ? result : null;
  }

  /**
   * Container for the calendar details.
   */
  public static class CreateCalendarResult {
    public final String calendarName;
    public final String timezone;

    public CreateCalendarResult(String calendarName, String timezone) {
      this.calendarName = calendarName;
      this.timezone = timezone;
    }
  }
}
