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
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * This class is used to create a dialog that helps the user create a new event. It shows a frame
 * where the user can enter details such as event name, start time, end time, description, location,
 * and options for privacy and recurrence. When the user clicks Submit and the input is valid, a
 * CreateEventDTO is returned.
 */
public class CreateEventDialog extends JDialog {

  private boolean submitted = false;
  private CreateEventDTO result;
  private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
  private JTextField eventNameField;
  private JSpinner startSpinner;
  private JSpinner endSpinner;
  private JTextField descriptionField;
  private JTextField locationField;
  private JCheckBox privateCheckBox;
  private JCheckBox recurringCheckBox;
  private JCheckBox monCheck;
  private JCheckBox tueCheck;
  private JCheckBox wedCheck;
  private JCheckBox thuCheck;
  private JCheckBox friCheck;
  private JCheckBox satCheck;
  private JCheckBox sunCheck;
  private JRadioButton forTimesRadioButton;
  private JRadioButton untilRadioButton;
  private JPanel recurrenceValuePanel;
  private JSpinner timesSpinner;
  private JSpinner untilSpinner;

  /**
   * This constructor is used to initialize the dialog window with the title "Create New Event
   * on.."
   *
   * @param parent the parent frame for this dialog.
   * @param date   the date for which the event is being created.
   */
  public CreateEventDialog(Frame parent, LocalDate date) {
    super(parent, "Create New Event on " + date.toString(), true);
    initComponents(date);
    pack();
    setLocationRelativeTo(parent);
  }

  /**
   * This method is used to initializes the dialog components. It sets up the layout, adds the
   * necessary things like the input fields, spinners, checkboxes, radio buttons, and buttons.
   *
   * @param date the date to set default times for the event.
   */
  private void initComponents(LocalDate date) {
    JPanel contentPanel = createContentPanel();
    setContentPane(contentPanel);
    JPanel inputPanel = createInputPanel(date);
    contentPanel.add(inputPanel, BorderLayout.CENTER);
    JPanel buttonPanel = createButtonPanel();
    contentPanel.add(buttonPanel, BorderLayout.SOUTH);
  }

  private JPanel createContentPanel() {
    JPanel panel = new JPanel(new BorderLayout(10, 10));
    panel.setBorder(new EmptyBorder(15, 15, 15, 15));
    return panel;
  }

