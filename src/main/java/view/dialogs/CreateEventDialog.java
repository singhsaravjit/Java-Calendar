package view.dialogs;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import java.time.LocalDate;
import java.sql.Timestamp;

/**
 * A modular dialog for creating an event.
 * This dialog gathers the event details and returns a CreateEventResult
 * when the user submits the dialog.
 */
public class CreateEventDialog extends JDialog {
  private boolean submitted = false;
  private CreateEventResult result;
  private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");

  // UI components
  private JTextField eventNameField;
  private JSpinner startSpinner;
  private JSpinner endSpinner;
  private JTextField descriptionField;
  private JTextField locationField;
  private JCheckBox privateCheckBox;
  private JCheckBox recurringCheckBox;

  // Recurrence days checkboxes
  private JCheckBox monCheck, tueCheck, wedCheck, thuCheck, friCheck, satCheck, sunCheck;

  // Recurrence type and value controls
  private JRadioButton forTimesRadioButton;
  private JRadioButton untilRadioButton;
  private ButtonGroup recurrenceGroup;
  private JPanel recurrenceValuePanel;
  private JTextField timesField;
  private JSpinner untilSpinner;

  /**
   * Constructs the dialog with the parent frame and the selected date.
   */
  public CreateEventDialog(Frame parent, LocalDate date) {
    super(parent, "Create New Event on " + date.toString(), true);
    initComponents(date);
    pack();
    setLocationRelativeTo(parent);
  }

