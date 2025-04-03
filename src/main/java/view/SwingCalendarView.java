package view;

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

  private IController controller;
  private JPanel calendarPanel; // For month view grid
  private JLabel monthLabel;
  private YearMonth currentYearMonth;
  private JLabel activeCalendarLabel;
  private String activeCalendarName;
  private Map<String, Color> calendarColors;
  private JComboBox<String> calendarDropdown;

  // For weekly view demonstration
  private LocalDate currentWeekStart;
  private JPanel weeklyPanel;

  public SwingCalendarView(IController controller) {
    super("Calendar Application");
    this.controller = controller;
    this.currentYearMonth = YearMonth.now();
    // For weekly view, set current week start to Monday of this week:
    currentWeekStart = LocalDate.now();
    while (currentWeekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
      currentWeekStart = currentWeekStart.minusDays(1);
    }
    initCalendarColors();
    initDefaultCalendar();
    initialize();
  }

  // Set up predefined calendar colors.
  private void initCalendarColors() {
    calendarColors = new HashMap<>();
    calendarColors.put("Default", new Color(200, 200, 200));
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
    // Set Nimbus LookAndFeel for a more modern appearance.
    try {
      for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
        if ("Nimbus".equals(info.getName())) {
          UIManager.setLookAndFeel(info.getClassName());
          break;
        }
      }
    } catch (Exception e) {
      // fallback to default if Nimbus isn't available.
    }

    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(1000, 700);
    setLayout(new BorderLayout(10, 10));
    ((JComponent) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

    // --- Top Navigation Bar: Calendar Switcher & Active Calendar Label ---
    JPanel topPanel = new JPanel(new BorderLayout(10, 5));
    topPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

    // Calendar dropdown (for switching calendars).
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

    topPanel.add(calendarSwitchPanel, BorderLayout.EAST);
    topPanel.add(activeCalendarLabel, BorderLayout.SOUTH);
    add(topPanel, BorderLayout.NORTH);

    // --- Center: Main Panel with Month View and Weekly View Tabs ---
    JTabbedPane tabbedPane = new JTabbedPane();

    JPanel monthViewPanel = new JPanel(new BorderLayout());
    JPanel monthNavPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
    JButton prevMonthButton = new JButton("<"); // Arrow button only
    JButton nextMonthButton = new JButton(">");

    monthLabel = new JLabel("", SwingConstants.CENTER);
    updateMonthLabel();
    prevMonthButton.addActionListener(e -> {
      currentYearMonth = currentYearMonth.minusMonths(1);
      updateMonthLabel();
      refreshCalendarPanel();
    });
    nextMonthButton.addActionListener(e -> {
      currentYearMonth = currentYearMonth.plusMonths(1);
      updateMonthLabel();
      refreshCalendarPanel();
    });
    monthNavPanel.add(prevMonthButton);
    monthNavPanel.add(monthLabel);
    monthNavPanel.add(nextMonthButton);

    // Month View Panel.
    calendarPanel = new JPanel(new GridLayout(0, 7, 5, 5));
    refreshCalendarPanel();
    JScrollPane monthScroll = new JScrollPane(calendarPanel);
    monthViewPanel.add(monthNavPanel, BorderLayout.NORTH);
    monthViewPanel.add(monthScroll, BorderLayout.CENTER);
    tabbedPane.addTab("Month View", monthViewPanel);

    // Weekly View Panel.
    weeklyPanel = new JPanel(new BorderLayout());
    buildWeeklyView();
    tabbedPane.addTab("Week View", weeklyPanel);

    add(tabbedPane, BorderLayout.CENTER);

    // --- Bottom Control Panel: Calendar Management Only ---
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

  // Return an array of calendar names.
  private String[] getCalendarNames() {
    Set<String> keys = calendarColors.keySet();
    return keys.toArray(new String[0]);
  }

  // Switch calendar using the controller.
  private void switchCalendar(String calendarName) {
    String command = "use calendar --name " + calendarName;
    String response = controller.processInput(command);
    activeCalendarName = calendarName;
    activeCalendarLabel.setText("Active Calendar: " + activeCalendarName);
    Color bg = calendarColors.getOrDefault(activeCalendarName, Color.LIGHT_GRAY);
    calendarPanel.setBackground(bg);
    JOptionPane.showMessageDialog(this, response, "Switch Calendar", JOptionPane.INFORMATION_MESSAGE);
    refreshCalendarPanel();
    buildWeeklyView();  // Refresh weekly view to show events for the new calendar
  }

  // Update the month label text.
  private void updateMonthLabel() {
    monthLabel.setText(currentYearMonth.getMonth().toString() + " " + currentYearMonth.getYear());
  }

  // Refresh the month view grid.
  private void refreshCalendarPanel() {
    calendarPanel.removeAll();
    calendarPanel.setLayout(new GridLayout(0, 7, 5, 5));
    // Add day headers.
    String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    for (String day : dayNames) {
      JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
      dayLabel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
      calendarPanel.add(dayLabel);
    }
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

  private void showEventsForDay(LocalDate date) {
    // TODO: Append active calendar to the query so only events from the active calendar are shown.
    String command = "print events on " + date.toString() + " --calendar " + activeCalendarName;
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
        // If one event, edit it; if multiple, let user select one.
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

  private void createEventDialog(LocalDate date) {
    //TODO: Use a vertical BoxLayout for the main panel to reduce dialog size
    JPanel mainPanel = new JPanel();
    mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

    //TODO: Create a basic details panel with a titled border for clarity
    JPanel basicPanel = new JPanel(new GridLayout(0, 2, 5, 5));
    basicPanel.setBorder(BorderFactory.createTitledBorder("Event Details")); //TODO Added titled border
    JTextField eventNameField = new JTextField();
    String defaultStart = (date != null) ? date.toString() + "T09:00" : "yyyy-MM-ddTHH:mm";
    String defaultEnd = (date != null) ? date.toString() + "T10:00" : "yyyy-MM-ddTHH:mm";
    JTextField startField = new JTextField(defaultStart);
    JTextField endField = new JTextField(defaultEnd);
    JTextField descriptionField = new JTextField();
    JTextField locationField = new JTextField();
    JCheckBox privateCheckBox = new JCheckBox("Private");

    basicPanel.add(new JLabel("Event Name:"));
    basicPanel.add(eventNameField);
    basicPanel.add(new JLabel("Start DateTime:"));
    basicPanel.add(startField);
    basicPanel.add(new JLabel("End DateTime:"));
    basicPanel.add(endField);
    basicPanel.add(new JLabel("Description:"));
    basicPanel.add(descriptionField);
    basicPanel.add(new JLabel("Location:"));
    basicPanel.add(locationField);
    basicPanel.add(new JLabel("Private:"));
    basicPanel.add(privateCheckBox);

    mainPanel.add(basicPanel);

    //TODO: Create a collapsible panel for recurring options
    JCheckBox recurringCheckBox = new JCheckBox("Recurring");
    JPanel recurringPanel = new JPanel();
    recurringPanel.setLayout(new BoxLayout(recurringPanel, BoxLayout.Y_AXIS));
    recurringPanel.setBorder(BorderFactory.createTitledBorder("Recurring Options")); //TODO Added titled border for recurring options
    recurringPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    recurringPanel.setVisible(false); // initially hidden

    // Weekdays selection panel
    JPanel weekdaysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    weekdaysPanel.add(new JLabel("Weekdays:"));
    String[] days = {"M", "T", "W", "R", "F", "S", "U"};
    JCheckBox[] dayCheckboxes = new JCheckBox[days.length];
    for (int i = 0; i < days.length; i++) {
      dayCheckboxes[i] = new JCheckBox(days[i]);
      weekdaysPanel.add(dayCheckboxes[i]);
    }
    recurringPanel.add(weekdaysPanel);

    // Recurrence type: "For" a number of times or "Until" a specific date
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

    // Enable/disable the untilDateField based on radio button selection
    forTimesRadioButton.addActionListener(e -> untilDateField.setEnabled(false));
    untilDateRadioButton.addActionListener(e -> untilDateField.setEnabled(true));

    recurringCheckBox.addActionListener(e -> {
      recurringPanel.setVisible(recurringCheckBox.isSelected());
      mainPanel.revalidate(); //TODO Force layout update
      mainPanel.repaint();
    });

    // Add recurring options to a container panel
    JPanel recurringContainer = new JPanel();
    recurringContainer.setLayout(new BoxLayout(recurringContainer, BoxLayout.Y_AXIS));
    recurringContainer.add(recurringCheckBox);
    recurringContainer.add(recurringPanel);
    mainPanel.add(Box.createVerticalStrut(10)); //TODO Added spacing between panels
    mainPanel.add(recurringContainer);

    //TODO: Wrap the main panel in a scroll pane with a fixed preferred size for better readability
    JScrollPane scrollPane = new JScrollPane(mainPanel);
    scrollPane.setPreferredSize(new Dimension(400, 300));

    int result = JOptionPane.showConfirmDialog(this, scrollPane,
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
      buildWeeklyView(); // update weekly view if needed
    }
  }

  // Edit Event dialog (for a selected event on a given date).
  private void editEventForDay(LocalDate date, String eventDescription) {
    // Assume event name is the first token before a colon.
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
      buildWeeklyView();
    }
  }

  private void buildWeeklyView() {
    weeklyPanel.removeAll();
    weeklyPanel.setLayout(new BorderLayout());

    // Week navigation panel with left/right arrow buttons
    JPanel navigationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
    JButton prevWeekButton = new JButton("<");
    JButton nextWeekButton = new JButton(">");

    LocalDate endOfWeek = currentWeekStart.plusDays(6);
    String weekLabelText = String.format("%s %d - %s %d, %d",
        currentWeekStart.getMonth().toString(), currentWeekStart.getDayOfMonth(),
        endOfWeek.getMonth().toString(), endOfWeek.getDayOfMonth(),
        currentWeekStart.getYear());
    JLabel weekLabel = new JLabel(weekLabelText, SwingConstants.CENTER);
    weekLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

    navigationPanel.add(prevWeekButton);
    navigationPanel.add(weekLabel);
    navigationPanel.add(nextWeekButton);

    // TODO: Action listeners for week navigation buttons
    prevWeekButton.addActionListener(e -> {
      currentWeekStart = currentWeekStart.minusWeeks(1); // Navigate to previous week
      buildWeeklyView(); // Refresh weekly view
    });
    nextWeekButton.addActionListener(e -> {
      currentWeekStart = currentWeekStart.plusWeeks(1); // Navigate to next week
      buildWeeklyView(); // Refresh weekly view
    });

    weeklyPanel.add(navigationPanel, BorderLayout.NORTH);

    // Build the grid panel for week view
    JPanel gridPanel = new JPanel(new GridBagLayout());
    gridPanel.setBorder(new EmptyBorder(10, 10, 10, 10)); // overall padding
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.fill = GridBagConstraints.BOTH;
    // TODO: Set insets for spacing between grid cells
    gbc.insets = new Insets(5, 5, 5, 5);

    // Header row: Days (Mon-Sun)
    String[] dayNames = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    for (int col = 1; col <= 7; col++) {
      gbc.gridx = col;
      gbc.gridy = 0;
      gbc.weightx = 1.0;
      gbc.weighty = 0.0;
      JLabel dayLabel = new JLabel(dayNames[col - 1], SwingConstants.CENTER);
      dayLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
      dayLabel.setOpaque(true);
      dayLabel.setBackground(new Color(230, 230, 250));
      gridPanel.add(dayLabel, gbc);
    }

    // Show full day: from 00:00 (12AM) to 23:00 (11PM)
    int firstHour = 0;   // 12AM
    int lastHour = 23;   // 11PM
    int totalRows = (lastHour - firstHour) + 1; // 24 rows
    for (int row = 1; row <= totalRows; row++) {
      // Set insets for spacing between rows
      gbc.insets = new Insets(5, 5, 5, 5);

      // Time label in column 0.
      gbc.gridx = 0;
      gbc.gridy = row;
      gbc.weightx = 0.0;
      gbc.weighty = 0.0;
      int hour = firstHour + row - 1;
      JLabel timeLabel = new JLabel(String.format("%02d:00", hour), SwingConstants.RIGHT);
      timeLabel.setBorder(new EmptyBorder(0, 0, 0, 5));
      gridPanel.add(timeLabel, gbc);

      // Cells for each day.
      for (int col = 1; col <= 7; col++) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 1.0;
        gbc.weighty = 0.1; // allow cell expansion
        LocalDate cellDate = currentWeekStart.plusDays(col - 1);
        JPanel cellPanel = new JPanel(new BorderLayout());
        cellPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        // TODO: Query events for this cell's date and display only event names
        // Only display event if its start hour equals the current cell's hour.
        // Also append the active calendar to the query.
        String eventsStr = controller.processInput("print events on " + cellDate.toString() + " --calendar " + activeCalendarName);
        if (!eventsStr.contains("No events")) {
          String[] eventLines = eventsStr.split("\n");
          JPanel eventsListPanel = new JPanel();
          eventsListPanel.setLayout(new BoxLayout(eventsListPanel, BoxLayout.Y_AXIS));
          for (String line : eventLines) {
            int startPos = line.indexOf("start=");
            if (startPos != -1) {
              int tIndex = line.indexOf("T", startPos);
              if (tIndex != -1 && line.length() >= tIndex + 3) {
                String hourStr = line.substring(tIndex + 1, tIndex + 3);
                try {
                  int eventHour = Integer.parseInt(hourStr);
                  // Only add event if its start hour equals the current cell's hour
                  if (eventHour == hour) {
                    int subjIndex = line.indexOf("subject='");
                    if (subjIndex != -1) {
                      int subjectStart = subjIndex + "subject='".length();
                      int subjectEnd = line.indexOf("'", subjectStart);
                      String title = (subjectEnd != -1) ? line.substring(subjectStart, subjectEnd) : "";
                      JLabel eventLabel = new JLabel(title, SwingConstants.CENTER);
                      eventLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
                      eventLabel.setForeground(Color.BLUE);
                      eventsListPanel.add(eventLabel);
                    }
                  }
                } catch (NumberFormatException ex) {
                  // Skip event if hour cannot be parsed
                }
              }
            }
          }
          cellPanel.add(eventsListPanel, BorderLayout.CENTER);
        }
        // TODO: Do not add any mouse listener to cellPanel (week view is read-only)
        gridPanel.add(cellPanel, gbc);
      }
    }

    JScrollPane scrollPane = new JScrollPane(gridPanel,
        ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
        ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    // Set fixed preferred size to enable vertical scrolling without crowding the view
    scrollPane.setPreferredSize(new Dimension(800, 400));

    weeklyPanel.add(scrollPane, BorderLayout.CENTER);
    weeklyPanel.revalidate();
    weeklyPanel.repaint();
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
          calendarColors.put(name, new Color((int) (Math.random() * 0x1000000)));
          calendarDropdown.addItem(name);
        }
        refreshCalendarPanel();
        buildWeeklyView();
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
      buildWeeklyView();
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

  @Override
  public void input() {
    // Implementation for interactive input if needed.
  }
}
