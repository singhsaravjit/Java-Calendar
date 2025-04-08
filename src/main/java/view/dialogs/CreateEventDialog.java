package view.dialogs;

import dto.CreateEventDTO;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.sql.Timestamp;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * A modal dialog for creating an event.
 * Gathers event details and returns a CreateEventDTO when submitted.
 */
public class CreateEventDialog extends JDialog {

  private boolean submitted = false;
  private CreateEventDTO result;
  private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");

  // UI Components
  private JTextField eventNameField;
  private JSpinner startSpinner;
  private JSpinner endSpinner;
  private JTextField descriptionField;
  private JTextField locationField;
  private JCheckBox privateCheckBox;
  private JCheckBox recurringCheckBox;

  // Recurrence day checkboxes
  private JCheckBox monCheck, tueCheck, wedCheck, thuCheck, friCheck, satCheck, sunCheck;

  // Recurrence type and value controls
  private JRadioButton forTimesRadioButton;
  private JRadioButton untilRadioButton;
  private ButtonGroup recurrenceGroup;
  private JPanel recurrenceValuePanel;
  // Instead of a JTextField for "For times", we use a JSpinner.
  private JSpinner timesSpinner;
  private JSpinner untilSpinner; // for "Until date"

  /**
   * Constructs the dialog with the parent frame and the selected date.
   *
   * @param parent the parent frame
   * @param date   the selected LocalDate for the event
   */
  public CreateEventDialog(Frame parent, LocalDate date) {
    super(parent, "Create New Event on " + date.toString(), true);
    initComponents(date);
    pack();
    setLocationRelativeTo(parent);
  }

  private void initComponents(LocalDate date) {
    // Set up the content pane with BorderLayout and padding.
    JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
    contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
    setContentPane(contentPanel);

    // Create the main input panel with GridLayout with gaps.
    JPanel inputPanel = new JPanel(new GridLayout(0, 2, 10, 10));
    inputPanel.setBackground(Color.WHITE);

    // Event Name field.
    eventNameField = new JTextField();
    eventNameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Event Name:", SwingConstants.RIGHT));
    inputPanel.add(eventNameField);

    // Start Date/Time spinner.
    startSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startSpinner, "yyyy-MM-dd'T'HH:mm");
    startSpinner.setEditor(startEditor);
    startSpinner.setValue(Timestamp.valueOf(date.atTime(9, 0)));
    inputPanel.add(new JLabel("Start DateTime:", SwingConstants.RIGHT));
    inputPanel.add(startSpinner);