  private void initComponents(LocalDate date) {
    setLayout(new BorderLayout(10, 10));
    JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));

    // Start and End Date/Time spinners
    startSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startSpinner, "yyyy-MM-dd'T'HH:mm");
    startSpinner.setEditor(startEditor);
    endSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endSpinner, "yyyy-MM-dd'T'HH:mm");
    endSpinner.setEditor(endEditor);
    // Set default times (9:00 and 10:00 on the selected date)
    startSpinner.setValue(Timestamp.valueOf(date.atTime(9, 0)));
    endSpinner.setValue(Timestamp.valueOf(date.atTime(10, 0)));

    // Other fields
    eventNameField = new JTextField();
    descriptionField = new JTextField();
    locationField = new JTextField();
    privateCheckBox = new JCheckBox("Private");
    recurringCheckBox = new JCheckBox("Recurring");

    // Recurrence days panel with checkboxes
    JPanel daysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    monCheck = new JCheckBox("M");
    tueCheck = new JCheckBox("T");
    wedCheck = new JCheckBox("W");
    thuCheck = new JCheckBox("R");
    friCheck = new JCheckBox("F");
    satCheck = new JCheckBox("S");
    sunCheck = new JCheckBox("U");
    // Initially disabled
    monCheck.setEnabled(false); tueCheck.setEnabled(false); wedCheck.setEnabled(false);
    thuCheck.setEnabled(false); friCheck.setEnabled(false); satCheck.setEnabled(false); sunCheck.setEnabled(false);
    daysPanel.add(monCheck); daysPanel.add(tueCheck); daysPanel.add(wedCheck);
    daysPanel.add(thuCheck); daysPanel.add(friCheck); daysPanel.add(satCheck); daysPanel.add(sunCheck);

    // Recurrence type radio buttons
    forTimesRadioButton = new JRadioButton("For times", true);
    untilRadioButton = new JRadioButton("Until date");
    forTimesRadioButton.setEnabled(false);
    untilRadioButton.setEnabled(false);
    recurrenceGroup = new ButtonGroup();
    recurrenceGroup.add(forTimesRadioButton);
    recurrenceGroup.add(untilRadioButton);

    // Recurrence value panel using CardLayout
    recurrenceValuePanel = new JPanel(new CardLayout());
    timesField = new JTextField();
    untilSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor untilEditor = new JSpinner.DateEditor(untilSpinner, "yyyy-MM-dd'T'HH:mm");
    untilSpinner.setEditor(untilEditor);
    untilSpinner.setValue(new Date());
    recurrenceValuePanel.add(timesField, "times");
    recurrenceValuePanel.add(untilSpinner, "until");
    ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "times");

    // When "Recurring" is checked, enable recurrence controls.
    recurringCheckBox.addActionListener(e -> {
      boolean selected = recurringCheckBox.isSelected();
      monCheck.setEnabled(selected); tueCheck.setEnabled(selected); wedCheck.setEnabled(selected);
      thuCheck.setEnabled(selected); friCheck.setEnabled(selected); satCheck.setEnabled(selected); sunCheck.setEnabled(selected);
      forTimesRadioButton.setEnabled(selected); untilRadioButton.setEnabled(selected);
      if (selected) {
        forTimesRadioButton.setSelected(true);
        ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "times");
      }
    });
    forTimesRadioButton.addActionListener(e -> ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "times"));
    untilRadioButton.addActionListener(e -> ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "until"));

    // Build the input panel.
    panel.add(new JLabel("Event Name:"));       panel.add(eventNameField);
    panel.add(new JLabel("Start DateTime:"));     panel.add(startSpinner);
    panel.add(new JLabel("End DateTime:"));       panel.add(endSpinner);
    panel.add(new JLabel("Description:"));        panel.add(descriptionField);
    panel.add(new JLabel("Location:"));           panel.add(locationField);
    panel.add(new JLabel("Private:"));            panel.add(privateCheckBox);
    panel.add(new JLabel("Recurring:"));          panel.add(recurringCheckBox);
    panel.add(new JLabel("Recurrence Days:"));    panel.add(daysPanel);
    panel.add(new JLabel("Recurrence Type:"));
    JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    radioPanel.add(forTimesRadioButton); radioPanel.add(untilRadioButton);
    panel.add(radioPanel);
    panel.add(new JLabel("Recurrence Value:"));   panel.add(recurrenceValuePanel);

    // Buttons panel.
    JButton submitButton = new JButton("Submit");
    JButton cancelButton = new JButton("Cancel");
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttonPanel.add(submitButton);
    buttonPanel.add(cancelButton);

    add(panel, BorderLayout.CENTER);
    add(buttonPanel, BorderLayout.SOUTH);

    // Button actions.
    submitButton.addActionListener(e -> {
      if (validateInput()) {
        result = gatherResult();
        submitted = true;
        setVisible(false);
      }
    });
    cancelButton.addActionListener(e -> {
      submitted = false;
      setVisible(false);
    });
  }

  private boolean validateInput() {
    if (eventNameField.getText().trim().isEmpty()) {
      JOptionPane.showMessageDialog(this, "Event Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
      return false;
    }
    if (recurringCheckBox.isSelected()) {
      if (!(monCheck.isSelected() || tueCheck.isSelected() || wedCheck.isSelected() ||
          thuCheck.isSelected() || friCheck.isSelected() || satCheck.isSelected() || sunCheck.isSelected())) {
        JOptionPane.showMessageDialog(this, "At least one recurrence day must be selected.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        return false;
      }
      if (forTimesRadioButton.isSelected() && timesField.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please provide a recurrence count for 'For times'.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        return false;
      }
    }
    return true;
  }

  private CreateEventResult gatherResult() {
    String eventName = eventNameField.getText().trim();
    String startValue = sdf.format(startSpinner.getValue());
    String endValue = sdf.format(endSpinner.getValue());
    String description = descriptionField.getText().trim();
    String location = locationField.getText().trim();
    boolean isPrivate = privateCheckBox.isSelected();
    String recurringOptions = "";
    if (recurringCheckBox.isSelected()) {
      StringBuilder daysBuilder = new StringBuilder();
      if (monCheck.isSelected()) daysBuilder.append("M");
      if (tueCheck.isSelected()) daysBuilder.append("T");
      if (wedCheck.isSelected()) daysBuilder.append("W");
      if (thuCheck.isSelected()) daysBuilder.append("R");
      if (friCheck.isSelected()) daysBuilder.append("F");
      if (satCheck.isSelected()) daysBuilder.append("S");
      if (sunCheck.isSelected()) daysBuilder.append("U");
      String days = daysBuilder.toString().trim();
      if (!days.isEmpty()) {
        recurringOptions = "repeats " + days;
        if (forTimesRadioButton.isSelected()) {
          String timesValue = timesField.getText().trim();
          recurringOptions += " for " + timesValue + " times";
        } else if (untilRadioButton.isSelected()) {
          String untilValue = sdf.format(untilSpinner.getValue());
          recurringOptions += " until " + untilValue;
        }
      }
    }
    return new CreateEventResult(eventName, startValue, endValue, description, location, isPrivate, recurringOptions);
  }

  /**
   * Displays the dialog and returns the event data if submitted, or null if cancelled.
   */
  public CreateEventResult showDialog() {
    setVisible(true);
    if (submitted) {
      return result;
    }
    return null;
  }

  /**
   * A container for the event details collected from the dialog.
   */
  public static class CreateEventResult {
    public final String eventName;
    public final String startDateTime;
    public final String endDateTime;
    public final String description;
    public final String location;
    public final boolean isPrivate;
    public final String recurringOptions;

    public CreateEventResult(String eventName, String startDateTime, String endDateTime,
                             String description, String location, boolean isPrivate, String recurringOptions) {
      this.eventName = eventName;
      this.startDateTime = startDateTime;
      this.endDateTime = endDateTime;
      this.description = description;
      this.location = location;
      this.isPrivate = isPrivate;
      this.recurringOptions = recurringOptions;
    }
  }
}

