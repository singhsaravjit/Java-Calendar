package view;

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
  }

  private void initialize() {
    frame = new JFrame("Calendar Application");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setSize(800, 600);
    frame.setLayout(new BorderLayout());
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
    frame.add(navigationPanel, BorderLayout.NORTH);
    calendarPanel = new JPanel(new GridLayout(0, 7));
    refreshCalendarPanel();
    frame.add(calendarPanel, BorderLayout.CENTER);
    JPanel controlPanel = new JPanel();
    JButton createEventButton = new JButton("Create Event");
    createEventButton.addActionListener(e -> createEventDialog());
    controlPanel.add(createEventButton);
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
    JOptionPane.showMessageDialog(frame, result, "Events on " + date.toString(), JOptionPane.INFORMATION_MESSAGE);
  }

  private void createEventDialog() {
    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField eventNameField = new JTextField();
    JTextField startField = new JTextField("yyyy-MM-ddTHH:mm");
    JTextField endField = new JTextField("yyyy-MM-ddTHH:mm");
    JTextField descriptionField = new JTextField();
    JTextField locationField = new JTextField();
    JCheckBox privateCheckBox = new JCheckBox("Private");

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
      String response = controller.processInput(command);
      JOptionPane.showMessageDialog(frame, response, "Create Event", JOptionPane.INFORMATION_MESSAGE);
      refreshCalendarPanel();
    }
  }

  @Override
  public void input() {

  }
}