  private JPanel createInputPanel(LocalDate date) {
    JPanel inputPanel = new JPanel(new GridLayout(0, 2, 10, 10));
    inputPanel.setBackground(Color.WHITE);
    eventNameField = new JTextField();
    eventNameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Event Name:", SwingConstants.RIGHT));
    inputPanel.add(eventNameField);
    startSpinner = new JSpinner(new SpinnerDateModel());
    startSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startSpinner, "yyyy-MM-dd'T'HH:mm");
    startSpinner.setEditor(startEditor);
    startSpinner.setValue(Timestamp.valueOf(date.atTime(9, 0)));
    inputPanel.add(new JLabel("Start DateTime:", SwingConstants.RIGHT));
    inputPanel.add(startSpinner);
    endSpinner = new JSpinner(new SpinnerDateModel());
    endSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endSpinner, "yyyy-MM-dd'T'HH:mm");
    endSpinner.setEditor(endEditor);
    endSpinner.setValue(Timestamp.valueOf(date.atTime(10, 0)));
    inputPanel.add(new JLabel("End DateTime:", SwingConstants.RIGHT));
    inputPanel.add(endSpinner);
    descriptionField = new JTextField();
    descriptionField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Description:", SwingConstants.RIGHT));
    inputPanel.add(descriptionField);
    locationField = new JTextField();
    locationField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Location:", SwingConstants.RIGHT));
    inputPanel.add(locationField);
    privateCheckBox = new JCheckBox();
    privateCheckBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Private:", SwingConstants.RIGHT));
    inputPanel.add(privateCheckBox);
    recurringCheckBox = new JCheckBox();
    recurringCheckBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Recurring:", SwingConstants.RIGHT));
    inputPanel.add(recurringCheckBox);
    JPanel recurrencePanel = createRecurrencePanel();
    inputPanel.add(new JLabel("Recurrence Options:", SwingConstants.RIGHT));
    inputPanel.add(recurrencePanel);
    return inputPanel;
  }

  private JPanel createRecurrencePanel() {
    JPanel daysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
    daysPanel.setBackground(Color.WHITE);
    monCheck = createRepeatCheckBox("M");
    tueCheck = createRepeatCheckBox("T");
    wedCheck = createRepeatCheckBox("W");
    thuCheck = createRepeatCheckBox("R");
    friCheck = createRepeatCheckBox("F");
    satCheck = createRepeatCheckBox("S");
    sunCheck = createRepeatCheckBox("U");
    daysPanel.add(monCheck);
    daysPanel.add(tueCheck);
    daysPanel.add(wedCheck);
    daysPanel.add(thuCheck);
    daysPanel.add(friCheck);
    daysPanel.add(satCheck);
    daysPanel.add(sunCheck);
    forTimesRadioButton = new JRadioButton("For times", true);
    untilRadioButton = new JRadioButton("Until date");
    forTimesRadioButton.setEnabled(false);
    untilRadioButton.setEnabled(false);
    ButtonGroup recurrenceGroup = new ButtonGroup();
    recurrenceGroup.add(forTimesRadioButton);
    recurrenceGroup.add(untilRadioButton);
    JPanel recTypePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
    recTypePanel.setBackground(Color.WHITE);
    recTypePanel.add(forTimesRadioButton);
    recTypePanel.add(untilRadioButton);
    recurrenceValuePanel = new JPanel(new CardLayout());
    timesSpinner = new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
    timesSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
    untilSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor untilDateEditor = new JSpinner.DateEditor(untilSpinner,
        "yyyy-MM-dd'T'HH:mm");
    untilSpinner.setEditor(untilDateEditor);
    untilSpinner.setValue(new Date());
    recurrenceValuePanel.add(timesSpinner, "times");
    recurrenceValuePanel.add(untilSpinner, "until");
    ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "times");
    JPanel recurrencePanel = new JPanel(new BorderLayout());
    recurrencePanel.setBackground(Color.WHITE);
    recurrencePanel.add(daysPanel, BorderLayout.NORTH);
    recurrencePanel.add(recTypePanel, BorderLayout.CENTER);
    recurrencePanel.add(recurrenceValuePanel, BorderLayout.SOUTH);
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
    forTimesRadioButton.addActionListener(e ->
        ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "times"));
    untilRadioButton.addActionListener(e ->
        ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "until"));

    return recurrencePanel;
  }

  private JCheckBox createRepeatCheckBox(String text) {
    JCheckBox checkBox = new JCheckBox(text);
    checkBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
    checkBox.setBackground(Color.WHITE);
    return checkBox;
  }

  private JPanel createButtonPanel() {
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
    submitButton.addActionListener(e -> onSubmit());
    cancelButton.addActionListener(e -> onCancel());

    return buttonPanel;
  }

  private void onSubmit() {
    if (!validateInput()) {
      return;
    }
    result = gatherResult();
    submitted = true;
    setVisible(false);
  }

  private void onCancel() {
    submitted = false;
    setVisible(false);
  }

  /**
   * This method is used as an validation to check if the user entered correct information or not.
   * It shows a message if the event name is empty, or if recurrence is selected without a day or a
   * valid count.
   *
   * @return true if the input is valid, false otherwise.
   */
  private boolean validateInput() {
    if (eventNameField.getText().trim().isEmpty()) {
      JOptionPane.showMessageDialog(this,
          "Event Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
      return false;
    }
    if (recurringCheckBox.isSelected()) {
      if (!(monCheck.isSelected() || tueCheck.isSelected() || wedCheck.isSelected()
          || thuCheck.isSelected() || friCheck.isSelected() || satCheck.isSelected()
          || sunCheck.isSelected())) {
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

  /**
   * This method is used to collects the data entered by the user and creates a CreateEventDTO
   * object.
   *
   * @return a CreateEventDTO with all the event details from the input fields.
   */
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
      if (monCheck.isSelected()) {
        daysBuilder.append("M");
      }
      if (tueCheck.isSelected()) {
        daysBuilder.append("T");
      }
      if (wedCheck.isSelected()) {
        daysBuilder.append("W");
      }
      if (thuCheck.isSelected()) {
        daysBuilder.append("R");
      }
      if (friCheck.isSelected()) {
        daysBuilder.append("F");
      }
      if (satCheck.isSelected()) {
        daysBuilder.append("S");
      }
      if (sunCheck.isSelected()) {
        daysBuilder.append("U");
      }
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
    return new CreateEventDTO(eventName, startValue, endValue, description, location, isPrivate,
        recurringOptions);
  }

  /**
   * This method is to show the dialog. After the dialog closes, it returns a CreateEventDTO if the
   * user has provided valid input.
   *
   * @return a CreateEventDTO with event details, or null if the dialog was canceled.
   */
  public CreateEventDTO showDialog() {
    setVisible(true);
    return submitted ? result : null;
  }
}
