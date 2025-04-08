package view.dialogs;

import dto.EditCalendarDTO;
import java.awt.*;
import java.awt.event.*;
import java.time.ZoneId;
import java.util.TreeSet;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * A modal dialog to edit an existing calendar.
 */
public class EditCalendarDialog extends JDialog {

  private boolean submitted = false;
  private EditCalendarDTO result;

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
    // Set the content pane with BorderLayout and add padding.
    JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
    contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
    setContentPane(contentPanel);

    // Input panel using GridLayout with gaps.
    JPanel inputPanel = new JPanel(new GridLayout(0, 2, 10, 10));

    // Calendar name (pre-filled)
    calendarNameField = new JTextField(currentCalendarName);
    calendarNameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Calendar Name:", SwingConstants.RIGHT));
    inputPanel.add(calendarNameField);

    // Property dropdown (Name or Timezone)
    String[] properties = {"Name", "Timezone"};
    propertyCombo = new JComboBox<>(properties);
    propertyCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Property to Edit:", SwingConstants.RIGHT));
    inputPanel.add(propertyCombo);

    // New value panel using CardLayout.
    newValuePanel = new JPanel(new CardLayout());
    // Card for editing name – use a text field.
    nameField = new JTextField();
    nameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    // Card for editing timezone – use a dropdown.
    timezoneCombo = new JComboBox<>(getTimeZoneIDs());
    timezoneCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
    timezoneCombo.setSelectedItem(ZoneId.systemDefault().toString());
    newValuePanel.add(nameField, "name");
    newValuePanel.add(timezoneCombo, "timezone");
    inputPanel.add(new JLabel("New Value:", SwingConstants.RIGHT));
    inputPanel.add(newValuePanel);

    // Listen to changes in the property dropdown to switch the card.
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
    // Set the default card to "name".
    ((CardLayout) newValuePanel.getLayout()).show(newValuePanel, "name");

    contentPanel.add(inputPanel, BorderLayout.CENTER);

    // Buttons panel.
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    JButton submitButton = new JButton("Submit");
    JButton cancelButton = new JButton("Cancel");
    // Customize button appearance.
    submitButton.setBackground(new Color(0, 153, 76));
    submitButton.setForeground(Color.WHITE);
    submitButton.setFont(new Font("SansSerif", Font.BOLD, 14));
    cancelButton.setBackground(new Color(204, 0, 0));
    cancelButton.setForeground(Color.WHITE);
    cancelButton.setFont(new Font("SansSerif", Font.BOLD, 14));
    buttonPanel.add(submitButton);
    buttonPanel.add(cancelButton);
    contentPanel.add(buttonPanel, BorderLayout.SOUTH);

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
          result = new EditCalendarDTO(originalName, property, newValue);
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
    // If editing "name", new value must not be empty.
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
  public EditCalendarDTO showDialog() {
    setVisible(true);
    return submitted ? result : null;
  }
}