    // End Date/Time spinner.
    endSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endSpinner, "yyyy-MM-dd'T'HH:mm");
    endSpinner.setEditor(endEditor);
    endSpinner.setValue(Timestamp.valueOf(date.atTime(10, 0)));
    inputPanel.add(new JLabel("End DateTime:", SwingConstants.RIGHT));
    inputPanel.add(endSpinner);

    // Description field.
    descriptionField = new JTextField();
    descriptionField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Description:", SwingConstants.RIGHT));
    inputPanel.add(descriptionField);

    // Location field.
    locationField = new JTextField();
    locationField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Location:", SwingConstants.RIGHT));
    inputPanel.add(locationField);

    // Private checkbox.
    privateCheckBox = new JCheckBox();
    privateCheckBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Private:", SwingConstants.RIGHT));
    inputPanel.add(privateCheckBox);

    // Recurring checkbox.
    recurringCheckBox = new JCheckBox();
    recurringCheckBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Recurring:", SwingConstants.RIGHT));
    inputPanel.add(recurringCheckBox);

    // Recurrence Days panel with checkboxes.
    JPanel daysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
    monCheck = new JCheckBox("M");
    tueCheck = new JCheckBox("T");
    wedCheck = new JCheckBox("W");
    thuCheck = new JCheckBox("R");
    friCheck = new JCheckBox("F");
    satCheck = new JCheckBox("S");
    sunCheck = new JCheckBox("U");
    // Initially disable recurrence day checkboxes.
    monCheck.setEnabled(false);
    tueCheck.setEnabled(false);
    wedCheck.setEnabled(false);
    thuCheck.setEnabled(false);
    friCheck.setEnabled(false);
    satCheck.setEnabled(false);
    sunCheck.setEnabled(false);
    daysPanel.add(monCheck);
    daysPanel.add(tueCheck);
    daysPanel.add(wedCheck);
    daysPanel.add(thuCheck);
    daysPanel.add(friCheck);
    daysPanel.add(satCheck);
    daysPanel.add(sunCheck);
    inputPanel.add(new JLabel("Recurrence Days:", SwingConstants.RIGHT));
    inputPanel.add(daysPanel);

    // Recurrence Type – Radio Buttons.
    forTimesRadioButton = new JRadioButton("For times", true);
    untilRadioButton = new JRadioButton("Until date");
    forTimesRadioButton.setEnabled(false);
    untilRadioButton.setEnabled(false);
    recurrenceGroup = new ButtonGroup();
    recurrenceGroup.add(forTimesRadioButton);
    recurrenceGroup.add(untilRadioButton);
    JPanel recTypePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
    recTypePanel.add(forTimesRadioButton);
    recTypePanel.add(untilRadioButton);
    inputPanel.add(new JLabel("Recurrence Type:", SwingConstants.RIGHT));
    inputPanel.add(recTypePanel);

    // Recurrence Value Panel using CardLayout.
    recurrenceValuePanel = new JPanel(new CardLayout());
    // "For times" card now uses a JSpinner for numbers.
    timesSpinner = new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
    timesSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
    // "Until date" card uses a date spinner.
    untilSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor untilDateEditor = new JSpinner.DateEditor(untilSpinner, "yyyy-MM-dd'T'HH:mm");
    untilSpinner.setEditor(untilDateEditor);
    untilSpinner.setValue(new Date());
    recurrenceValuePanel.add(timesSpinner, "times");
    recurrenceValuePanel.add(untilSpinner, "until");
    ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "times");
    inputPanel.add(new JLabel("Recurrence Value:", SwingConstants.RIGHT));
    inputPanel.add(recurrenceValuePanel);

    // Add the input panel to the CENTER of the dialog.
    contentPanel.add(inputPanel, BorderLayout.CENTER);

    // Buttons panel at the bottom.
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

    // Set up action listeners for recurrence controls.
    recurringCheckBox.addActionListener(e -> {
      boolean selected = recurringCheckBox.isSelected();
      monCheck.setEnabled(selected);
      tueCheck.setEnabled(selected);
      wedCheck.setEnabled(selected);
      thuCheck.setEnabled(selected);
      friCheck.setEnabled(selected);
      satCheck.setEnabled(selected);
      sunCheck.setEnabled(selected);
      forTimesRadioButton.setEnabled(selected);
      untilRadioButton.setEnabled(selected);
      if (selected) {
        forTimesRadioButton.setSelected(true);
        ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "times");
      }
    });
    forTimesRadioButton.addActionListener(e -> {
      ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "times");
    });
    untilRadioButton.addActionListener(e -> {
      ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "until");
    });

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
      JOptionPane.showMessageDialog(this,
          "Event Name is required.",
          "Validation Error", JOptionPane.ERROR_MESSAGE);
      return false;
    }
    if (recurringCheckBox.isSelected()) {
      if (!(monCheck.isSelected() || tueCheck.isSelected() || wedCheck.isSelected() ||
          thuCheck.isSelected() || friCheck.isSelected() || satCheck.isSelected() || sunCheck.isSelected())) {
        JOptionPane.showMessageDialog(this,
            "At least one recurrence day must be selected.",
            "Validation Error", JOptionPane.ERROR_MESSAGE);
        return false;
      }
      if (forTimesRadioButton.isSelected() && ((Number) timesSpinner.getValue()).intValue() <= 0) {
        JOptionPane.showMessageDialog(this,
            "Please provide a valid recurrence count for 'For times'.",
            "Validation Error", JOptionPane.ERROR_MESSAGE);
        return false;
      }
    }
    return true;
  }

  private CreateEventDTO gatherResult() {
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
          int timesValue = ((Number) timesSpinner.getValue()).intValue();
          recurringOptions += " for " + timesValue + " times";
        } else if (untilRadioButton.isSelected()) {
          String untilValue = sdf.format(untilSpinner.getValue());
          recurringOptions += " until " + untilValue;
        }
      }
    }
    return new CreateEventDTO(eventName, startValue, endValue, description, location, isPrivate, recurringOptions);
  }

  /**
   * Displays the dialog and returns the CreateEventDTO if submitted, or null if cancelled.
   *
   * @return the CreateEventDTO or null
   */
  public CreateEventDTO showDialog() {
    setVisible(true);
    return submitted ? result : null;
  }
}
