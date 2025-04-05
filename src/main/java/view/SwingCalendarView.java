package view;

import controller.Features;
import java.text.SimpleDateFormat;
import java.time.YearMonth;
import java.time.LocalDate;
import java.time.ZoneId;
import java.awt.*;
import java.util.Date;
import javax.swing.*;

public class SwingCalendarView implements ICalendarView {

  private Features features;
  private JFrame frame;
  private JPanel calendarPanel;
  private JLabel monthLabel;
  private YearMonth currentYearMonth;
  private JLabel activeCalendarLabel;
  private String activeCalendarName;
  private JComboBox<String> calendarDropdown;
  private DefaultComboBoxModel<String> calendarModel = new DefaultComboBoxModel<>(
      new String[]{"Default"});
  SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");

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
    JPanel topPanel = new JPanel(new BorderLayout());
    JPanel navigationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    JButton prevButton = new JButton("\u276E");
    JButton nextButton = new JButton("\u276F");
    prevButton.setFont(new Font("SansSerif", Font.PLAIN, 16));
    nextButton.setFont(new Font("SansSerif", Font.PLAIN, 16));
    prevButton.setFocusPainted(false);
    prevButton.setContentAreaFilled(false);
    prevButton.setBorderPainted(false);
    nextButton.setFocusPainted(false);
    nextButton.setContentAreaFilled(false);
    nextButton.setBorderPainted(false);

    prevButton.setMargin(new Insets(0, 0, 0, 0));
    nextButton.setMargin(new Insets(0, 0, 0, 0));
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

    monthLabel = new JLabel("", SwingConstants.CENTER);
    updateMonthLabel();
    monthLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
    navigationPanel.add(prevButton);
    navigationPanel.add(monthLabel);
    navigationPanel.add(nextButton);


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
    activeCalendarLabel = new JLabel("Active Calendar: " + activeCalendarName,
        SwingConstants.CENTER);
    activeCalendarLabel.setForeground(Color.BLUE);
    topPanel.add(navigationPanel, BorderLayout.CENTER);
    topPanel.add(switchPanel, BorderLayout.EAST);
    topPanel.add(activeCalendarLabel, BorderLayout.SOUTH);

    JMenuBar menuBar = new JMenuBar();
    JMenu fileMenu = new JMenu("File");
    updateFileMenu(fileMenu);
    menuBar.add(fileMenu);
    menuBar.add(Box.createHorizontalStrut(10));
    JMenu calendarMenu = new JMenu("Calendar");
    updateCalendarMenu(calendarMenu);
    menuBar.add(calendarMenu);
    menuBar.add(Box.createHorizontalStrut(10));
    JMenu eventMenu = new JMenu("Event");
    JMenuItem editSingleItem = new JMenuItem("Edit Single Event");
    editSingleItem.addActionListener(e -> {
      editSingleEventDialog(LocalDate.now());
    });
    eventMenu.add(editSingleItem);
    JMenuItem editMultipleItem = new JMenuItem("Edit Multiple Events");
    editMultipleItem.addActionListener(e -> {
      editMultipleEventsDialog();
    });
    eventMenu.add(editMultipleItem);
    menuBar.add(eventMenu);
    menuBar.add(Box.createHorizontalStrut(10));
    JMenu aboutMenu = new JMenu("About Us");
    JMenuItem aboutItem = new JMenuItem("About Us");
    aboutItem.addActionListener(e -> {
      JOptionPane.showMessageDialog(frame,
          "Calendar Application v1.0\n"
              + "Developed by: Dinesh Bachchani && Saravjit Singh\n",
          "About Us", JOptionPane.INFORMATION_MESSAGE);
    });
    aboutMenu.add(aboutItem);
    menuBar.add(aboutMenu);
    frame.setJMenuBar(menuBar);
    frame.add(topPanel, BorderLayout.NORTH);
    calendarPanel = new JPanel(new GridLayout(0, 7));
    refreshCalendarPanel();
    frame.add(calendarPanel, BorderLayout.CENTER);
//    JPanel controlPanel = new JPanel();
//    frame.add(controlPanel, BorderLayout.SOUTH);
    frame.setVisible(true);
  }



  /**
   * Helper method to create a minimal arrow button with no border or background.
   */
  private JButton createMinimalArrowButton(String arrow) {
    JButton btn = new JButton(arrow);
    btn.setFont(new Font("SansSerif", Font.PLAIN, 16));
    btn.setFocusPainted(false);
    btn.setContentAreaFilled(false);
    btn.setBorderPainted(false);
    btn.setMargin(new Insets(0, 0, 0, 0));
    return btn;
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

    // Loop over each day of the month.
    for (int day = 1; day <= daysInMonth; day++) {
      LocalDate date = currentYearMonth.atDay(day);
      // Start with the day number as plain text.
      String buttonText = String.valueOf(day);

      // Query events for this date.
      String events = features.getEventsOn(date.toString());
      if (events != null && !events.isEmpty() && !events.contains("No events")) {
        // Split into lines and take the first event.
        String[] lines = events.split("\n");
        String firstLine = lines[0];
        // Try to extract the subject (assuming it is in the format subject='...')
        int subjIndex = firstLine.indexOf("subject='");
        if (subjIndex != -1) {
          int subjectStart = subjIndex + "subject='".length();
          int subjectEnd = firstLine.indexOf("'", subjectStart);
          if (subjectEnd != -1) {
            String subject = firstLine.substring(subjectStart, subjectEnd);
            // Use HTML formatting: day on one line, event subject on next (smaller blue font)
            buttonText = "<html>" + day + "<br><font size='2' color='blue'>" + subject + "</font></html>";
          }
        }
      }
      JButton dayButton = new JButton(buttonText);
      dayButton.setPreferredSize(new Dimension(50, 40));
      dayButton.setMargin(new Insets(0, 0, 0, 0));

      // Optionally, highlight the current day (you can keep your existing logic here).
      LocalDate today = LocalDate.now(features.getActiveCalendarTimezone());
      if (date.equals(today)) {
        dayButton.setBackground(Color.YELLOW);
        dayButton.setOpaque(true);
        dayButton.setBorderPainted(false);
      }
      dayButton.addActionListener(e -> showEventsForDay(date));
      calendarPanel.add(dayButton);
    }
    calendarPanel.revalidate();
    calendarPanel.repaint();
  }


