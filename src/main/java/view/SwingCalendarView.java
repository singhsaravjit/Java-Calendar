package view;

import controller.IController;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;

public class SwingCalendarView extends JFrame implements ICalendarView {

  private IController controller;
  private JPanel calendarPanel;
  private JLabel monthLabel;
  private YearMonth currentYearMonth;
  private JLabel activeCalendarLabel;
  private String activeCalendarName;
  private Map<String, Color> calendarColors;
  private JComboBox<String> calendarDropdown;

  public SwingCalendarView(IController controller) {
    super("Calendar Application");
    this.controller = controller;
    this.currentYearMonth = YearMonth.now();
    initCalendarColors();
    initDefaultCalendar();
    initialize();
  }

  // Initialize a map of calendar names to colors.
  private void initCalendarColors() {
    calendarColors = new HashMap<>();
    // Pre-defined calendars and their colors.
    calendarColors.put("Default", new Color(200, 200, 200));
    calendarColors.put("Work", Color.BLUE);
    calendarColors.put("Personal", Color.GREEN);
    calendarColors.put("Holidays", Color.RED);
  }

  // Create and use the default calendar.
  private void initDefaultCalendar() {
    String defaultCalendarName = "Default";
    String systemTimezone = ZoneId.systemDefault().toString();
    controller.processInput("create calendar --name " + defaultCalendarName + " --timezone " + systemTimezone);
    controller.processInput("use calendar --name " + defaultCalendarName);
    activeCalendarName = defaultCalendarName;
  }

  private void initialize() {
    // Set Nimbus LookAndFeel for a modern appearance.
    try {
      for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
        if ("Nimbus".equals(info.getName())) {
          UIManager.setLookAndFeel(info.getClassName());
          break;
        }
      }
    } catch (Exception e) {
      // If Nimbus isn't available, fall back to default.
    }

    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(1000, 700);
    setLayout(new BorderLayout(10, 10));
    ((JComponent)getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

    // --- Top Panel: Month Navigation and Calendar Switcher ---
    JPanel topPanel = new JPanel(new BorderLayout(10, 5));

    // Navigation Panel: previous/next month and month label.
    JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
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
    navPanel.add(prevButton);
    navPanel.add(monthLabel);
    navPanel.add(nextButton);

    // Calendar switcher dropdown.
    JPanel calendarSwitchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
    calendarDropdown = new JComboBox<>(getCalendarNames());
    calendarDropdown.setSelectedItem(activeCalendarName);
    calendarDropdown.addActionListener(e -> {
      String selected = (String) calendarDropdown.getSelectedItem();
      if (selected != null && !selected.equals(activeCalendarName)) {
        switchCalendar(selected);
      }
    });
    calendarSwitchPanel.add(new JLabel("Select Calendar:"));
    calendarSwitchPanel.add(calendarDropdown);

    // Active calendar label.
    activeCalendarLabel = new JLabel("Active Calendar: " + activeCalendarName, SwingConstants.CENTER);
    activeCalendarLabel.setForeground(Color.BLUE);

    topPanel.add(navPanel, BorderLayout.CENTER);
    topPanel.add(calendarSwitchPanel, BorderLayout.EAST);
    topPanel.add(activeCalendarLabel, BorderLayout.SOUTH);
    add(topPanel, BorderLayout.NORTH);

    // --- Center: Month View Calendar ---
    calendarPanel = new JPanel(new GridLayout(0, 7, 5, 5));
    refreshCalendarPanel();
    JScrollPane calendarScroll = new JScrollPane(calendarPanel);
    add(calendarScroll, BorderLayout.CENTER);

    // --- Bottom Control Panel: Only Calendar Management Buttons ---
    JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    JButton createCalendarButton = new JButton("Create Calendar");
    createCalendarButton.addActionListener(e -> createCalendarDialog());
    JButton importCalendarButton = new JButton("Import Calendar");
    importCalendarButton.addActionListener(e -> importCalendarDialog());
    JButton exportCalendarButton = new JButton("Export Calendar");
    exportCalendarButton.addActionListener(e -> exportCalendarDialog());
    JButton editCalendarByNameButton = new JButton("Edit Calendar");
    editCalendarByNameButton.addActionListener(e -> editCalendarDialog());
    controlPanel.add(createCalendarButton);
    controlPanel.add(importCalendarButton);
    controlPanel.add(exportCalendarButton);
    controlPanel.add(editCalendarByNameButton);
    add(controlPanel, BorderLayout.SOUTH);

    setLocationRelativeTo(null);
    setVisible(true);
  }

  // Returns an array of calendar names.
  private String[] getCalendarNames() {
    Set<String> keys = calendarColors.keySet();
    return keys.toArray(new String[0]);
  }

