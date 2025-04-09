package view;

import controller.IFeatures;
import dto.CalendarDTO;
import dto.CreateEventDTO;
import dto.EditCalendarDTO;
import dto.EditSingleEventDTO;
import java.time.DayOfWeek;
import java.time.YearMonth;
import java.time.LocalDate;
import java.time.ZoneId;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import view.dialogs.CreateCalendarDialog;
import view.dialogs.CreateEventDialog;
import view.dialogs.EditCalendarDialog;
import view.dialogs.EditMultipleEventsDialog;
import view.dialogs.EditSingleEventDialog;
import view.dialogs.ExportCalendarDialog;
import view.dialogs.ImportCalendarDialog;

/**
 * This class is used to creates and manages the main calendar user interface using Swing.
 * It implements the ICalendarView interface and uses a Features object to work with
 * calendars and events. The calendar view shows a month view with days, events,
 * and holidays. It also provides menus to create and edit calendars and events.
 */
public class SwingCalendarView implements ICalendarView {

  private final IFeatures features;
  private JFrame frame;
  private JPanel calendarPanel;
  private JLabel monthLabel;
  private YearMonth currentYearMonth;
  private JLabel activeCalendarLabel;
  private String activeCalendarName;
  private JComboBox<String> calendarDropdown;
  private final DefaultComboBoxModel<String> calendarModel = new DefaultComboBoxModel<>(
      new String[]{"Default"});

  /**
   * This constructor is used to initialize a calendar view.
   * @param IFeatures instance that provides methods for calendar operations.
   */
  public SwingCalendarView(IFeatures IFeatures) {
    this.features = IFeatures;
    this.currentYearMonth = YearMonth.now();
    initDefaultCalendar();
    initialize();
  }

  /**
   * This method is used to initializes the default calendar on start.
   * It creates a default calendar and switches to it.
   */
  private void initDefaultCalendar() {
    String defaultCalendarName = "Default";
    String systemTimezone = ZoneId.systemDefault().toString();
    features.createCalendar(defaultCalendarName, systemTimezone);
    features.switchCalendar(defaultCalendarName);
    activeCalendarName = defaultCalendarName;
  }

  /**
   * This method is used to sets up the main frame, menus, and panels.
   * This method creates the calendar navigation controls, menus, and the main calendar grid.
   */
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

