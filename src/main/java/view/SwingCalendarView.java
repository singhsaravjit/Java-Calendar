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

  // For switching calendars via dropdown.
  private JComboBox<String> calendarDropdown;
  private DefaultComboBoxModel<String> calendarModel = new DefaultComboBoxModel<>(new String[] { "Default" });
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

    // Top panel: Navigation, active calendar label, and calendar dropdown.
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

    // Switch panel for calendar dropdown.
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
    // NEW: About Us menu
    JMenu aboutMenu = new JMenu("About Us");
    JMenuItem aboutItem = new JMenuItem("About Us");
    aboutItem.addActionListener(e -> {
      // Customize the message as needed.
      JOptionPane.showMessageDialog(frame,
          "Calendar Application v1.0\n"
              +"Developed by: Dinesh Bachchani && Saravjit Singh\n",
          "About Us", JOptionPane.INFORMATION_MESSAGE);
    });
    aboutMenu.add(aboutItem);
    menuBar.add(aboutMenu);
    frame.setJMenuBar(menuBar);

    frame.add(topPanel, BorderLayout.NORTH);

    // Center panel: Calendar grid.
    calendarPanel = new JPanel(new GridLayout(0, 7));
    refreshCalendarPanel();
    frame.add(calendarPanel, BorderLayout.CENTER);

    // Bottom panel: Control buttons.
    JPanel controlPanel = new JPanel();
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

    // Get the active calendar's time zone using the new Features method.
    ZoneId activeZone = features.getActiveCalendarTimezone();
    LocalDate today = LocalDate.now(activeZone);

    for (int day = 1; day <= daysInMonth; day++) {
      LocalDate date = currentYearMonth.atDay(day);
      JButton dayButton = new JButton(String.valueOf(day));
      dayButton.setPreferredSize(new Dimension(50, 40));
      dayButton.setMargin(new Insets(0, 0, 0, 0));

      // Highlight the current day.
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


  private void showEventsForDay(LocalDate date) {
    String events = features.getEventsOn(date.toString());
    Object[] options;
    if (events == null || events.isEmpty() || events.contains("No events")) {
      options = new String[] {"Create Event", "Cancel"};
    } else {
      options = new String[] {"Create Event", "Edit Event", "Cancel"};
    }
    int option = JOptionPane.showOptionDialog(frame, events, "Events on " + date,
        JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
        null, options, options[0]);
    if (option == 0) {
      createEventDialog(date);
    } else if (option == 1 && !(events == null || events.isEmpty() || events.contains("No events"))) {
      editSingleEventDialog(date);
    }
  }

  // Overloaded createEventDialog that pre-populates with a selected date.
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
    endSpinner.setValue(new Date()); // Default value: current date/time

    startSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(9, 0)));
    endSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(10, 0)));
// Add the spinners to the panel instead of JTextFields.
    JTextField eventNameField = new JTextField();