  // Switch calendar based on the selected name.
  private void switchCalendar(String calendarName) {
    String command = "use calendar --name " + calendarName;
    String response = controller.processInput(command);
    activeCalendarName = calendarName;
    activeCalendarLabel.setText("Active Calendar: " + activeCalendarName);
    Color bg = calendarColors.getOrDefault(activeCalendarName, Color.LIGHT_GRAY);
    calendarPanel.setBackground(bg);
    JOptionPane.showMessageDialog(this, response, "Switch Calendar", JOptionPane.INFORMATION_MESSAGE);
    refreshCalendarPanel();
  }

  // Update the month label text.
  private void updateMonthLabel() {
    monthLabel.setText(currentYearMonth.getMonth().toString() + " " + currentYearMonth.getYear());
  }

  // Refresh the calendar grid for the current month.
  private void refreshCalendarPanel() {
    calendarPanel.removeAll();
    calendarPanel.setLayout(new GridLayout(0, 7, 5, 5));
    // Headers for days of the week.
    String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    for (String day : dayNames) {
      JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
      dayLabel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
      calendarPanel.add(dayLabel);
    }
    // Determine the starting day index (Sunday as 0).
    LocalDate firstOfMonth = currentYearMonth.atDay(1);
    int dayOfWeekIndex = firstOfMonth.getDayOfWeek().getValue() % 7;
    for (int i = 0; i < dayOfWeekIndex; i++) {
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

  private void editCalendarDialog() {
    JPanel mainPanel = new JPanel(new BorderLayout());
    JPanel calendarNamePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    calendarNamePanel.add(new JLabel("Calendar to Edit: "));
    JTextField calendarNameField = new JTextField(15);
    calendarNamePanel.add(calendarNameField);
    JPanel propertyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    propertyPanel.add(new JLabel("Select property to edit: "));
    String[] properties = {"Name", "Timezone"};
    JComboBox<String> propertyCombo = new JComboBox<>(properties);
    propertyPanel.add(propertyCombo);
    JPanel cardPanel = new JPanel(new CardLayout());

    JPanel namePanel = new JPanel(new GridLayout(1, 2));
    namePanel.add(new JLabel("New Calendar Name:"));
    JTextField newNameField = new JTextField();
    namePanel.add(newNameField);
    JPanel timezonePanel = new JPanel(new GridLayout(1, 2));
    timezonePanel.add(new JLabel("New Timezone:"));
    DefaultComboBoxModel<String> tzModel = new DefaultComboBoxModel<>();
    tzModel.addElement("None");
    java.util.TreeSet<String> zones = new java.util.TreeSet<>(ZoneId.getAvailableZoneIds());
    for (String zone : zones) {
      tzModel.addElement(zone);
    }
    JComboBox<String> timezoneCombo = new JComboBox<>(tzModel);
    timezoneCombo.setSelectedIndex(0);
    timezonePanel.add(timezoneCombo);
    cardPanel.add(namePanel, "Name");
    cardPanel.add(timezonePanel, "Timezone");
    propertyCombo.addActionListener(e -> {
      CardLayout cl = (CardLayout) cardPanel.getLayout();
      String selected = (String) propertyCombo.getSelectedItem();
      cl.show(cardPanel, selected);
    });

    mainPanel.add(calendarNamePanel, BorderLayout.NORTH);
    JPanel centerPanel = new JPanel(new BorderLayout());
    centerPanel.add(propertyPanel, BorderLayout.NORTH);
    centerPanel.add(cardPanel, BorderLayout.CENTER);
    mainPanel.add(centerPanel, BorderLayout.CENTER);

    int result = JOptionPane.showConfirmDialog(this, mainPanel, "Edit Calendar",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (result == JOptionPane.OK_OPTION) {
      String targetCalendar = calendarNameField.getText().trim();
      if (targetCalendar.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Calendar name cannot be empty", "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }
      String selectedProp = (String) propertyCombo.getSelectedItem();
      String command = "edit calendar --name " + targetCalendar + " --property ";
      String response = "";
      if (selectedProp.equals("Name")) {
        String newName = newNameField.getText().trim();
        if (newName.isEmpty()) {
          JOptionPane.showMessageDialog(this, "New calendar name cannot be empty", "Error", JOptionPane.ERROR_MESSAGE);
          return;
        }
        command += "name " + newName;
        response = controller.processInput(command);
        if (targetCalendar.equalsIgnoreCase(activeCalendarName)) {
          activeCalendarName = newName;
          activeCalendarLabel.setText("Active Calendar: " + activeCalendarName);
        }
      } else if (selectedProp.equals("Timezone")) {
        String newTimezone = ((String) timezoneCombo.getSelectedItem()).trim();
        if (newTimezone.equals("None")) {
          JOptionPane.showMessageDialog(this, "Please select a valid timezone.", "Error", JOptionPane.ERROR_MESSAGE);
          return;
        }
        command += "timezone " + newTimezone;
        response = controller.processInput(command);
      }
      JOptionPane.showMessageDialog(this, response, "Edit Calendar", JOptionPane.INFORMATION_MESSAGE);
    }
  }

  // When a date is clicked, show events for that day.
  // If no events exist, prompt the user to create one.
  // If events exist, offer to edit an existing event or create a new one.
  private void showEventsForDay(LocalDate date) {
    String command = "print events on " + date.toString();
    String result = controller.processInput(command);
    if (result.contains("No events")) {
      int option = JOptionPane.showConfirmDialog(this,
          "No events scheduled on " + date + ". Would you like to create one?",
          "No Events", JOptionPane.YES_NO_OPTION);
      if (option == JOptionPane.YES_OPTION) {
        createEventDialog(date);
      }
    } else {
      Object[] options = {"Edit an Existing Event", "Create New Event", "Cancel"};
      int choice = JOptionPane.showOptionDialog(this, result, "Events on " + date,
          JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.INFORMATION_MESSAGE,
          null, options, options[0]);
      if (choice == 0) {
        String[] eventLines = result.split("\n");
        if (eventLines.length == 1) {
          editEventForDay(date, eventLines[0]);
        } else {
          String selectedEvent = (String) JOptionPane.showInputDialog(this,
              "Select an event to edit:", "Edit Event",
              JOptionPane.PLAIN_MESSAGE, null, eventLines, eventLines[0]);
          if (selectedEvent != null && !selectedEvent.isEmpty()) {
            editEventForDay(date, selectedEvent);
          }
        }
      } else if (choice == 1) {
        createEventDialog(date);
      }
    }
  }

  // Dialog for creating a new event.
  // If a date is provided, pre-populate the start/end fields.
  // The recurring event options include weekday checkboxes and recurrence type.
  private void createEventDialog(LocalDate date) {
    JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
    JTextField eventNameField = new JTextField();
    String defaultStart = (date != null) ? date.toString() + "T09:00" : "yyyy-MM-ddTHH:mm";
    String defaultEnd = (date != null) ? date.toString() + "T10:00" : "yyyy-MM-ddTHH:mm";
    JTextField startField = new JTextField(defaultStart);
    JTextField endField = new JTextField(defaultEnd);
    JTextField descriptionField = new JTextField();
    JTextField locationField = new JTextField();
    JCheckBox privateCheckBox = new JCheckBox("Private");

    // Recurring event options.
    JCheckBox recurringCheckBox = new JCheckBox("Recurring");
    JPanel recurringPanel = new JPanel(new GridLayout(0, 1, 5, 5));
    recurringPanel.setBorder(BorderFactory.createTitledBorder("Recurring Options"));
    recurringPanel.setVisible(false);

    // Weekdays selection panel.
    JPanel weekdaysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    weekdaysPanel.add(new JLabel("Weekdays:"));
    String[] days = {"M", "T", "W", "R", "F", "S", "U"};
    JCheckBox[] dayCheckboxes = new JCheckBox[days.length];
    for (int i = 0; i < days.length; i++) {
      dayCheckboxes[i] = new JCheckBox(days[i]);
      weekdaysPanel.add(dayCheckboxes[i]);
    }
    recurringPanel.add(weekdaysPanel);

    // Recurrence type: either "For" a number of times or "Until" a date.
    JPanel recurrenceTypePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JRadioButton forTimesRadioButton = new JRadioButton("For");
    JRadioButton untilDateRadioButton = new JRadioButton("Until");
    ButtonGroup recurrenceGroup = new ButtonGroup();
    recurrenceGroup.add(forTimesRadioButton);
    recurrenceGroup.add(untilDateRadioButton);
    forTimesRadioButton.setSelected(true);
    recurrenceTypePanel.add(forTimesRadioButton);
    JTextField forTimesField = new JTextField(5);
    forTimesField.setToolTipText("Number of occurrences");
    recurrenceTypePanel.add(forTimesField);
    recurrenceTypePanel.add(untilDateRadioButton);
    JTextField untilDateField = new JTextField(10);
    untilDateField.setToolTipText("yyyy-MM-dd");
    untilDateField.setEnabled(false);
    recurrenceTypePanel.add(untilDateField);
    recurringPanel.add(recurrenceTypePanel);

    // Enable/disable the untilDateField based on the selected radio button.
    forTimesRadioButton.addActionListener(e -> untilDateField.setEnabled(false));
    untilDateRadioButton.addActionListener(e -> untilDateField.setEnabled(true));

    // Show recurring options if the recurring checkbox is selected.
    recurringCheckBox.addActionListener(e -> {
      boolean selected = recurringCheckBox.isSelected();
      recurringPanel.setVisible(selected);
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
    panel.add(new JLabel("Private:"));
    panel.add(privateCheckBox);
    panel.add(new JLabel("Recurring:"));
    panel.add(recurringCheckBox);
    panel.add(new JLabel("Recurring Options:"));
    panel.add(recurringPanel);

    int result = JOptionPane.showConfirmDialog(this, panel,
        "Create New Event" + (date != null ? " on " + date.toString() : ""),
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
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
        // Gather selected weekdays.
        StringBuilder weekdays = new StringBuilder();
        for (JCheckBox cb : dayCheckboxes) {
          if (cb.isSelected()) {
            weekdays.append(cb.getText());
          }
        }
        if (weekdays.length() > 0) {
          command += " repeats " + weekdays.toString();
          if (forTimesRadioButton.isSelected()) {
            String times = forTimesField.getText().trim();
            if (!times.isEmpty()) {
              command += " for " + times + " times";
            }
          } else if (untilDateRadioButton.isSelected()) {
            String untilDate = untilDateField.getText().trim();
            if (!untilDate.isEmpty()) {
              command += " until " + untilDate;
            }
          }
        }
      }
      String response = controller.processInput(command);
      JOptionPane.showMessageDialog(this, response, "Create Event", JOptionPane.INFORMATION_MESSAGE);
      refreshCalendarPanel();
    }
  }

  // Dialog for editing an event on a specific date.
  private void editEventForDay(LocalDate date, String eventDescription) {
    // Assume the event name is the first token (before a colon) in the description.
    String defaultEventName = eventDescription.split(":")[0];
    JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
    JTextField eventNameField = new JTextField(defaultEventName);
    JTextField startField = new JTextField(date.toString() + "T09:00");
    JTextField endField = new JTextField(date.toString() + "T10:00");
    JTextField propertyField = new JTextField("name");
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

    int result = JOptionPane.showConfirmDialog(this, panel,
        "Edit Event on " + date.toString(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (result == JOptionPane.OK_OPTION) {
      String command = "edit event " + propertyField.getText().trim() + " \"" + eventNameField.getText().trim() +
          "\" from " + startField.getText().trim() + " to " + endField.getText().trim() +
          " with " + newValueField.getText().trim();
      String response = controller.processInput(command);
      JOptionPane.showMessageDialog(this, response, "Edit Event", JOptionPane.INFORMATION_MESSAGE);
      refreshCalendarPanel();
    }
  }

  // Dialog for creating a new calendar.
  private void createCalendarDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
    JTextField calendarNameField = new JTextField();
    JTextField timezoneField = new JTextField(ZoneId.systemDefault().toString());
    panel.add(new JLabel("Calendar Name:"));
    panel.add(calendarNameField);
    panel.add(new JLabel("Timezone:"));
    panel.add(timezoneField);

    int result = JOptionPane.showConfirmDialog(this, panel,
        "Create New Calendar", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (result == JOptionPane.OK_OPTION) {
      String name = calendarNameField.getText().trim();
      String timezone = timezoneField.getText().trim();
      String command = "create calendar --name " + name + " --timezone " + timezone;
      String response = controller.processInput(command);
      JOptionPane.showMessageDialog(this, response, "Create Calendar", JOptionPane.INFORMATION_MESSAGE);
      if (response.contains("Calendar created")) {
        controller.processInput("use calendar --name " + name);
        activeCalendarName = name;
        activeCalendarLabel.setText("Active Calendar: " + activeCalendarName);
        if (!calendarColors.containsKey(name)) {
          calendarColors.put(name, new Color((int)(Math.random()*0x1000000)));
          calendarDropdown.addItem(name);
        }
        refreshCalendarPanel();
      }
    }
  }

  // Dialog for importing a calendar CSV file.
  private void importCalendarDialog() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Import Calendar from CSV");
    int userSelection = fileChooser.showOpenDialog(this);
    if (userSelection == JFileChooser.APPROVE_OPTION) {
      File fileToImport = fileChooser.getSelectedFile();
      String command = "import cal " + fileToImport.getAbsolutePath();
      String response = controller.processInput(command);
      JOptionPane.showMessageDialog(this, response, "Import Calendar", JOptionPane.INFORMATION_MESSAGE);
      refreshCalendarPanel();
    }
  }

  // Dialog for exporting the calendar to a CSV file.
  private void exportCalendarDialog() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Export Calendar to CSV");
    int userSelection = fileChooser.showSaveDialog(this);
    if (userSelection == JFileChooser.APPROVE_OPTION) {
      File fileToSave = fileChooser.getSelectedFile();
      String command = "export cal " + fileToSave.getAbsolutePath();
      String response = controller.processInput(command);
      JOptionPane.showMessageDialog(this, response, "Export Calendar", JOptionPane.INFORMATION_MESSAGE);
    }
  }

  @Override
  public void input() {
    // Implementation for interactive input if needed.
  }
}