    prevButton.setMargin(new Insets(0, 200, 0, 0));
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
    aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(frame,
        "Calendar Application v1.0\n"
            + "Developed by: Dinesh Bachchani && Saravjit Singh\n",
        "About Us", JOptionPane.INFORMATION_MESSAGE));
    aboutMenu.add(aboutItem);
    menuBar.add(aboutMenu);
    frame.setJMenuBar(menuBar);
    frame.add(topPanel, BorderLayout.NORTH);
    calendarPanel = new JPanel(new GridLayout(0, 7));
    refreshCalendarPanel();
    frame.add(calendarPanel, BorderLayout.CENTER);
    frame.setVisible(true);
  }

  /**
   * This helper method is used to updates the month label to show the current month and year.
   */
  private void updateMonthLabel() {
    monthLabel.setText(currentYearMonth.getMonth().toString() + " " + currentYearMonth.getYear());
  }

  /**
   * This helper method is used to Refreshes the calendar view.
   * This method rebuilds the calendar view with day labels, and creates a button for each day.
   * It also shows events and US holidays, and sets different colors for today,
   * holidays, and weekends.
   */
  private void refreshCalendarPanel() {
    calendarPanel.removeAll();
    String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    for (String day : dayNames) {
      JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
      dayLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
      dayLabel.setOpaque(true);
      dayLabel.setBackground(Color.WHITE);
      dayLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
      calendarPanel.add(dayLabel);
    }
    LocalDate firstOfMonth = currentYearMonth.atDay(1);
    int firstDayIndex = firstOfMonth.getDayOfWeek().getValue() % 7;
    for (int i = 0; i < firstDayIndex; i++) {
      JPanel emptyPanel = new JPanel();
      emptyPanel.setOpaque(true);
      emptyPanel.setBackground(Color.WHITE);
      emptyPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
      calendarPanel.add(emptyPanel);
    }
    Map<LocalDate, String> holidays = getUSHolidays(currentYearMonth);
    int daysInMonth = currentYearMonth.lengthOfMonth();
    LocalDate today = LocalDate.now(features.getActiveCalendarTimezone());
    final int MAX_DISPLAY = 2;

    for (int day = 1; day <= daysInMonth; day++) {
      LocalDate date = currentYearMonth.atDay(day);
      String buttonText = "<html>" + day;
      java.util.List<String> eventLines = new java.util.ArrayList<>();
      if (holidays.containsKey(date)) {
        String holidayName = holidays.get(date);
        eventLines.add("<font size='2' color='red'>" + holidayName + "</font>");
      }
      String events = features.getEventsOn(date.toString());
      if (events != null && !events.isEmpty() && !events.contains("No events")) {
        String[] lines = events.split("\n");
        for (String line : lines) {
          int subjIndex = line.indexOf("subject='");
          if (subjIndex != -1) {
            int subjectStart = subjIndex + "subject='".length();
            int subjectEnd = line.indexOf("'", subjectStart);
            if (subjectEnd != -1) {
              String subject = line.substring(subjectStart, subjectEnd);
              eventLines.add("<font size='2' color='blue'>" + subject + "</font>");
            }
          } else {
            eventLines.add("<font size='2' color='blue'>" + line + "</font>");
          }
        }
      }
      int totalEvents = eventLines.size();
      for (int i = 0; i < Math.min(totalEvents, MAX_DISPLAY); i++) {
        buttonText += "<br>" + eventLines.get(i);
      }
      if (totalEvents > MAX_DISPLAY) {
        buttonText +=
            "<br><font size='2' color='blue'>+" + (totalEvents - MAX_DISPLAY) + " more</font>";
      }
      buttonText += "</html>";
      JButton dayButton = new JButton(buttonText);
      dayButton.setFont(new Font("SansSerif", Font.PLAIN, 12));
      dayButton.setMargin(new Insets(0, 0, 0, 0));
      dayButton.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
      dayButton.setOpaque(true);
      dayButton.setContentAreaFilled(true);
      if (date.equals(today)) {
        dayButton.setBackground(Color.YELLOW);
      } else if (holidays.containsKey(date)) {
        dayButton.setBackground(new Color(255, 200, 200));
      } else if (date.getDayOfWeek() == DayOfWeek.SATURDAY ||
          date.getDayOfWeek() == DayOfWeek.SUNDAY) {
        dayButton.setBackground(new Color(173, 216, 230));
      } else {
        dayButton.setBackground(Color.WHITE);
      }
      dayButton.addActionListener(e -> showEventsForDay(date));
      calendarPanel.add(dayButton);
    }
    calendarPanel.revalidate();
    calendarPanel.repaint();
  }

  /**
   * This method is used to shows a dialog with events for the given day.
   * @param date the day whose events will be shown.
   */
  private void showEventsForDay(LocalDate date) {
    String events = features.getEventsOn(date.toString());
    Object[] options;
    final boolean noEvents = events == null || events.isEmpty() || events.contains(
        "No events");
    if (noEvents) {
      options = new String[]{"Create Event", "Cancel"};
    } else {
      options = new String[]{"Create Event", "Edit Event", "Cancel"};
    }
    int option = JOptionPane.showOptionDialog(frame, events, "Events on " + date,
        JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
        null, options, options[0]);
    if (option == 0) {
      createEventDialog(date);
    } else if (option == 1 && !noEvents) {
      editSingleEventDialog(date);
    }
  }

  /**
   * This method is used to open the Create Event dialog for the given date.
   * @param date the date for which to create a new event.
   */
  private void createEventDialog(LocalDate date) {
    CreateEventDialog dialog = new CreateEventDialog(frame, date);
    CreateEventDTO result = dialog.showDialog();
    if (result != null) {
      try {
        String message = features.createEvent(result.eventName, result.startDateTime,
            result.endDateTime, result.description, result.location, result.isPrivate,
            result.recurringOptions);
        JOptionPane.showMessageDialog(frame, message, "Create Event",
            JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
      refreshCalendarPanel();
    }
  }

  /**
   * This method is used to open the Create Calendar dialog.
   */
  private void createCalendarDialog() {
    CreateCalendarDialog dialog = new CreateCalendarDialog(frame);
    CalendarDTO result = dialog.showDialog();
    if (result != null) {
      try {
        features.createCalendar(result.calendarName, result.timezone);
        // Add the new calendar to the dropdown if it's not already there.
        features.createCalendar(result.calendarName, result.timezone);
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) calendarDropdown.getModel();
        if (model.getIndexOf(result.calendarName) == -1) {
          calendarModel.addElement(result.calendarName);
        }
        JOptionPane.showMessageDialog(frame, "Calendar Created Successfully",
            "Create Calendar", JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  /**
   * This method is used to open the Edit Calendar dialog.
   */
  private void editCalendarDialog() {
    EditCalendarDialog dialog = new EditCalendarDialog(frame, activeCalendarName);
    EditCalendarDTO result = dialog.showDialog();
    if (result != null) {
      try {
        features.editCalendar(result.calendarName, result.property, result.newValue);
        if (result.property.equals("name") && result.calendarName.equalsIgnoreCase(
            activeCalendarName)) {
          features.editCalendar(result.calendarName, result.property, result.newValue);
          // If editing the calendar name of the active calendar, update activeCalendarName and dropdown.
          if (result.property.equals("name") && result.calendarName.equalsIgnoreCase(
              activeCalendarName)) {
            activeCalendarName = result.newValue;
            activeCalendarLabel.setText("Active Calendar: " + activeCalendarName);
            int index = calendarModel.getIndexOf(result.calendarName);
            if (index != -1) {
              calendarModel.removeElementAt(index);
              calendarModel.insertElementAt(result.newValue, index);
              calendarDropdown.setSelectedItem(result.newValue);
            }
          }
          refreshCalendarPanel();
          JOptionPane.showMessageDialog(frame, "Calendar Updated successfully.", "Edit Calendar",
              JOptionPane.INFORMATION_MESSAGE);
        }
      } catch(Exception ex){
          JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
      }
    }

  /**
   * This method is used to open the Edit Single Event dialog for a given date.
   * @param date represents the date for which to edit an event.
   */
  private void editSingleEventDialog(LocalDate date) {
    EditSingleEventDialog dialog = new EditSingleEventDialog(frame, date);
    EditSingleEventDTO result = dialog.showDialog();
    if (result != null) {
      try {
        String resultMsg = features.editSingleEvent(
            result.property,
            result.eventName,
            result.startValue,
            result.endValue,
            result.newValue
        );
        JOptionPane.showMessageDialog(frame, resultMsg, "Edit Event", JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
      refreshCalendarPanel();
    }
  }

  /**
   * This method is used to open the Edit Multiple Events dialog.
   */
  private void editMultipleEventsDialog() {
    EditMultipleEventsDialog dialog = new EditMultipleEventsDialog(frame);
    EditMultipleEventsDialog.EditMultipleEventsResult result = dialog.showDialog();
    if (result != null) {
      try {
        String resultMsg = features.editMultipleEvents(
            result.property,
            result.eventName,
            result.fromValue,
            result.newValue
        );
        JOptionPane.showMessageDialog(frame, resultMsg, "Edit Multiple Events", JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
      refreshCalendarPanel();
    }
  }

  /**
   * This method is used to updates the File menu with options for export, import, and exit.
   * @param fileMenu represents the File menu to update.
   */
  private void updateFileMenu(JMenu fileMenu) {
    fileMenu.removeAll();
    JMenuItem exportItem = new JMenuItem("Export Calendar");
    exportItem.addActionListener(e -> {
      ExportCalendarDialog.showDialog(frame, features);
      updateFileMenu(fileMenu);
    });
    fileMenu.add(exportItem);
    JMenuItem importItem = new JMenuItem("Import Calendar");
    importItem.addActionListener(e -> {
      ImportCalendarDialog.showDialog(frame, features);
      updateFileMenu(fileMenu);
      refreshCalendarPanel();
    });
    fileMenu.add(importItem);

    fileMenu.addSeparator();
    JMenuItem exitItem = new JMenuItem("Exit");
    exitItem.addActionListener(e -> System.exit(0));
    fileMenu.add(exitItem);
  }

  /**
   * This method is used to updates the Calendar menu with options to edit or create a new calendar.
   * @param calendarMenu represents the Calendar menu to update.
   */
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

  /**
   * This helper method is used to returns a map of US holidays for the given month.
   * It adds fixed holidays like New Year's Day, Independence Day, Christmas, as well as computed
   * holidays like Memorial Day and Thanksgiving.
   * @param ym the YearMonth for which to get the holidays.
   * @return a map where the key is the holiday date and the value is the holiday name.
   */
  private Map<LocalDate, String> getUSHolidays(YearMonth ym) {
    Map<LocalDate, String> holidays = new HashMap<>();
    int year = ym.getYear();
    if (ym.getMonthValue() == 1) {
      holidays.put(LocalDate.of(year, 1, 1), "New Year's Day");
    }
    if (ym.getMonthValue() == 7) {
      holidays.put(LocalDate.of(year, 7, 4), "Independence Day");
    }
    if (ym.getMonthValue() == 12) {
      holidays.put(LocalDate.of(year, 12, 25), "Christmas");
    }
    if (ym.getMonthValue() == 5) {
      LocalDate lastDay = LocalDate.of(year, 5, ym.lengthOfMonth());
      while (lastDay.getDayOfWeek() != DayOfWeek.MONDAY) {
        lastDay = lastDay.minusDays(1);
      }
      holidays.put(lastDay, "Memorial Day");
    }
    if (ym.getMonthValue() == 11) {
      LocalDate firstDay = LocalDate.of(year, 11, 1);
      int count = 0;
      LocalDate thanksgiving = firstDay;
      while (true) {
        if (thanksgiving.getDayOfWeek() == DayOfWeek.THURSDAY) {
          count++;
        }
        if (count == 4) {
          break;
        }
        thanksgiving = thanksgiving.plusDays(1);
      }
      holidays.put(thanksgiving, "Thanksgiving");
    }
    return holidays;
  }

  @Override
  public void input() {
  }
}