//    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
//    String defaultStart = sdf.format(startSpinner.getValue());
//    String defaultEnd = sdf.format(endSpinner.getValue());
//    JTextField startField = new JTextField(defaultStart);
//    JTextField endField = new JTextField(defaultEnd);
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
    panel.add(new JLabel("Start DateTime:"));
    panel.add(startSpinner);
    panel.add(new JLabel("End DateTime:"));
    panel.add(endSpinner);
    //panel.add(new JLabel("Start DateTime:"));     panel.add(startField);
    // panel.add(new JLabel("End DateTime:"));       panel.add(endField);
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
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
      String startValue = sdf.format(startSpinner.getValue());
      String endValue = sdf.format(endSpinner.getValue());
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
         features.createEvent(
            eventNameField.getText().trim(),
            startValue,
            endValue,
            descriptionField.getText().trim(),
            locationField.getText().trim(),
            privateCheckBox.isSelected(),
            recurringOptions
        );
        JOptionPane.showMessageDialog(frame, "Event Created", "Create Event", JOptionPane.INFORMATION_MESSAGE);
      } catch(Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
      refreshCalendarPanel();
    }
  }

  // Fallback createEventDialog that does not pre-populate a date.
  private void createEventDialog() {
    createEventDialog(LocalDate.now());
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
      String timezone = (String) timezoneCombo.getSelectedItem();
      try {
        features.createCalendar(name, timezone);
        if (((DefaultComboBoxModel<String>) calendarDropdown.getModel()).getIndexOf(name) == -1) {
          calendarModel.addElement(name);
        }
        JOptionPane.showMessageDialog(frame, "message", "Create Calendar", JOptionPane.INFORMATION_MESSAGE);
      } catch(Exception ex) {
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

    // Calendar name field (pre-filled with the active calendar name)
    JTextField calendarNameField = new JTextField(activeCalendarName);
    panel.add(new JLabel("Calendar Name:"));
    panel.add(calendarNameField);

    // Property dropdown for "Name" or "Timezone"
    String[] properties = {"Name", "Timezone"};
    JComboBox<String> propertyCombo = new JComboBox<>(properties);
    panel.add(new JLabel("Property to Edit:"));
    panel.add(propertyCombo);

    // Create a panel with CardLayout for the new value input.
    JPanel newValuePanel = new JPanel(new CardLayout());

    // For editing name, we use a JTextField.
    JTextField nameField = new JTextField();
    // For editing timezone, we use a JComboBox with IANA timezones.
    JComboBox<String> timezoneCombo = new JComboBox<>(getTimeZoneIDs());
    timezoneCombo.setSelectedItem(ZoneId.systemDefault().toString());

    // Add both components to the newValuePanel.
    newValuePanel.add(nameField, "name");
    newValuePanel.add(timezoneCombo, "timezone");

    panel.add(new JLabel("New Value:"));
    panel.add(newValuePanel);

    // TODO: Add listener to propertyCombo to switch newValuePanel's card.
    propertyCombo.addActionListener(e -> {
      String prop = propertyCombo.getSelectedItem().toString().toLowerCase();
      CardLayout cl = (CardLayout) newValuePanel.getLayout();
      if (prop.equals("timezone")) {
        cl.show(newValuePanel, "timezone");
      } else {
        cl.show(newValuePanel, "name");
      }
    });
    // Set initial card (default to "name").
    ((CardLayout)newValuePanel.getLayout()).show(newValuePanel, "name");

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
      }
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
      JOptionPane.showMessageDialog(frame, "abc", "Edit Calendar", JOptionPane.INFORMATION_MESSAGE);
    }
  }

  private void editSingleEventDialog(LocalDate date) {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JSpinner startSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startSpinner, "yyyy-MM-dd'T'HH:mm");
    startSpinner.setEditor(startEditor);
    startSpinner.setValue(new Date()); // Default value: current date/time

    JSpinner endSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endSpinner, "yyyy-MM-dd'T'HH:mm");
    endSpinner.setEditor(endEditor);
    endSpinner.setValue(new Date()); // Default value: current date/time

    startSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(9, 0)));
    endSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(10, 0)));

    JTextField eventNameField = new JTextField();
    String[] properties = {"name", "description", "location", "from", "to"};
    JComboBox<String> propertyCombo = new JComboBox<>(properties);
    JTextField newValueField = new JTextField();
    panel.add(new JLabel("Event Name:")); panel.add(eventNameField);
    panel.add(new JLabel("Start DateTime:")); panel.add(startSpinner);
    panel.add(new JLabel("End DateTime:")); panel.add(endSpinner);
    panel.add(new JLabel("Property to Edit:")); panel.add(propertyCombo);
    panel.add(new JLabel("New Value:")); panel.add(newValueField);
    int res = JOptionPane.showConfirmDialog(frame, panel, "Edit Single Event",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      try{
        String startValue = sdf.format(startSpinner.getValue());
        String endValue = sdf.format(endSpinner.getValue());
        String property = propertyCombo.getSelectedItem().toString();
      features.editSingleEvent(property,
          eventNameField.getText().trim(), startValue,
          endValue, newValueField.getText().trim());
      JOptionPane.showMessageDialog(frame, "Event updated", "Edit Event", JOptionPane.INFORMATION_MESSAGE);
    } catch(Exception ex) {
      JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
      refreshCalendarPanel();
    }
  }

  private void editMultipleEventsDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField eventNameField = new JTextField();
    String[] properties = {"name", "description", "location", "start date", "end date", "for", "until", "repeats"};
    JComboBox<String> propertyCombo = new JComboBox<>(properties);
    JTextField newValueField = new JTextField();
    JCheckBox useFromCheckBox = new JCheckBox("Use From DateTime");
    JSpinner fromSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor fromEditor = new JSpinner.DateEditor(fromSpinner, "yyyy-MM-dd'T'HH:mm");
    fromSpinner.setEditor(fromEditor);
    fromSpinner.setValue(new Date()); // Default value: current date/time.
    fromSpinner.setEnabled(false);
    useFromCheckBox.addActionListener(e -> fromSpinner.setEnabled(useFromCheckBox.isSelected()));
