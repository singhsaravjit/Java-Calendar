package view.dialogs;

import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;

/**
 * A modal dialog for editing multiple events.
 */
public class EditMultipleEventsDialog extends JDialog {

  private boolean submitted = false;
  private EditMultipleEventsResult result;
  private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");

  // UI Components
  private JTextField eventNameField;
  private JComboBox<String> propertyCombo;
  private JPanel newValuePanel;
  private JTextField textField;        // For non-date, non-repeats properties
  private JSpinner dateSpinner;        // For date properties ("start date", "end date", "until")
  private JPanel repeatsPanel;         // For "repeats" property
  private JCheckBox repMon, repTue, repWed, repThu, repFri, repSat, repSun;
  private JCheckBox useFromCheckBox;
  private JSpinner fromSpinner;

  /**
   * Constructs the dialog.
   * @param parent the parent frame
   */
  public EditMultipleEventsDialog(Frame parent) {
    super(parent, "Edit Multiple Events", true);
    initComponents();
    pack();
    setLocationRelativeTo(parent);
  }

  private void initComponents() {
    setLayout(new BorderLayout(10, 10));
    JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));

    // Event Name
    eventNameField = new JTextField();
    panel.add(new JLabel("Event Name:"));
    panel.add(eventNameField);

    // Property Dropdown
    String[] properties = {"name", "description", "location", "start date", "end date", "for", "until", "repeats"};
    propertyCombo = new JComboBox<>(properties);
    panel.add(new JLabel("Property to Edit:"));
    panel.add(propertyCombo);

    // New Value Panel with CardLayout
    newValuePanel = new JPanel(new CardLayout());
    // Card 1: Text field
    textField = new JTextField();
    newValuePanel.add(textField, "text");
    // Card 2: Date spinner
    dateSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd'T'HH:mm");
    dateSpinner.setEditor(dateEditor);
    dateSpinner.setValue(new Date());
    newValuePanel.add(dateSpinner, "date");
    // Card 3: Repeats panel with checkboxes
    repeatsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    repMon = new JCheckBox("M");
    repTue = new JCheckBox("T");
    repWed = new JCheckBox("W");
    repThu = new JCheckBox("R");
    repFri = new JCheckBox("F");
    repSat = new JCheckBox("S");
    repSun = new JCheckBox("U");
    repeatsPanel.add(repMon);
    repeatsPanel.add(repTue);
    repeatsPanel.add(repWed);
    repeatsPanel.add(repThu);
    repeatsPanel.add(repFri);
    repeatsPanel.add(repSat);
    repeatsPanel.add(repSun);
    newValuePanel.add(repeatsPanel, "repeats");
    // Show "text" card by default.
    ((CardLayout) newValuePanel.getLayout()).show(newValuePanel, "text");

    panel.add(new JLabel("New Value:"));
    panel.add(newValuePanel);

    // Use From DateTime controls.
    useFromCheckBox = new JCheckBox("Use From DateTime");
    fromSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor fromEditor = new JSpinner.DateEditor(fromSpinner, "yyyy-MM-dd'T'HH:mm");
    fromSpinner.setEditor(fromEditor);
    fromSpinner.setValue(new Date());
    fromSpinner.setEnabled(false);
    panel.add(new JLabel("Include From DateTime:"));
    panel.add(useFromCheckBox);
    panel.add(new JLabel("From DateTime:"));
    panel.add(fromSpinner);

    // Listener for property dropdown: switch card based on selected property.
    propertyCombo.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        String prop = propertyCombo.getSelectedItem().toString().toLowerCase();
        CardLayout cl = (CardLayout) newValuePanel.getLayout();
        if (prop.equals("start date") || prop.equals("end date") || prop.equals("until")) {
          cl.show(newValuePanel, "date");
        } else if (prop.equals("repeats")) {
          cl.show(newValuePanel, "repeats");
        } else {
          cl.show(newValuePanel, "text");
        }
      }
    });

    // Listener for Use From checkbox.
    useFromCheckBox.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        fromSpinner.setEnabled(useFromCheckBox.isSelected());
      }
    });

    add(panel, BorderLayout.CENTER);

    // Buttons panel.
    JPanel buttonPanel = new JPanel(new FlowLayout());
    JButton submitButton = new JButton("Submit");
    JButton cancelButton = new JButton("Cancel");
    buttonPanel.add(submitButton);
    buttonPanel.add(cancelButton);
    add(buttonPanel, BorderLayout.SOUTH);

    // Submit button action.
    submitButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        // Validate event name.
        if (eventNameField.getText().trim().isEmpty()) {
          JOptionPane.showMessageDialog(EditMultipleEventsDialog.this,
              "Event Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
          return;
        }
        String property = propertyCombo.getSelectedItem().toString();
        String newValue;
        if (property.equalsIgnoreCase("start date") || property.equalsIgnoreCase("end date")
            || property.equalsIgnoreCase("until")) {
          newValue = sdf.format(dateSpinner.getValue());
        } else if (property.equalsIgnoreCase("repeats")) {
          StringBuilder sb = new StringBuilder();
          if (repMon.isSelected()) sb.append("M");
          if (repTue.isSelected()) sb.append("T");
          if (repWed.isSelected()) sb.append("W");
          if (repThu.isSelected()) sb.append("R");
          if (repFri.isSelected()) sb.append("F");
          if (repSat.isSelected()) sb.append("S");
          if (repSun.isSelected()) sb.append("U");
          newValue = sb.toString();
        } else {
          newValue = textField.getText().trim();
        }
        String fromValue = "";
        if (useFromCheckBox.isSelected()) {
          fromValue = sdf.format(fromSpinner.getValue());
        }
        result = new EditMultipleEventsResult(
            eventNameField.getText().trim(),
            property,
            newValue,
            fromValue
        );
        submitted = true;
        setVisible(false);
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

  /**
   * Shows the dialog and returns the result if submitted, or null if cancelled.
   */
  public EditMultipleEventsResult showDialog() {
    setVisible(true);
    return submitted ? result : null;
  }

  /**
   * Container class for the result.
   */
  public static class EditMultipleEventsResult {
    public final String eventName;
    public final String property;
    public final String newValue;
    public final String fromValue;

    public EditMultipleEventsResult(String eventName, String property, String newValue, String fromValue) {
      this.eventName = eventName;
      this.property = property;
      this.newValue = newValue;
      this.fromValue = fromValue;
    }
  }
}