//  private void refreshCalendarPanel() {
//    calendarPanel.removeAll();
//    String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
//    for (String day : dayNames) {
//      JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
//      dayLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
//      calendarPanel.add(dayLabel);
//    }
//    LocalDate firstOfMonth = currentYearMonth.atDay(1);
//    int firstDayIndex = firstOfMonth.getDayOfWeek().getValue() % 7;
//    for (int i = 0; i < firstDayIndex; i++) {
//      calendarPanel.add(new JLabel(""));
//    }
//    int daysInMonth = currentYearMonth.lengthOfMonth();
//    ZoneId activeZone = features.getActiveCalendarTimezone();
//    LocalDate today = LocalDate.now(activeZone);
//    for (int day = 1; day <= daysInMonth; day++) {
//      LocalDate date = currentYearMonth.atDay(day);
//      JButton dayButton = new JButton(String.valueOf(day));
//      dayButton.setPreferredSize(new Dimension(50, 40));
//      dayButton.setMargin(new Insets(0, 0, 0, 0));
//      if (date.equals(today)) {
//        dayButton.setBackground(Color.YELLOW);
//        dayButton.setOpaque(true);
//        dayButton.setBorderPainted(false);
//      }
//      dayButton.addActionListener(e -> showEventsForDay(date));
//      calendarPanel.add(dayButton);
//    }
//    calendarPanel.revalidate();
//    calendarPanel.repaint();
//  }

  private void showEventsForDay(LocalDate date) {
    String events = features.getEventsOn(date.toString());
    Object[] options;
    if (events == null || events.isEmpty() || events.contains("No events")) {
      options = new String[]{"Create Event", "Cancel"};
    } else {
      options = new String[]{"Create Event", "Edit Event", "Cancel"};
    }
    int option = JOptionPane.showOptionDialog(frame, events, "Events on " + date,
        JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
        null, options, options[0]);
    if (option == 0) {
      createEventDialog(date);
    } else if (option == 1 && !(events == null || events.isEmpty() || events.contains(
        "No events"))) {
      editSingleEventDialog(date);
    }
  }

  private void createEventDialog(LocalDate date) {
    JPanel panel = new JPanel(new GridLayout(0, 2));

    // Create JSpinner for start date/time.
    JSpinner startSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startSpinner, "yyyy-MM-dd'T'HH:mm");
    startSpinner.setEditor(startEditor);

    // Create JSpinner for end date/time.
    JSpinner endSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endSpinner, "yyyy-MM-dd'T'HH:mm");
    endSpinner.setEditor(endEditor);

    // Pre-populate with default times for the given date.
    startSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(9, 0)));
    endSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(10, 0)));

    // Other text fields.
    JTextField eventNameField = new JTextField();
    JTextField descriptionField = new JTextField();
    JTextField locationField = new JTextField();

    JCheckBox privateCheckBox = new JCheckBox("Private");
    JCheckBox recurringCheckBox = new JCheckBox("Recurring");

    // Instead of a JTextField for recurrence days, create a panel with checkboxes.
    JPanel daysPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JCheckBox monCheck = new JCheckBox("M");
    JCheckBox tueCheck = new JCheckBox("T");
    JCheckBox wedCheck = new JCheckBox("W");
    JCheckBox thuCheck = new JCheckBox("R");
    JCheckBox friCheck = new JCheckBox("F");
    JCheckBox satCheck = new JCheckBox("S");
    JCheckBox sunCheck = new JCheckBox("U");
    // Initially disable the day checkboxes.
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

    // Recurrence type radio buttons.
    JRadioButton forTimesRadioButton = new JRadioButton("For times", true);
    JRadioButton untilRadioButton = new JRadioButton("Until date");
    forTimesRadioButton.setEnabled(false);
    untilRadioButton.setEnabled(false);
    ButtonGroup recurrenceGroup = new ButtonGroup();
    recurrenceGroup.add(forTimesRadioButton);
    recurrenceGroup.add(untilRadioButton);

    // Instead of a single JTextField for recurrence value, use a CardLayout panel.
    JPanel recurrenceValuePanel = new JPanel(new CardLayout());
    // Card 1: Text field for "For times"
    JTextField timesField = new JTextField();
    // Card 2: Spinner for "Until date"
    JSpinner untilSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor untilEditor = new JSpinner.DateEditor(untilSpinner, "yyyy-MM-dd'T'HH:mm");
    untilSpinner.setEditor(untilEditor);
    untilSpinner.setValue(new Date()); // Default value: current date/time
    recurrenceValuePanel.add(timesField, "times");
    recurrenceValuePanel.add(untilSpinner, "until");
    // Initially show the "times" card.
    ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "times");

    // When "Recurring" is checked, enable the day checkboxes and recurrence controls.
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

    // Listener to switch the card when radio buttons change.
    forTimesRadioButton.addActionListener(e -> {
      ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "times");
    });
    untilRadioButton.addActionListener(e -> {
      ((CardLayout) recurrenceValuePanel.getLayout()).show(recurrenceValuePanel, "until");
    });

    // Build the panel.
    panel.add(new JLabel("Event Name:"));
    panel.add(eventNameField);
    panel.add(new JLabel("Start DateTime:"));
    panel.add(startSpinner);
    panel.add(new JLabel("End DateTime:"));
    panel.add(endSpinner);
    panel.add(new JLabel("Description:"));
    panel.add(descriptionField);
    panel.add(new JLabel("Location:"));
    panel.add(locationField);
    panel.add(new JLabel("Private:"));
    panel.add(privateCheckBox);
    panel.add(new JLabel("Recurring:"));
    panel.add(recurringCheckBox);
    panel.add(new JLabel("Recurrence Days:"));
    panel.add(daysPanel);
    panel.add(new JLabel("Recurrence Type:"));
    JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    radioPanel.add(forTimesRadioButton);
    radioPanel.add(untilRadioButton);
    panel.add(radioPanel);
    panel.add(new JLabel("Recurrence Value:"));
    panel.add(recurrenceValuePanel);

    int res = JOptionPane.showConfirmDialog(frame, panel, "Create New Event on " + date.toString(),
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      // TODO: Validation for required fields.
      if (eventNameField.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(frame, "Event Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        return;
      }
      if (recurringCheckBox.isSelected()) {
        // Validate that at least one day checkbox is selected.
        if (!(monCheck.isSelected() || tueCheck.isSelected() || wedCheck.isSelected() ||
            thuCheck.isSelected() || friCheck.isSelected() || satCheck.isSelected() || sunCheck.isSelected())) {
          JOptionPane.showMessageDialog(frame, "At least one recurrence day must be selected.", "Validation Error", JOptionPane.ERROR_MESSAGE);
          return;
        }
        // If "For times" is selected, ensure a value is provided.
        if (forTimesRadioButton.isSelected() && timesField.getText().trim().isEmpty()) {
          JOptionPane.showMessageDialog(frame, "Please provide a recurrence count for 'For times'.", "Validation Error", JOptionPane.ERROR_MESSAGE);
          return;
        }
      }

      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
      String startValue = sdf.format(startSpinner.getValue());
      String endValue = sdf.format(endSpinner.getValue());

      // Build the recurringOptions string using the selected checkboxes.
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
      try {
        String message = features.createEvent(
            eventNameField.getText().trim(),
            startValue,
            endValue,
            descriptionField.getText().trim(),
            locationField.getText().trim(),
            privateCheckBox.isSelected(),
            recurringOptions
        );
        JOptionPane.showMessageDialog(frame, message, "Create Event", JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
      refreshCalendarPanel();
    }
  }
  private void createCalendarDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField calendarNameField = new JTextField();
    JComboBox<String> timezoneCombo = new JComboBox<>(getTimeZoneIDs());
    timezoneCombo.setSelectedItem(ZoneId.systemDefault().toString());
    panel.add(new JLabel("Calendar Name:"));
    panel.add(calendarNameField);
    panel.add(new JLabel("Timezone:"));
    panel.add(timezoneCombo);
    int res = JOptionPane.showConfirmDialog(frame, panel, "Create New Calendar",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      String name = calendarNameField.getText().trim();
      if (name.isEmpty()) {
        JOptionPane.showMessageDialog(frame, "Calendar Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        return;
      }
      String timezone = (String) timezoneCombo.getSelectedItem();
      try {
        features.createCalendar(name, timezone);
        if (((DefaultComboBoxModel<String>) calendarDropdown.getModel()).getIndexOf(name) == -1) {
          calendarModel.addElement(name);
        }
        JOptionPane.showMessageDialog(frame, "Calendar Created Successfully", "Create Calendar",
            JOptionPane.INFORMATION_MESSAGE);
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
    JPanel newValuePanel = new JPanel(new CardLayout());
    JTextField nameField = new JTextField();
    JComboBox<String> timezoneCombo = new JComboBox<>(getTimeZoneIDs());
    timezoneCombo.setSelectedItem(ZoneId.systemDefault().toString());
    newValuePanel.add(nameField, "name");
    newValuePanel.add(timezoneCombo, "timezone");
    panel.add(new JLabel("New Value:"));
    panel.add(newValuePanel);
    propertyCombo.addActionListener(e -> {
      String prop = propertyCombo.getSelectedItem().toString().toLowerCase();
      CardLayout cl = (CardLayout) newValuePanel.getLayout();
      if (prop.equals("timezone")) {
        cl.show(newValuePanel, "timezone");
      } else {
        cl.show(newValuePanel, "name");
      }
    });
    ((CardLayout) newValuePanel.getLayout()).show(newValuePanel, "name");
    int res = JOptionPane.showConfirmDialog(frame, panel, "Edit Calendar",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      String calName = calendarNameField.getText().trim();
      String property = propertyCombo.getSelectedItem().toString().toLowerCase();
      String newValue;
      if (property.equals("timezone")) {
        newValue = timezoneCombo.getSelectedItem().toString();
      } else {
        newValue = nameField.getText().trim();
        if (newValue.isEmpty()) {
          JOptionPane.showMessageDialog(frame, "New value for 'Name' cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
          return;
        }
      }
      try{
        features.editCalendar(calName, property, newValue);
      if (calName.equalsIgnoreCase(activeCalendarName) && property.equals("name")) {
        activeCalendarName = newValue;
        activeCalendarLabel.setText("Active Calendar: " + activeCalendarName);
        int index = calendarModel.getIndexOf(calName);
        if (index != -1) {
          calendarModel.removeElementAt(index);
          calendarModel.insertElementAt(newValue, index);
          calendarDropdown.setSelectedItem(newValue);
        }
      }
      refreshCalendarPanel();

      JOptionPane.showMessageDialog(frame, "Calendar Updated successfully.", "Edit Calendar", JOptionPane.INFORMATION_MESSAGE);
    } catch (Exception ex) {
      JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
    }
  }

  private void editSingleEventDialog(LocalDate date) {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JSpinner startSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startSpinner, "yyyy-MM-dd'T'HH:mm");
    startSpinner.setEditor(startEditor);
    startSpinner.setValue(new Date());
    JSpinner endSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endSpinner, "yyyy-MM-dd'T'HH:mm");
    endSpinner.setEditor(endEditor);
    endSpinner.setValue(new Date());
    startSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(9, 0)));
    endSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(10, 0)));
    JTextField eventNameField = new JTextField();
    String[] properties = {"name", "description", "location", "from", "to"};
    JComboBox<String> propertyCombo = new JComboBox<>(properties);
    JPanel newValuePanel = new JPanel(new CardLayout());
    JTextField textField = new JTextField();
    JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd'T'HH:mm");
    dateSpinner.setEditor(dateEditor);
    dateSpinner.setValue(new Date());
    newValuePanel.add(textField, "text");
    newValuePanel.add(dateSpinner, "date");
    ((CardLayout) newValuePanel.getLayout()).show(newValuePanel, "text");

    propertyCombo.addActionListener(e -> {
      String selectedProp = propertyCombo.getSelectedItem().toString().toLowerCase();
      CardLayout cl = (CardLayout) newValuePanel.getLayout();
      if (selectedProp.equals("from") || selectedProp.equals("to")) {
        cl.show(newValuePanel, "date");
      } else {
        cl.show(newValuePanel, "text");
      }
    });

    panel.add(new JLabel("Event Name:"));
    panel.add(eventNameField);
    panel.add(new JLabel("Start DateTime:"));
    panel.add(startSpinner);
    panel.add(new JLabel("End DateTime:"));
    panel.add(endSpinner);
    panel.add(new JLabel("Property to Edit:"));
    panel.add(propertyCombo);
    panel.add(new JLabel("New Value:"));
    panel.add(newValuePanel);

    int res = JOptionPane.showConfirmDialog(frame, panel, "Edit Single Event",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      // TODO: Validate that event name is not empty.
      if (eventNameField.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(frame, "Event Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        return;
      }
      try {
        String startValue = sdf.format(startSpinner.getValue());
        String endValue = sdf.format(endSpinner.getValue());
        String property = propertyCombo.getSelectedItem().toString();
        String newValue;
        if (property.equalsIgnoreCase("from") || property.equalsIgnoreCase("to")) {
          newValue = sdf.format(dateSpinner.getValue());
        } else {
          newValue = textField.getText().trim();
        }
        if (property.equalsIgnoreCase("name") && newValue.isEmpty()) {
          JOptionPane.showMessageDialog(frame, "New value for 'name' cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
          return;
        }
        String resultMsg = features.editSingleEvent(property,
            eventNameField.getText().trim(), startValue,
            endValue, newValue);
        JOptionPane.showMessageDialog(frame, resultMsg, "Edit Event",
            JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
      refreshCalendarPanel();
    }
  }

  private void editMultipleEventsDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2));

    // Event name input.
    JTextField eventNameField = new JTextField();

    // TODO: Validate that event name is provided.
    // (This will be done after the user clicks OK.)

    // Property dropdown.
    String[] properties = {"name", "description", "location", "start date", "end date", "for", "until", "repeats"};
    JComboBox<String> propertyCombo = new JComboBox<>(properties);

    // New value input panel using CardLayout.
    JPanel newValuePanel = new JPanel(new CardLayout());
    JTextField newValueTextField = new JTextField();
    JSpinner newValueSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor newValueDateEditor = new JSpinner.DateEditor(newValueSpinner, "yyyy-MM-dd'T'HH:mm");
    newValueSpinner.setEditor(newValueDateEditor);
    newValueSpinner.setValue(new Date());
    // Panel for "repeats" property: checkboxes for days.
    JPanel repeatsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JCheckBox repMon = new JCheckBox("M");
    JCheckBox repTue = new JCheckBox("T");
    JCheckBox repWed = new JCheckBox("W");
    JCheckBox repThu = new JCheckBox("R");
    JCheckBox repFri = new JCheckBox("F");
    JCheckBox repSat = new JCheckBox("S");
    JCheckBox repSun = new JCheckBox("U");
    repeatsPanel.add(repMon);
    repeatsPanel.add(repTue);
    repeatsPanel.add(repWed);
    repeatsPanel.add(repThu);
    repeatsPanel.add(repFri);
    repeatsPanel.add(repSat);
    repeatsPanel.add(repSun);

    newValuePanel.add(newValueTextField, "text");
    newValuePanel.add(newValueSpinner, "date");
    newValuePanel.add(repeatsPanel, "repeats");
    ((CardLayout) newValuePanel.getLayout()).show(newValuePanel, "text");

    propertyCombo.addActionListener(e -> {
      String prop = propertyCombo.getSelectedItem().toString().toLowerCase();
      CardLayout cl = (CardLayout) newValuePanel.getLayout();
      if (prop.equals("start date") || prop.equals("end date") || prop.equals("until")) {
        cl.show(newValuePanel, "date");
      } else if (prop.equals("repeats")) {
        cl.show(newValuePanel, "repeats");
      } else {
        cl.show(newValuePanel, "text");
      }
    });

    // "From DateTime" controls.
    JCheckBox useFromCheckBox = new JCheckBox("Use From DateTime");
    JSpinner fromSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor fromEditor = new JSpinner.DateEditor(fromSpinner, "yyyy-MM-dd'T'HH:mm");
    fromSpinner.setEditor(fromEditor);
    fromSpinner.setValue(new Date());
    fromSpinner.setEnabled(false);
    useFromCheckBox.addActionListener(e -> fromSpinner.setEnabled(useFromCheckBox.isSelected()));

    panel.add(new JLabel("Event Name:"));
    panel.add(eventNameField);
    panel.add(new JLabel("Property to Edit:"));
    panel.add(propertyCombo);
    panel.add(new JLabel("New Value:"));
    panel.add(newValuePanel);
    panel.add(new JLabel("Include From DateTime:"));
    panel.add(useFromCheckBox);
    panel.add(new JLabel("From DateTime:"));
    panel.add(fromSpinner);

    int res = JOptionPane.showConfirmDialog(frame, panel, "Edit Multiple Events",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      // TODO: Validate that event name is not empty.
      if (eventNameField.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(frame, "Event Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        return;
      }
      String property = propertyCombo.getSelectedItem().toString();
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
      String from = "";
      if (useFromCheckBox.isSelected()) {
        from = sdf.format(fromSpinner.getValue());
      }
      String newValue;
      if (property.equalsIgnoreCase("start date") || property.equalsIgnoreCase("end date")
          || property.equalsIgnoreCase("until")) {
        newValue = sdf.format(newValueSpinner.getValue());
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
        newValue = newValueTextField.getText().trim();
      }
      try {
        String resultMsg = features.editMultipleEvents(property,
            eventNameField.getText().trim(), from, newValue);
        JOptionPane.showMessageDialog(frame, resultMsg, "Edit Multiple Events",
            JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
      refreshCalendarPanel();
    }
  }

  private void updateFileMenu(JMenu fileMenu) {
    fileMenu.removeAll();
    JMenuItem exportItem = new JMenuItem("Export Calendar");
    exportItem.addActionListener(e -> {
      exportCalendarDialog();
      updateFileMenu(fileMenu);
    });
    fileMenu.add(exportItem);
    JMenuItem importItem = new JMenuItem("Import Calendar");
    importItem.addActionListener(e -> {
      importCalendarDialog();
      updateFileMenu(fileMenu);
    });
    fileMenu.add(importItem);

    fileMenu.addSeparator();
    JMenuItem exitItem = new JMenuItem("Exit");
    exitItem.addActionListener(e -> System.exit(0));
    fileMenu.add(exitItem);
  }

  private void updateCalendarMenu(JMenu calendarMenu) {
    calendarMenu.removeAll();
    JMenuItem editItem = new JMenuItem("Edit Current Calendar");
    editItem.addActionListener(e -> {
      editCalendarDialog();
      updateCalendarMenu(calendarMenu);
    });
    calendarMenu.add(editItem);
    JMenuItem newItem = new JMenuItem("New Calendar");
    newItem.addActionListener(e -> {
      createCalendarDialog();
      updateCalendarMenu(calendarMenu);
    });
    calendarMenu.add(newItem);
    calendarMenu.addSeparator();
  }

  private void exportCalendarDialog() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Export Calendar to CSV");
    int res = fileChooser.showSaveDialog(frame);
    if (res == JFileChooser.APPROVE_OPTION) {
      java.io.File fileToSave = fileChooser.getSelectedFile();
      try {
        String message = features.exportCalendar(fileToSave.getAbsolutePath());
        JOptionPane.showMessageDialog(frame, message, "Export Calendar",
            JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void importCalendarDialog() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Import Calendar from CSV");
    int res = fileChooser.showOpenDialog(frame);
    if (res == JFileChooser.APPROVE_OPTION) {
      java.io.File fileToImport = fileChooser.getSelectedFile();
      try {
        String message = features.importCalendar(fileToImport.getAbsolutePath());
        JOptionPane.showMessageDialog(frame, message, "Import Calendar",
            JOptionPane.INFORMATION_MESSAGE);
        refreshCalendarPanel();
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  @Override
  public void input() {
  }
}
