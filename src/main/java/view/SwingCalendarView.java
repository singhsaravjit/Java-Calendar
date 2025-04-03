package view;

import controller.Features;
import java.time.YearMonth;
import java.time.LocalDate;
import java.time.ZoneId;
import java.awt.*;
import javax.swing.*;

public class SwingCalendarView implements ICalendarView {

  private Features features;
  private JFrame frame;
  private JPanel calendarPanel;
  private JLabel monthLabel;
  private YearMonth currentYearMonth;
  private JLabel activeCalendarLabel;
  private String activeCalendarName;

  // Dropdown for switching calendars.
  private JComboBox<String> calendarDropdown;

  // For demonstration, we maintain a model for the dropdown.
  // Initially, it contains only the default calendar.
  private DefaultComboBoxModel<String> calendarModel = new DefaultComboBoxModel<>(new String[] { "Default" });

  public SwingCalendarView(Features features) {
    this.features = features;
    this.currentYearMonth = YearMonth.now();
    initDefaultCalendar();
    initialize();
  }

  private void initDefaultCalendar() {
    String defaultCalendarName = "Default";
    String systemTimezone = ZoneId.systemDefault().toString();
    features.createCalendar(defaultCalendarName, systemTimezone);
    features.switchCalendar(defaultCalendarName);
    activeCalendarName = defaultCalendarName;
  }

  private void initialize() {
    frame = new JFrame("Calendar Application");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setSize(800, 600);
    frame.setLayout(new BorderLayout());

    // Top panel: Navigation and active calendar label + calendar dropdown.
    JPanel topPanel = new JPanel(new BorderLayout());

    // Navigation panel.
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

    // TODO: Create dropdown for switching calendars.
    JPanel switchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    calendarDropdown = new JComboBox<>(calendarModel);
    calendarDropdown.setSelectedItem(activeCalendarName);
    calendarDropdown.addActionListener(e -> {
      String selected = (String) calendarDropdown.getSelectedItem();
      if (selected != null && !selected.equals(activeCalendarName)) {
        features.switchCalendar(selected);
        activeCalendarName = selected;
        activeCalendarLabel.setText("Active Calendar: " + activeCalendarName);
        refreshCalendarPanel();
      }
    });
    switchPanel.add(new JLabel("Switch Calendar:"));
    switchPanel.add(calendarDropdown);

    activeCalendarLabel = new JLabel("Active Calendar: " + activeCalendarName, SwingConstants.CENTER);
    activeCalendarLabel.setForeground(Color.BLUE);

    topPanel.add(navigationPanel, BorderLayout.CENTER);
    topPanel.add(switchPanel, BorderLayout.EAST);
    topPanel.add(activeCalendarLabel, BorderLayout.SOUTH);
    frame.add(topPanel, BorderLayout.NORTH);

    // Center panel: Calendar grid.
    calendarPanel = new JPanel(new GridLayout(0, 7));
    refreshCalendarPanel();
    frame.add(calendarPanel, BorderLayout.CENTER);

    // Bottom panel: Control buttons.
    JPanel controlPanel = new JPanel();
    JButton createEventButton = new JButton("Create Event");
    createEventButton.addActionListener(e -> createEventDialog());
    controlPanel.add(createEventButton);

    JButton editSingleEventButton = new JButton("Edit Single Event");
    editSingleEventButton.addActionListener(e -> editSingleEventDialog());
    controlPanel.add(editSingleEventButton);

    JButton editMultipleEventsButton = new JButton("Edit Multiple Events");
    editMultipleEventsButton.addActionListener(e -> editMultipleEventsDialog());
    controlPanel.add(editMultipleEventsButton);

    JButton createCalendarButton = new JButton("Create Calendar");
    createCalendarButton.addActionListener(e -> createCalendarDialog());
    controlPanel.add(createCalendarButton);

    JButton editCalendarButton = new JButton("Edit Calendar");
    editCalendarButton.addActionListener(e -> editCalendarDialog());
    controlPanel.add(editCalendarButton);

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
    String events = features.getEventsOn(date.toString());
    Object[] options;
    // TODO: If no events exist, offer "Create Event" and "Cancel" options.
    if (events == null || events.isEmpty() || events.contains("No events")) {
      options = new String[] {"Create Event", "Cancel"};
    } else {
      // TODO: When events exist, offer both "Create Event" and "Edit Event" options.
      options = new String[] {"Create Event", "Edit Event", "Cancel"};
    }
    int option = JOptionPane.showOptionDialog(frame, events, "Events on " + date,
        JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
        null, options, options[0]);
    if (option == 0) {
      // "Create Event" selected: call the overloaded createEventDialog with the date.
      createEventDialog(date);
    } else if (option == 1 && !(events == null || events.isEmpty() || events.contains("No events"))) {
      // "Edit Event" selected when events exist.
      editSingleEventDialog();
    }
    // Otherwise do nothing.
  }

