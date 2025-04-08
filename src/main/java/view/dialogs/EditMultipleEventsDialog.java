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
    // Set the main layout with padding.
    setLayout(new BorderLayout());
    JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
    contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    add(contentPanel, BorderLayout.CENTER);

    // Main input panel with GridLayout.
    JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
    panel.setBackground(Color.WHITE);

    // Event Name
    eventNameField = new JTextField();
    eventNameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JLabel eventNameLabel = new JLabel("Event Name:", SwingConstants.RIGHT);
    eventNameLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(eventNameLabel);
    panel.add(eventNameField);

    // Property Dropdown
    String[] properties = {"name", "description", "location", "start date", "end date", "for", "until", "repeats"};
    propertyCombo = new JComboBox<>(properties);
    propertyCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JLabel propertyLabel = new JLabel("Property to Edit:", SwingConstants.RIGHT);
    propertyLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(propertyLabel);
    panel.add(propertyCombo);

    // New Value Panel with CardLayout
    newValuePanel = new JPanel(new CardLayout());
    newValuePanel.setBackground(Color.WHITE);
    // Card 1: Text field
    textField = new JTextField();
    textField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    newValuePanel.add(textField, "text");
    // Card 2: Date spinner
    dateSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd'T'HH:mm");
    dateSpinner.setEditor(dateEditor);
    dateSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
    dateSpinner.setValue(new Date());
    newValuePanel.add(dateSpinner, "date");
    // Card 3: Repeats panel with checkboxes
    repeatsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
    repeatsPanel.setBackground(Color.WHITE);
    repMon = createRepeatCheckBox("M");
    repTue = createRepeatCheckBox("T");
    repWed = createRepeatCheckBox("W");
    repThu = createRepeatCheckBox("R");
    repFri = createRepeatCheckBox("F");
    repSat = createRepeatCheckBox("S");
    repSun = createRepeatCheckBox("U");
    repeatsPanel.add(repMon);
    repeatsPanel.add(repTue);
    repeatsPanel.add(repWed);
    repeatsPanel.add(repThu);
    repeatsPanel.add(repFri);
    repeatsPanel.add(repSat);
    repeatsPanel.add(repSun);
    newValuePanel.add(repeatsPanel, "repeats");
    ((CardLayout) newValuePanel.getLayout()).show(newValuePanel, "text");

    JLabel newValueLabel = new JLabel("New Value:", SwingConstants.RIGHT);
    newValueLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(newValueLabel);
    panel.add(newValuePanel);

    // Use From DateTime controls.
    useFromCheckBox = new JCheckBox("Use From DateTime");
    useFromCheckBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
    useFromCheckBox.setBackground(Color.WHITE);
    fromSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor fromEditor = new JSpinner.DateEditor(fromSpinner, "yyyy-MM-dd'T'HH:mm");
    fromSpinner.setEditor(fromEditor);
    fromSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
    fromSpinner.setValue(new Date());
    fromSpinner.setEnabled(false);
    JLabel includeLabel = new JLabel("Include From DateTime:", SwingConstants.RIGHT);
    includeLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(includeLabel);
    panel.add(useFromCheckBox);
    JLabel fromLabel = new JLabel("From DateTime:", SwingConstants.RIGHT);
    fromLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(fromLabel);
    panel.add(fromSpinner);

    contentPanel.add(panel, BorderLayout.CENTER);

    // Listeners for property selection and checkbox.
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

    useFromCheckBox.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        fromSpinner.setEnabled(useFromCheckBox.isSelected());
      }
    });

    // Buttons Panel
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    buttonPanel.setBackground(Color.WHITE);
    JButton submitButton = new JButton("Submit");
    JButton cancelButton = new JButton("Cancel");
    submitButton.setBackground(new Color(0, 153, 76));
    submitButton.setForeground(Color.WHITE);
    submitButton.setFont(new Font("SansSerif", Font.BOLD, 14));
    cancelButton.setBackground(new Color(204, 0, 0));
    cancelButton.setForeground(Color.WHITE);
    cancelButton.setFont(new Font("SansSerif", Font.BOLD, 14));
    buttonPanel.add(submitButton);
    buttonPanel.add(cancelButton);
    contentPanel.add(buttonPanel, BorderLayout.SOUTH);

    // Submit button action
    submitButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (eventNameField.getText().trim().isEmpty()) {
          JOptionPane.showMessageDialog(EditMultipleEventsDialog.this,
              "Event Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
          return;
        }
        String property = propertyCombo.getSelectedItem().toString();
        String newValue;
        if (property.equalsIgnoreCase("start date") ||
            property.equalsIgnoreCase("end date") ||
            property.equalsIgnoreCase("until")) {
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

    // Cancel button action
    cancelButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        submitted = false;
        setVisible(false);
      }
    });
  }

  // Helper method to create repeat day checkboxes with consistent styling.
  private JCheckBox createRepeatCheckBox(String text) {
    JCheckBox checkBox = new JCheckBox(text);
    checkBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
    checkBox.setBackground(Color.WHITE);
    return checkBox;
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
