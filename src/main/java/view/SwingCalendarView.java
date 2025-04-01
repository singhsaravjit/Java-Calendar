package view;

import java.io.File;
import java.time.YearMonth;
import controller.IController;
import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import java.time.ZoneId;

public class SwingCalendarView implements ICalendarView{

  private IController controller;
  private JFrame frame;
  private JPanel calendarPanel;
  private JLabel monthLabel;
  private YearMonth currentYearMonth;
  private JLabel activeCalendarLabel;
  private String activeCalendarName;


  public SwingCalendarView(IController controller) {
    this.controller = controller;
    this.currentYearMonth = YearMonth.now();
    initDefaultCalendar();
    initialize();
  }

  private void initDefaultCalendar() {
    String defaultCalendarName = "Default";
    String systemTimezone = ZoneId.systemDefault().toString();
    controller.processInput("create calendar --name " + defaultCalendarName + " --timezone " + systemTimezone);
    controller.processInput("use calendar --name " + defaultCalendarName);
    activeCalendarName = defaultCalendarName;
  }

  private void initialize() {
    frame = new JFrame("Calendar Application");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setSize(800, 600);
    frame.setLayout(new BorderLayout());

    // Create navigation panel for month controls.
    JPanel navigationPanel = new JPanel();
    JButton prevButton = new JButton("Previous Month");
    JButton nextButton = new JButton("Next Month");
    monthLabel = new JLabel("", SwingConstants.CENTER);
    updateMonthLabel();
    prevButton.addActionListener(e -> {
      currentYearMonth = currentYearMonth.minusMonths(1);
      updateMonthLabel();
      refreshCalendarPanel();
    });
    nextButton.addActionListener(e -> {
      currentYearMonth = currentYearMonth.plusMonths(1);
      updateMonthLabel();
      refreshCalendarPanel();
    });
    navigationPanel.add(prevButton);
    navigationPanel.add(monthLabel);
    navigationPanel.add(nextButton);

    // Create active calendar label.
    activeCalendarLabel = new JLabel("Active Calendar: " + activeCalendarName, SwingConstants.CENTER);
    activeCalendarLabel.setForeground(Color.BLUE);

    // Create a top panel combining both navigationPanel and activeCalendarLabel.
    JPanel topPanel = new JPanel(new BorderLayout());
    topPanel.add(navigationPanel, BorderLayout.NORTH);
    topPanel.add(activeCalendarLabel, BorderLayout.SOUTH);

    // Add the topPanel only to the frame's NORTH region.
    frame.add(topPanel, BorderLayout.NORTH);

    // Create calendar panel.
    calendarPanel = new JPanel(new GridLayout(0, 7));
    refreshCalendarPanel();
    frame.add(calendarPanel, BorderLayout.CENTER);

    // Create control panel with buttons.
    JPanel controlPanel = new JPanel();
    JButton createEventButton = new JButton("Create Event");
    createEventButton.addActionListener(e -> createEventDialog());
    controlPanel.add(createEventButton);
    JButton switchCalendarButton = new JButton("Switch Calendar");
    switchCalendarButton.addActionListener(e -> switchCalendarDialog());
    controlPanel.add(switchCalendarButton);
    JButton editSingleEventButton = new JButton("Edit Single Event");
    editSingleEventButton.addActionListener(e -> editSingleEventDialog());
    controlPanel.add(editSingleEventButton);
    JButton editMultipleEventsButton = new JButton("Edit Multiple Events");
    editMultipleEventsButton.addActionListener(e -> editMultipleEventsDialog());
    controlPanel.add(editMultipleEventsButton);
    JButton createCalendarButton = new JButton("Create Calendar");
    createCalendarButton.addActionListener(e -> createCalendarDialog());
    controlPanel.add(createCalendarButton);
    // NEW: Add Import Calendar button
    JButton importCalendarButton = new JButton("Import Calendar");
    importCalendarButton.addActionListener(e -> importCalendarDialog());
    controlPanel.add(importCalendarButton);
    JButton exportCalendarButton = new JButton("Export Calendar");
    exportCalendarButton.addActionListener(e -> exportCalendarDialog());
    controlPanel.add(exportCalendarButton);
    frame.add(controlPanel, BorderLayout.SOUTH);

    frame.setVisible(true);
  }