  // TODO: New overloaded createEventDialog that pre-populates start and end times based on the selected date.
  private void createEventDialog(LocalDate date) {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField eventNameField = new JTextField();
    // Pre-populate start and end fields with the selected date.
    String defaultStart = date.toString() + "T09:00";
    String defaultEnd = date.toString() + "T10:00";
    JTextField startField = new JTextField(defaultStart);
    JTextField endField = new JTextField(defaultEnd);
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
    recurringCheckBox.addActionListener(e -> {
      boolean selected = recurringCheckBox.isSelected();
      recurrenceDaysField.setEnabled(selected);
      forTimesRadioButton.setEnabled(selected);
      untilRadioButton.setEnabled(selected);
      recurrenceValueField.setEnabled(selected);
    });

    panel.add(new JLabel("Event Name:"));       panel.add(eventNameField);
    panel.add(new JLabel("Start DateTime:"));     panel.add(startField);
    panel.add(new JLabel("End DateTime:"));       panel.add(endField);
    panel.add(new JLabel("Description:"));        panel.add(descriptionField);
    panel.add(new JLabel("Location:"));           panel.add(locationField);
    panel.add(new JLabel("Private:"));            panel.add(privateCheckBox);
    panel.add(new JLabel("Recurring:"));          panel.add(recurringCheckBox);
    panel.add(new JLabel("Recurrence Days (e.g., MTW):")); panel.add(recurrenceDaysField);
    panel.add(new JLabel("Recurrence Type:"));
    JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    radioPanel.add(forTimesRadioButton);
    radioPanel.add(untilRadioButton);
    panel.add(radioPanel);
    panel.add(new JLabel("Recurrence Value:"));   panel.add(recurrenceValueField);

    int res = JOptionPane.showConfirmDialog(frame, panel, "Create New Event on " + date.toString(),
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      String recurringOptions = "";
      if (recurringCheckBox.isSelected()) {
        String days = recurrenceDaysField.getText().trim();
        if (!days.isEmpty()) {
          recurringOptions = "repeats " + days;
          if (forTimesRadioButton.isSelected()) {
            recurringOptions += " for " + recurrenceValueField.getText().trim() + " times";
          } else if (untilRadioButton.isSelected()) {
            recurringOptions += " until " + recurrenceValueField.getText().trim();
          }
        }
      }
      try{
      features.createEvent(eventNameField.getText().trim(), startField.getText().trim(),
          endField.getText().trim(), descriptionField.getText().trim(),
          locationField.getText().trim(), privateCheckBox.isSelected(), recurringOptions);
      JOptionPane.showMessageDialog(frame, "Event Created", "Create Event", JOptionPane.INFORMATION_MESSAGE);
    } catch(Exception ex) {
      JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
      refreshCalendarPanel();
    }
  }


  // --- Dialog methods remain unchanged ---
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
    recurringCheckBox.addActionListener(e -> {
      boolean selected = recurringCheckBox.isSelected();
      recurrenceDaysField.setEnabled(selected);
      forTimesRadioButton.setEnabled(selected);
      untilRadioButton.setEnabled(selected);
      recurrenceValueField.setEnabled(selected);
    });
    panel.add(new JLabel("Event Name:"));       panel.add(eventNameField);
    panel.add(new JLabel("Start DateTime:"));     panel.add(startField);
    panel.add(new JLabel("End DateTime:"));       panel.add(endField);
    panel.add(new JLabel("Description:"));        panel.add(descriptionField);
    panel.add(new JLabel("Location:"));           panel.add(locationField);
    panel.add(new JLabel("Private:"));            panel.add(privateCheckBox);
    panel.add(new JLabel("Recurring:"));          panel.add(recurringCheckBox);
    panel.add(new JLabel("Recurrence Days (e.g., MTW):")); panel.add(recurrenceDaysField);
    panel.add(new JLabel("Recurrence Type:"));
    JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    radioPanel.add(forTimesRadioButton);
    radioPanel.add(untilRadioButton);
    panel.add(radioPanel);
    panel.add(new JLabel("Recurrence Value:"));   panel.add(recurrenceValueField);

    int res = JOptionPane.showConfirmDialog(frame, panel, "Create New Event",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      String recurringOptions = "";
      if (recurringCheckBox.isSelected()) {
        String days = recurrenceDaysField.getText().trim();
        if (!days.isEmpty()) {
          recurringOptions = "repeats " + days;
          if (forTimesRadioButton.isSelected()) {
            recurringOptions += " for " + recurrenceValueField.getText().trim() + " times";
          } else if (untilRadioButton.isSelected()) {
            recurringOptions += " until " + recurrenceValueField.getText().trim();
          }
        }
      }
      try {
        features.createEvent(eventNameField.getText().trim(), startField.getText().trim(),
            endField.getText().trim(), descriptionField.getText().trim(),
            locationField.getText().trim(), privateCheckBox.isSelected(), recurringOptions);
        JOptionPane.showMessageDialog(frame, "Event Created", "Create Event", JOptionPane.INFORMATION_MESSAGE);
    } catch(Exception ex) {
      JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
    refreshCalendarPanel();
    }
  }

  private void createCalendarDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField calendarNameField = new JTextField();
    // TODO: Replace the timezone text field with a dropdown.
    JComboBox<String> timezoneCombo = new JComboBox<>(getTimeZoneIDs());
    // Set the default timezone to the system default.
    timezoneCombo.setSelectedItem(ZoneId.systemDefault().toString());

    panel.add(new JLabel("Calendar Name:"));
    panel.add(calendarNameField);
    panel.add(new JLabel("Timezone:"));
    panel.add(timezoneCombo);

    int res = JOptionPane.showConfirmDialog(frame, panel, "Create New Calendar",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      String name = calendarNameField.getText().trim();
      String timezone = (String) timezoneCombo.getSelectedItem();
      try {
        // TODO: Call the features method and handle potential errors.
        features.createCalendar(name, timezone);
        // Add the new calendar to the dropdown without removing existing ones.
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) calendarDropdown.getModel();
        if (model.getIndexOf(name) == -1) {
          model.addElement(name);
        }
        JOptionPane.showMessageDialog(frame, "Calendar created successfully.", "Create Calendar", JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }


  private String[] getTimeZoneIDs() {
    java.util.TreeSet<String> zones = new java.util.TreeSet<>(ZoneId.getAvailableZoneIds());
    return zones.toArray(new String[0]);
  }

  private void editCalendarDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField calendarNameField = new JTextField(activeCalendarName);
    panel.add(new JLabel("Calendar Name:"));
    panel.add(calendarNameField);
    String[] properties = {"Name", "Timezone"};
    JComboBox<String> propertyCombo = new JComboBox<>(properties);
    panel.add(new JLabel("Property to Edit:"));
    panel.add(propertyCombo);
    JTextField newValueField = new JTextField();
    panel.add(new JLabel("New Value:"));
    panel.add(newValueField);
    int res = JOptionPane.showConfirmDialog(frame, panel, "Edit Calendar",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      String calName = calendarNameField.getText().trim();
      String property = propertyCombo.getSelectedItem().toString().toLowerCase();
      String newValue = newValueField.getText().trim();
      features.editCalendar(calName, property, newValue);
      if (calName.equalsIgnoreCase(activeCalendarName) && property.equals("name")) {
        // Update active calendar name and label.
        activeCalendarName = newValue;
        activeCalendarLabel.setText("Active Calendar: " + activeCalendarName);
        // TODO: Update the dropdown model to reflect the changed calendar name.
        int index = calendarModel.getIndexOf(calName);
        if (index != -1) {
          calendarModel.removeElementAt(index);
          calendarModel.insertElementAt(newValue, index);
          calendarDropdown.setSelectedItem(newValue);
        }
      }
      JOptionPane.showMessageDialog(frame, "Calendar updated successfully.", "Edit Calendar", JOptionPane.INFORMATION_MESSAGE);
    }
  }


  private void editSingleEventDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField eventNameField = new JTextField();
    JTextField startField = new JTextField("yyyy-MM-ddTHH:mm");
    JTextField endField = new JTextField("yyyy-MM-ddTHH:mm");
    JTextField propertyField = new JTextField();
    JTextField newValueField = new JTextField();
    panel.add(new JLabel("Event Name:")); panel.add(eventNameField);
    panel.add(new JLabel("Start DateTime:")); panel.add(startField);
    panel.add(new JLabel("End DateTime:")); panel.add(endField);
    panel.add(new JLabel("Property to Edit:")); panel.add(propertyField);
    panel.add(new JLabel("New Value:")); panel.add(newValueField);
    int res = JOptionPane.showConfirmDialog(frame, panel, "Edit Single Event",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      features.editSingleEvent(propertyField.getText().trim(),
          eventNameField.getText().trim(), startField.getText().trim(),
          endField.getText().trim(), newValueField.getText().trim());
      refreshCalendarPanel();
    }
  }

  private void editMultipleEventsDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField eventNameField = new JTextField();
    JTextField propertyField = new JTextField();
    JTextField newValueField = new JTextField();
    JTextField fromField = new JTextField("yyyy-MM-ddTHH:mm (optional)");
    panel.add(new JLabel("Event Name:")); panel.add(eventNameField);
    panel.add(new JLabel("Property to Edit:")); panel.add(propertyField);
    panel.add(new JLabel("New Value:")); panel.add(newValueField);
    panel.add(new JLabel("From DateTime (optional):")); panel.add(fromField);
    int res = JOptionPane.showConfirmDialog(frame, panel, "Edit Multiple Events",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      String from = fromField.getText().trim();
      if (from.equals("yyyy-MM-ddTHH:mm (optional)")) {
        from = "";
      }
      features.editMultipleEvents(propertyField.getText().trim(),
          eventNameField.getText().trim(), from, newValueField.getText().trim());
      refreshCalendarPanel();
    }
  }

  @Override
  public void input() {
    // Not used in the GUI version.
  }
}
