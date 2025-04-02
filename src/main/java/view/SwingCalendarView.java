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
 * or on a cell (in the weekly view), the user is prompted to create an event or edit
 * existing ones. In the Create Event dialog, a "Recurring" checkbox allows the user to
 * select weekdays and specify recurrence either by number of times or until a given date.
 */
public class SwingCalendarView extends JFrame implements ICalendarView {

  private IController controller;
  private JPanel calendarPanel; // For month view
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

    // --- Top Navigation Bar: Month Navigation & Calendar Switcher ---
    JPanel topPanel = new JPanel(new BorderLayout(10, 5));
    topPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

    // Navigation: Previous/Next Month and Month Label.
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

    topPanel.add(navPanel, BorderLayout.CENTER);
    topPanel.add(calendarSwitchPanel, BorderLayout.EAST);
    topPanel.add(activeCalendarLabel, BorderLayout.SOUTH);
    add(topPanel, BorderLayout.NORTH);

    // --- Center: Main Panel with Month View and Weekly View Tabs ---
    // We'll use a tabbed pane to let the user switch between a month view and a weekly view.
    JTabbedPane tabbedPane = new JTabbedPane();

    // Month View Panel.
    calendarPanel = new JPanel(new GridLayout(0, 7, 5, 5));
    refreshCalendarPanel();
    JScrollPane monthScroll = new JScrollPane(calendarPanel);
    tabbedPane.addTab("Month View", monthScroll);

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

  // Build the Weekly View panel.
  private void buildWeeklyView() {
    weeklyPanel.removeAll();
    weeklyPanel.setLayout(new BorderLayout());

    // Week heading label (e.g., "April 13 - 19, 2020")
    LocalDate endOfWeek = currentWeekStart.plusDays(6);
    String weekLabelText = String.format("%s %d - %s %d, %d",
        currentWeekStart.getMonth().toString(), currentWeekStart.getDayOfMonth(),
        endOfWeek.getMonth().toString(), endOfWeek.getDayOfMonth(),
        currentWeekStart.getYear());
    JLabel weekLabel = new JLabel(weekLabelText, SwingConstants.CENTER);
    weekLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
    weeklyPanel.add(weekLabel, BorderLayout.NORTH);

    // Build the grid: 1 row for header (days) and rows for each hour.
    JPanel gridPanel = new JPanel(new GridBagLayout());
    gridPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.fill = GridBagConstraints.BOTH;

    // Header row: Days (Mon-Sun).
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

    // Time labels and cells.
    int firstHour = 8, lastHour = 18;
    int totalRows = (lastHour - firstHour) + 1;
    for (int row = 1; row <= totalRows; row++) {
      // Time label in column 0.
      gbc.gridx = 0;
      gbc.gridy = row;
      gbc.weightx = 0.0;
      gbc.weighty = 0.0;
      int hour = firstHour + row - 1;
      JLabel timeLabel = new JLabel(hour + ":00", SwingConstants.RIGHT);
      timeLabel.setBorder(new EmptyBorder(0, 0, 0, 5));
      gridPanel.add(timeLabel, gbc);

      // Cells for each day.
      for (int col = 1; col <= 7; col++) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 1.0;
        gbc.weighty = 0.1;
        LocalDate cellDate = currentWeekStart.plusDays(col - 1);
        JPanel cellPanel = new JPanel(new BorderLayout());
        cellPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        final int currentHour = hour; // for use in lambda

        cellPanel.addMouseListener(new MouseAdapter() {
          @Override
          public void mouseClicked(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
              JOptionPane.showMessageDialog(SwingCalendarView.this,
                  "Clicked on " + cellDate + " at " + currentHour + ":00\n"
                      + "(Open event creation/edit dialog here)",
                  "Cell Clicked", JOptionPane.INFORMATION_MESSAGE);
            }
          }
        });
        gridPanel.add(cellPanel, gbc);
      }
    }

    JScrollPane scrollPane = new JScrollPane(gridPanel,
        ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
        ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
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
