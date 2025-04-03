package view;

import controller.Features;
import controller.IController;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.time.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * SwingCalendarView implements ICalendarView and provides a modern-looking UI
 * for your calendar application. This version removes the left-hand calendar list
 * and bottom event buttons. Instead, when a user clicks on a date (in the month view)
 * the user can create or edit events. All events created in the month view are
 * displayed in the week view, which is read-only and shows only the event subject
 * in the hour cell corresponding to the event’s start time. Now, queries for events
 * are appended with the active calendar to ensure events from other calendars do not appear.
 */
public class SwingCalendarView extends JFrame implements ICalendarView {

  private Features features;
  private JFrame frame;
  private JPanel calendarPanel;
  private JLabel monthLabel;
  private YearMonth currentYearMonth;
  private JLabel activeCalendarLabel;
  private String activeCalendarName;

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

    // Top panel: Navigation and active calendar label
    JPanel topPanel = new JPanel(new BorderLayout());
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
    activeCalendarLabel = new JLabel("Active Calendar: " + activeCalendarName, SwingConstants.CENTER);
    activeCalendarLabel.setForeground(Color.BLUE);
    topPanel.add(navigationPanel, BorderLayout.NORTH);
    topPanel.add(activeCalendarLabel, BorderLayout.SOUTH);
    frame.add(topPanel, BorderLayout.NORTH);

    // Center panel: Calendar grid
    calendarPanel = new JPanel(new GridLayout(0, 7));
    refreshCalendarPanel();
    frame.add(calendarPanel, BorderLayout.CENTER);

    // Bottom panel: Control buttons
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

  // The view now calls a high-level method on features to get events for a day.
  private void showEventsForDay(LocalDate date) {
    String events = features.getEventsOn(date.toString());
    int option = JOptionPane.showOptionDialog(frame, events, "Events on " + date,
        JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE,
        null, new String[]{"OK", "Edit Event"}, "OK");
    if (option == 1) { // "Edit Event" selected
      editSingleEventDialog();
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
      String subject = eventNameField.getText().trim();
      String start = startField.getText().trim();
      String end = endField.getText().trim();
      String description = descriptionField.getText().trim();
      String location = locationField.getText().trim();
      boolean isPrivate = privateCheckBox.isSelected();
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
      features.createEvent(subject, start, end, description, location, isPrivate, recurringOptions);
      refreshCalendarPanel();
    }
  }

  private void createCalendarDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField calendarNameField = new JTextField();
    JTextField timezoneField = new JTextField(ZoneId.systemDefault().toString());
    panel.add(new JLabel("Calendar Name:")); panel.add(calendarNameField);
    panel.add(new JLabel("Timezone:")); panel.add(timezoneField);
    int res = JOptionPane.showConfirmDialog(frame, panel, "Create New Calendar",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      String name = calendarNameField.getText().trim();
      String timezone = timezoneField.getText().trim();
      features.createCalendar(name, timezone);
      features.switchCalendar(name);
      activeCalendarName = name;
      activeCalendarLabel.setText("Active Calendar: " + activeCalendarName);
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
      features.editMultipleEvents(propertyField.getText().trim(), eventNameField.getText().trim(), from,
          newValueField.getText().trim());
      refreshCalendarPanel();
    }
  }

  @Override
  public void input() {
    // Not used in the GUI.
  }
}
