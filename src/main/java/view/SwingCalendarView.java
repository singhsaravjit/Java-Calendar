package view;

import controller.IFeatures;
import dto.CalendarDTO;
import dto.CreateEventDTO;
import dto.EditCalendarDTO;
import dto.EditSingleEventDTO;
import java.text.SimpleDateFormat;
import java.time.YearMonth;
import java.time.LocalDate;
import java.time.ZoneId;
import java.awt.*;

import javax.swing.*;

import view.dialogs.CreateCalendarDialog;
import view.dialogs.CreateEventDialog;
import view.dialogs.EditCalendarDialog;
import view.dialogs.EditMultipleEventsDialog;
import view.dialogs.EditSingleEventDialog;
import view.dialogs.ExportCalendarDialog;
import view.dialogs.ImportCalendarDialog;

public class SwingCalendarView implements ICalendarView {

  private IFeatures IFeatures;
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

  public SwingCalendarView(IFeatures IFeatures) {
    this.IFeatures = IFeatures;
    this.currentYearMonth = YearMonth.now();
    initDefaultCalendar();
    initialize();
  }

  private void initDefaultCalendar() {
    String defaultCalendarName = "Default";
    String systemTimezone = ZoneId.systemDefault().toString();
    IFeatures.createCalendar(defaultCalendarName, systemTimezone);
    IFeatures.switchCalendar(defaultCalendarName);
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
        IFeatures.switchCalendar(selected);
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
      String buttonText = String.valueOf(day);
      String events = IFeatures.getEventsOn(date.toString());
      if (events != null && !events.isEmpty() && !events.contains("No events")) {
        String[] lines = events.split("\n");
        String firstLine = lines[0];
        int subjIndex = firstLine.indexOf("subject='");
        if (subjIndex != -1) {
          int subjectStart = subjIndex + "subject='".length();
          int subjectEnd = firstLine.indexOf("'", subjectStart);
          if (subjectEnd != -1) {
            String subject = firstLine.substring(subjectStart, subjectEnd);
            buttonText = "<html>" + day + "<br><font size='2' color='blue'>" + subject + "</font></html>";
          }
        }
      }
      JButton dayButton = new JButton(buttonText);
      dayButton.setPreferredSize(new Dimension(50, 40));
      dayButton.setMargin(new Insets(0, 0, 0, 0));
      LocalDate today = LocalDate.now(IFeatures.getActiveCalendarTimezone());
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
    String events = IFeatures.getEventsOn(date.toString());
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
    CreateEventDialog dialog = new CreateEventDialog(frame, date);
    CreateEventDTO result = dialog.showDialog();
    if (result != null) {
      try {
        String message = IFeatures.createEvent(
            result.eventName,
            result.startDateTime,
            result.endDateTime,
            result.description,
            result.location,
            result.isPrivate,
            result.recurringOptions
        );
        JOptionPane.showMessageDialog(frame, message, "Create Event", JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
      refreshCalendarPanel();
    }
  }


  private void createCalendarDialog() {
    // Create and display the CreateCalendarDialog.
    CreateCalendarDialog dialog = new CreateCalendarDialog(frame);
    CalendarDTO result = dialog.showDialog();
    if (result != null) {
      try {
        IFeatures.createCalendar(result.calendarName, result.timezone);
        // Add the new calendar to the dropdown if it's not already there.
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


  private void editCalendarDialog() {
    // Create and display the EditCalendarDialog.
    EditCalendarDialog dialog = new EditCalendarDialog(frame, activeCalendarName);
    EditCalendarDTO result = dialog.showDialog();
    if (result != null) {
      try {
        IFeatures.editCalendar(result.calendarName, result.property, result.newValue);
        // If editing the calendar name of the active calendar, update activeCalendarName and dropdown.
        if (result.property.equals("name") && result.calendarName.equalsIgnoreCase(activeCalendarName)) {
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
        JOptionPane.showMessageDialog(frame, "Calendar Updated successfully.", "Edit Calendar", JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void editSingleEventDialog(LocalDate date) {
    EditSingleEventDialog dialog = new EditSingleEventDialog(frame, date);
    EditSingleEventDTO result = dialog.showDialog();
    if (result != null) {
      try {
        String resultMsg = IFeatures.editSingleEvent(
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

  private void editMultipleEventsDialog() {
    EditMultipleEventsDialog dialog = new EditMultipleEventsDialog(frame);
    EditMultipleEventsDialog.EditMultipleEventsResult result = dialog.showDialog();
    if (result != null) {
      try {
        String resultMsg = IFeatures.editMultipleEvents(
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


  private void updateFileMenu(JMenu fileMenu) {
    fileMenu.removeAll();

    // In your updateFileMenu or wherever you want to call export/import:
    JMenuItem exportItem = new JMenuItem("Export Calendar");
    exportItem.addActionListener(e -> {
      ExportCalendarDialog.showDialog(frame, IFeatures);
      updateFileMenu(fileMenu);
    });
    fileMenu.add(exportItem);

    JMenuItem importItem = new JMenuItem("Import Calendar");
    importItem.addActionListener(e -> {
      ImportCalendarDialog.showDialog(frame, IFeatures);
      updateFileMenu(fileMenu);
      refreshCalendarPanel();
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

  @Override
  public void input() {
  }
}
