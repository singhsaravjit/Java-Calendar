import static org.junit.Assert.assertTrue;

import controller.CalendarController;
import controller.IController;

import java.io.StringReader;
import java.time.LocalDateTime;
import java.time.ZoneId;

import model.ICalendar;
import model.ICalendarManager;

import org.junit.Test;

import view.ICalendarView;
import view.InteractiveCalendarView;

/**
 * Mock-based testing for the CalendarController.
 */
public class CalendarControllerMockTest {

  @Test
  public void testCreateCalendarCommand() {
    String inputCommands = "create calendar --name MyCal --timezone Asia/Kolkata\n" + "exit\n";
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IController controller = new CalendarController(mockManager);
    StringReader in = new StringReader(inputCommands);
    StringBuilder out = new StringBuilder();
    ICalendarView view = new InteractiveCalendarView(controller, in, out);
    view.input();
    String logOutput = log.toString();
    assertTrue(logOutput.contains("createCalendar(MyCal, Asia/Kolkata)"));
  }

  @Test
  public void testUseCalendarCommand() {
    String inputCommands = "use calendar --name TestCal\n" + "exit\n";
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IController controller = new CalendarController(mockManager);
    StringReader in = new StringReader(inputCommands);
    StringBuilder out = new StringBuilder();
    ICalendarView view = new InteractiveCalendarView(controller, in, out);
    view.input();
    String logOutput = log.toString();
    assertTrue(logOutput.contains("useCalendar(TestCal)"));
  }

  @Test
  public void testCopySingleEventCommand() {
    String inputCommands = "copy event Meeting on 2025-03-10T10:00 --target AnotherCal " +
        "to 2025-03-12T15:00\n"
        + "exit\n";
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IController controller = new CalendarController(mockManager);
    StringReader in = new StringReader(inputCommands);
    StringBuilder out = new StringBuilder();
    ICalendarView view = new InteractiveCalendarView(controller, in, out);
    view.input();
    String logOutput = log.toString();
    assertTrue(logOutput.contains("copyEvent(Meeting, 2025-03-10T10:00, AnotherCal, " +
        "2025-03-12T15:00)"));
  }

  @Test
  public void testEditCalendarNameCommand() {
    String inputCommands = "edit calendar --name OldCal --property name NewCal\n" + "exit\n";
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IController controller = new CalendarController(mockManager);
    StringReader in = new StringReader(inputCommands);
    StringBuilder out = new StringBuilder();
    ICalendarView view = new InteractiveCalendarView(controller, in, out);
    view.input();
    String logOutput = log.toString();
    assertTrue(logOutput.contains("editCalendar(OldCal, name, NewCal)"));
  }

  @Test
  public void testNoCommand() {
    String inputCommands = "\nexit\n";
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IController controller = new CalendarController(mockManager);
    StringReader in = new StringReader(inputCommands);
    StringBuilder out = new StringBuilder();
    ICalendarView view = new InteractiveCalendarView(controller, in, out);
    view.input();
    String logOutput = log.toString();
    assertTrue(logOutput.isEmpty());
  }

  /**
   * A simple mock for the CalendarManager that records method calls.
   */
  private static class MockCalendarManager implements ICalendarManager {

    private final StringBuilder log;

    /**
     * This constructor is used to initialize the String Builder object to log the messages
     * after executing the commands.
     *
     * @param log the message that will be logged after executing the command.
     */
    public MockCalendarManager(StringBuilder log) {
      this.log = log;
    }

    @Override
    public void createCalendar(String name, String timezone) {
      log.append(String.format("createCalendar(%s, %s)\n", name, timezone));
    }

    @Override
    public void editCalendar(String calendarName, String property, String newValue) {
      log.append(String.format("editCalendar(%s, %s, %s)\n", calendarName, property, newValue));
    }

    @Override
    public void useCalendar(String calendarName) {
      log.append(String.format("useCalendar(%s)\n", calendarName));
    }

    @Override
    public ICalendar getActiveCalendar() {
      log.append("getActiveCalendar()\n");
      return null;
    }

    @Override
    public String importCalendar(String fileName) {
      return "";
    }

    @Override
    public ZoneId getActiveCalendarTimezone() {
      return null;
    }

    @Override
    public void copyEvent(String eventName, LocalDateTime eventStart, String targetCal,
                          LocalDateTime targetStart) {
      log.append(String.format("copyEvent(%s, %s, %s, %s)\n", eventName, eventStart,
          targetCal, targetStart));
    }

    @Override
    public void copyEventsOn(String sourceDate, String targetCal, String targetDate) {
      log.append(String.format("copyEventsOn(%s, %s, %s)\n", sourceDate, targetCal, targetDate));
    }

    @Override
    public void copyEventsBetween(String startDate, String endDate, String targetCal,
                                  String targetStartDate) {
      log.append(String.format("copyEventsBetween(%s, %s, %s, %s)\n", startDate, endDate,
          targetCal, targetStartDate));
    }
  }
}