//    JTextField fromField = new JTextField("yyyy-MM-ddTHH:mm (optional)");
    panel.add(new JLabel("Event Name:"));
    panel.add(eventNameField);
    panel.add(new JLabel("Property to Edit:"));
    panel.add(propertyCombo);
    panel.add(new JLabel("New Value:"));
    panel.add(newValueField);
    // Add the checkbox and spinner.
    panel.add(new JLabel("Include From DateTime:"));
    panel.add(useFromCheckBox);
    panel.add(new JLabel("From DateTime:"));
    panel.add(fromSpinner);
    int res = JOptionPane.showConfirmDialog(frame, panel, "Edit Multiple Events",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (res == JOptionPane.OK_OPTION) {
      String property = propertyCombo.getSelectedItem().toString();
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
      String from = "";
      if (useFromCheckBox.isSelected()) {
        from = sdf.format(fromSpinner.getValue());
      }
      features.editMultipleEvents(property,
          eventNameField.getText().trim(), from, newValueField.getText().trim());
      refreshCalendarPanel();
    }
  }

  private void updateFileMenu(JMenu fileMenu) {
    fileMenu.removeAll();
    // TODO: Add Export Calendar menu item.
    JMenuItem exportItem = new JMenuItem("Export Calendar");
    exportItem.addActionListener(e -> {
      exportCalendarDialog();
      updateCalendarMenu(fileMenu);
    });
    fileMenu.add(exportItem);

    // TODO: Add Import Calendar menu item.
    JMenuItem importItem = new JMenuItem("Import Calendar");
    importItem.addActionListener(e -> {
      importCalendarDialog();
      updateCalendarMenu(fileMenu);
    });
    fileMenu.add(importItem);
  }

  private void updateCalendarMenu(JMenu calendarMenu) {
    calendarMenu.removeAll();
    for (int i = 0; i < calendarModel.getSize(); i++) {
      String calName = calendarModel.getElementAt(i);
      JMenuItem item = new JMenuItem(calName);
      item.addActionListener(e -> {
        features.switchCalendar(calName);
        activeCalendarName = calName;
        activeCalendarLabel.setText("Active Calendar: " + activeCalendarName);
        refreshCalendarPanel();
      });
      calendarMenu.add(item);
    }
    calendarMenu.addSeparator();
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
        // Call high-level export method; ensure Features.exportCalendar exists.
        String message = features.exportCalendar(fileToSave.getAbsolutePath());
        JOptionPane.showMessageDialog(frame, message, "Export Calendar", JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  // TODO: Add this method to handle importing a calendar.
  private void importCalendarDialog() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Import Calendar from CSV");
    int res = fileChooser.showOpenDialog(frame);
    if (res == JFileChooser.APPROVE_OPTION) {
      java.io.File fileToImport = fileChooser.getSelectedFile();
      try {
        // Call high-level import method; ensure Features.importCalendar exists.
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
    // Not used in the GUI version.
  }
}
