package view.dialogs;


import java.awt.*;
import java.awt.event.*;
import java.time.ZoneId;
import java.util.TreeSet;
import javax.swing.*;

/**
 * A modal dialog to edit an existing calendar.
 */
public class EditCalendarDialog extends JDialog {

  private boolean submitted = false;
  private EditCalendarResult result;

  // UI components
  private JTextField calendarNameField;
  private JComboBox<String> propertyCombo;
  private JPanel newValuePanel;
  private JTextField nameField; // for editing "name"
  private JComboBox<String> timezoneCombo; // for editing "timezone"

  public EditCalendarDialog(Frame parent, String currentCalendarName) {
    super(parent, "Edit Calendar", true);
    initComponents(currentCalendarName);
    pack();
    setLocationRelativeTo(parent);
  }

  private void initComponents(String currentCalendarName) {
    setLayout(new BorderLayout(10, 10));

    // Create a panel for input fields.
    JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));

    // Calendar name (pre-filled)
    calendarNameField = new JTextField(currentCalendarName);
    panel.add(new JLabel("Calendar Name:"));
    panel.add(calendarNameField);

    // Property to edit: Name or Timezone
    String[] properties = {"Name", "Timezone"};
    propertyCombo = new JComboBox<>(properties);
    panel.add(new JLabel("Property to Edit:"));
    panel.add(propertyCombo);

    // New value panel using CardLayout.
    newValuePanel = new JPanel(new CardLayout());
    // Card for "name" – a simple text field.
    nameField = new JTextField();
    // Card for "timezone" – a dropdown of IANA time zones.
    timezoneCombo = new JComboBox<>(getTimeZoneIDs());
    timezoneCombo.setSelectedItem(ZoneId.systemDefault().toString());
    newValuePanel.add(nameField, "name");
    newValuePanel.add(timezoneCombo, "timezone");
    panel.add(new JLabel("New Value:"));
    panel.add(newValuePanel);

    // Listen to changes in the property dropdown to switch cards.
    propertyCombo.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        String prop = propertyCombo.getSelectedItem().toString().toLowerCase();
        CardLayout cl = (CardLayout) newValuePanel.getLayout();
        if (prop.equals("timezone")) {
          cl.show(newValuePanel, "timezone");
        } else {
          cl.show(newValuePanel, "name");
        }
      }
    });
    // Set default card to "name"
    ((CardLayout) newValuePanel.getLayout()).show(newValuePanel, "name");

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
          String originalName = calendarNameField.getText().trim();
          String property = propertyCombo.getSelectedItem().toString().toLowerCase();
          String newValue;
          if (property.equals("timezone")) {
            newValue = (String) timezoneCombo.getSelectedItem();
          } else {
            newValue = nameField.getText().trim();
          }
          result = new EditCalendarResult(originalName, property, newValue);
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
    // For property "name", new value must not be empty.
    String selectedProp = propertyCombo.getSelectedItem().toString().toLowerCase();
    if (selectedProp.equals("name") && nameField.getText().trim().isEmpty()) {
      JOptionPane.showMessageDialog(this,
          "New value for 'Name' cannot be empty.",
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
   * Displays the dialog and returns the result if submitted; returns null if cancelled.
   */
  public EditCalendarResult showDialog() {
    setVisible(true);
    return submitted ? result : null;
  }

  /**
   * Container class for the edit calendar result.
   */
  public static class EditCalendarResult {
    public final String calendarName;  // original calendar name
    public final String property;      // property to edit ("name" or "timezone")
    public final String newValue;      // new value for the property

    public EditCalendarResult(String calendarName, String property, String newValue) {
      this.calendarName = calendarName;
      this.property = property;
      this.newValue = newValue;
    }
  }
}