  private void updateMonthLabel() {
    monthLabel.setText(currentYearMonth.getMonth().toString() + " " + currentYearMonth.getYear());
  }

  private void refreshCalendarPanel() {
    calendarPanel.removeAll();
    String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    for (String day : dayNames) {
      JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
      dayLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
      calendarPanel.add(dayLabel);
    }
    LocalDate firstOfMonth = currentYearMonth.atDay(1);
    int firstDayIndex = firstOfMonth.getDayOfWeek().getValue() % 7;

    for (int i = 0; i < firstDayIndex; i++) {
      calendarPanel.add(new JLabel(""));
    }
    int daysInMonth = currentYearMonth.lengthOfMonth();
    for (int day = 1; day <= daysInMonth; day++) {
      LocalDate date = currentYearMonth.atDay(day);
      JButton dayButton = new JButton(String.valueOf(day));
      dayButton.addActionListener(e -> showEventsForDay(date));
      calendarPanel.add(dayButton);
    }
    calendarPanel.revalidate();
    calendarPanel.repaint();
  }
  private void showEventsForDay(LocalDate date) {
    String command = "print events on " + date.toString();
    String result = controller.processInput(command);
    if (result.contains("- Event")) {
      // Show option dialog with "OK" and "Edit" buttons.
      int option = JOptionPane.showOptionDialog(
          frame,
          result,
          "Events on " + date.toString(),
          JOptionPane.YES_NO_OPTION,
          JOptionPane.INFORMATION_MESSAGE,
          null,
          new String[]{"OK", "Edit Event"},
          "OK");
      if (option == 1) { // "Edit Event" selected
        editEventForDay(date);
      }
    } else {
      // No events found or error message; simply show it.
      JOptionPane.showMessageDialog(frame, result, "Events on " + date.toString(), JOptionPane.INFORMATION_MESSAGE);
    }
  }

private void editEventForDay(LocalDate date) {
  JPanel panel = new JPanel(new GridLayout(0, 2));
  // Pre-fill the start field with the selected date as default.
  JTextField eventNameField = new JTextField();
  JTextField startField = new JTextField(date.toString() + "THH:mm"); // User must enter proper time
  JTextField endField = new JTextField(date.toString() + "THH:mm");
  JTextField propertyField = new JTextField();
  JTextField newValueField = new JTextField();

  panel.add(new JLabel("Event Name:"));
  panel.add(eventNameField);
  panel.add(new JLabel("Start DateTime:"));
  panel.add(startField);
  panel.add(new JLabel("End DateTime:"));
  panel.add(endField);
  panel.add(new JLabel("Property to Edit:"));
  panel.add(propertyField);
  panel.add(new JLabel("New Value:"));
  panel.add(newValueField);

  int result = JOptionPane.showConfirmDialog(frame, panel, "Edit Event on " + date.toString(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
  if (result == JOptionPane.OK_OPTION) {
    String command = "edit event " + propertyField.getText().trim() + " \"" + eventNameField.getText().trim() +
        "\" from " + startField.getText().trim() + " to " + endField.getText().trim() +
        " with " + newValueField.getText().trim();
    String response = controller.processInput(command);
    JOptionPane.showMessageDialog(frame, response, "Edit Event", JOptionPane.INFORMATION_MESSAGE);
    refreshCalendarPanel();
  }
}



  private void createEventDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField eventNameField = new JTextField();
    JTextField startField = new JTextField("yyyy-MM-ddTHH:mm");
    JTextField endField = new JTextField("yyyy-MM-ddTHH:mm");
    JTextField descriptionField = new JTextField();
    JTextField locationField = new JTextField();
    JCheckBox privateCheckBox = new JCheckBox("Private");

    JCheckBox recurringCheckBox = new JCheckBox("Recurring");
    JTextField recurrenceDaysField = new JTextField();
    recurrenceDaysField.setEnabled(false);

    JRadioButton forTimesRadioButton = new JRadioButton("For times", true);
    JRadioButton untilRadioButton = new JRadioButton("Until date");
    forTimesRadioButton.setEnabled(false);
    untilRadioButton.setEnabled(false);
    ButtonGroup recurrenceGroup = new ButtonGroup();
    recurrenceGroup.add(forTimesRadioButton);
    recurrenceGroup.add(untilRadioButton);

    JTextField recurrenceValueField = new JTextField();
    recurrenceValueField.setEnabled(false);

    // When the recurring checkbox is selected, enable extra fields
    recurringCheckBox.addActionListener(e -> {
      boolean selected = recurringCheckBox.isSelected();
      recurrenceDaysField.setEnabled(selected);
      forTimesRadioButton.setEnabled(selected);
      untilRadioButton.setEnabled(selected);
      recurrenceValueField.setEnabled(selected);
    });

    panel.add(new JLabel("Event Name:"));
    panel.add(eventNameField);
    panel.add(new JLabel("Start DateTime:"));
    panel.add(startField);
    panel.add(new JLabel("End DateTime:"));
    panel.add(endField);
    panel.add(new JLabel("Description:"));
    panel.add(descriptionField);
    panel.add(new JLabel("Location:"));
    panel.add(locationField);
    panel.add(new JLabel("Is Private:"));
    panel.add(privateCheckBox);

    panel.add(new JLabel("Recurring:"));
    panel.add(recurringCheckBox);
    panel.add(new JLabel("Recurrence Days (e.g., MTW):"));
    panel.add(recurrenceDaysField);
    panel.add(new JLabel("Recurrence Type:"));
    JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    radioPanel.add(forTimesRadioButton);
    radioPanel.add(untilRadioButton);
    panel.add(radioPanel);
    panel.add(new JLabel("Recurrence Value:")); // number of times or end date
    panel.add(recurrenceValueField);

    int result = JOptionPane.showConfirmDialog(frame, panel, "Create New Event", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (result == JOptionPane.OK_OPTION) {
      String command = "create event \"" + eventNameField.getText().trim() + "\" from " +
          startField.getText().trim() + " to " + endField.getText().trim();
      if (!descriptionField.getText().trim().isEmpty()) {
        command += " description " + descriptionField.getText().trim();
      }
      if (!locationField.getText().trim().isEmpty()) {
        command += " location " + locationField.getText().trim();
      }
      command += privateCheckBox.isSelected() ? " private" : " public";
      if (recurringCheckBox.isSelected()) {
        String days = recurrenceDaysField.getText().trim();
        if (!days.isEmpty()) {
          command += " repeats " + days;
          if (forTimesRadioButton.isSelected()) {
            String times = recurrenceValueField.getText().trim();
            command += " for " + times + " times";
          } else if (untilRadioButton.isSelected()) {
            String untilDate = recurrenceValueField.getText().trim();
            command += " until " + untilDate;
          }
        }
      }
      // Process the command and show response
      String response = controller.processInput(command);
      JOptionPane.showMessageDialog(frame, response, "Create Event", JOptionPane.INFORMATION_MESSAGE);
      refreshCalendarPanel();
    }
  }

  private void createCalendarDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField calendarNameField = new JTextField();
    JTextField timezoneField = new JTextField(ZoneId.systemDefault().toString());
    panel.add(new JLabel("Calendar Name:"));
    panel.add(calendarNameField);
    panel.add(new JLabel("Timezone:"));
    panel.add(timezoneField);

    int result = JOptionPane.showConfirmDialog(frame, panel, "Create New Calendar", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (result == JOptionPane.OK_OPTION) {
      String name = calendarNameField.getText().trim();
      String timezone = timezoneField.getText().trim();
      String command = "create calendar --name " + name + " --timezone " + timezone;
      String response = controller.processInput(command);
      JOptionPane.showMessageDialog(frame, response, "Create Calendar", JOptionPane.INFORMATION_MESSAGE);
      // If calendar creation successful, switch to it.
      if (response.contains("Calendar created")) {
        controller.processInput("use calendar --name " + name);
      }
    }
  }

  // NEW: Method to switch the current active calendar via a dialog
  private void switchCalendarDialog() {
    String newCalendar = JOptionPane.showInputDialog(frame, "Enter calendar name to switch to:", "Switch Calendar", JOptionPane.PLAIN_MESSAGE);
    if (newCalendar != null && !newCalendar.trim().isEmpty()) {
      String command = "use calendar --name " + newCalendar.trim();
      try {
        String response = controller.processInput(command);
        // If no exception, update the active calendar name and label.
        activeCalendarName = newCalendar.trim();
        activeCalendarLabel.setText("Active Calendar: " + activeCalendarName);
        JOptionPane.showMessageDialog(frame, response, "Switch Calendar", JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void editSingleEventDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField eventNameField = new JTextField();
    JTextField startField = new JTextField("yyyy-MM-ddTHH:mm");
    JTextField endField = new JTextField("yyyy-MM-ddTHH:mm");
    JTextField propertyField = new JTextField();
    JTextField newValueField = new JTextField();

    panel.add(new JLabel("Event Name:"));
    panel.add(eventNameField);
    panel.add(new JLabel("Start DateTime:"));
    panel.add(startField);
    panel.add(new JLabel("End DateTime:"));
    panel.add(endField);
    panel.add(new JLabel("Property to Edit:"));
    panel.add(propertyField);
    panel.add(new JLabel("New Value:"));
    panel.add(newValueField);

    int result = JOptionPane.showConfirmDialog(frame, panel, "Edit Single Event", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (result == JOptionPane.OK_OPTION) {
      // Build command for editing a single event (calls editSingleEvent method)
      String command = "edit event " + propertyField.getText().trim() + " \"" + eventNameField.getText().trim() +
          "\" from " + startField.getText().trim() + " to " + endField.getText().trim() +
          " with " + newValueField.getText().trim();
      String response = controller.processInput(command);
      JOptionPane.showMessageDialog(frame, response, "Edit Single Event", JOptionPane.INFORMATION_MESSAGE);
      refreshCalendarPanel();
    }
  }

  // NEW: Dialog to edit multiple events (by name; optionally with a start date filter)
  private void editMultipleEventsDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField eventNameField = new JTextField();
    JTextField propertyField = new JTextField();
    JTextField newValueField = new JTextField();
    JTextField fromField = new JTextField("yyyy-MM-ddTHH:mm (optional)");

    panel.add(new JLabel("Event Name:"));
    panel.add(eventNameField);
    panel.add(new JLabel("Property to Edit:"));
    panel.add(propertyField);
    panel.add(new JLabel("New Value:"));
    panel.add(newValueField);
    panel.add(new JLabel("From DateTime (optional):"));
    panel.add(fromField);

    int result = JOptionPane.showConfirmDialog(frame, panel, "Edit Multiple Events",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (result == JOptionPane.OK_OPTION) {
      String eventName = eventNameField.getText().trim();
      String property = propertyField.getText().trim();
      String newValue = newValueField.getText().trim();
      String fromValue = fromField.getText().trim();
      String command;
      if (fromValue.isEmpty() || fromValue.equals("yyyy-MM-ddTHH:mm (optional)")) {
        // Edit all events with the matching name (calls editEvents)
        command = "edit events " + property + " \"" + eventName + "\" " + newValue;
      } else {
        // Edit events with matching name that start at or after the given time (calls editEventsFrom)
        command = "edit events " + property + " \"" + eventName + "\" from " + fromValue + " with "
            + newValue;
      }
      String response = controller.processInput(command);
      JOptionPane.showMessageDialog(frame, response, "Edit Multiple Events",
          JOptionPane.INFORMATION_MESSAGE);
      refreshCalendarPanel();
    }
  }

  private void importCalendarDialog() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Import Calendar from CSV");
    int userSelection = fileChooser.showOpenDialog(frame);
    if (userSelection == JFileChooser.APPROVE_OPTION) {
      File fileToImport = fileChooser.getSelectedFile();
      // Build the command with the absolute file path.
      String command = "import cal " + fileToImport.getAbsolutePath();
      String response = controller.processInput(command);
      JOptionPane.showMessageDialog(frame, response, "Import Calendar", JOptionPane.INFORMATION_MESSAGE);
      refreshCalendarPanel();
    }
  }

  private void exportCalendarDialog() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Export Calendar to CSV");
    int userSelection = fileChooser.showSaveDialog(frame);
    if (userSelection == JFileChooser.APPROVE_OPTION) {
      File fileToSave = fileChooser.getSelectedFile();
      String command = "export cal " + fileToSave.getAbsolutePath();
      String response = controller.processInput(command);
      JOptionPane.showMessageDialog(frame, response, "Export Calendar", JOptionPane.INFORMATION_MESSAGE);
    }
  }

  @Override
  public void input() {

  }
}
