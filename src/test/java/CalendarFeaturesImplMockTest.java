import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

import controller.CalendarFeaturesImpl;
import controller.IFeatures;
import model.ICalendar;
import model.ICalendarManager;
import model.IEvent;
import util.Constants;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

/**
 * Mock-based tests for the CalendarFeaturesImpl class.
 * This class tests the main calendar operations such as creating and switching calendars,
 * creating single and recurring events, editing events, exporting/importing calendars,
 * and retrieving the active calendar timezone. The tests use a mock ICalendarManager and
 * a dummy ICalendar to log method calls.
 */
public class CalendarFeaturesImplMockTest {

  // DateTime formatter for this test.
  private final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm");

  @Test
  public void testCreateCalendar() {
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IFeatures features = new CalendarFeaturesImpl(mockManager);
    features.createCalendar("MyCal", "Asia/Kolkata");
    String logOutput = log.toString();
    assertTrue(logOutput.contains("createCalendar(MyCal, Asia/Kolkata)"));
  }

  @Test
  public void testSwitchCalendar() {
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IFeatures features = new CalendarFeaturesImpl(mockManager);
    features.switchCalendar("TestCal");
    String logOutput = log.toString();
    assertTrue(logOutput.contains("useCalendar(TestCal)"));
  }

  @Test
  public void testCreateEventSingle() {
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IFeatures features = new CalendarFeaturesImpl(mockManager);
    String result = features.createEvent("Meeting", "2025-03-10T10:00",
        "2025-03-10T11:00",
        "Project discussion", "Room 101", false, "");
    String logOutput = log.toString();
    assertTrue(logOutput.contains("addEvent(Meeting, 2025-03-10T10:00, 2025-03-10T11:00)"));
    assertTrue(result.equals(Constants.EVENT_SUCCESSFUL));
  }

  @Test
  public void testCreateEventRecurringFor() {
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IFeatures features = new CalendarFeaturesImpl(mockManager);
    String recurringOptions = "repeats MTW for 3 times";
    String result = features.createEvent("Standup", "2025-03-11T09:00",
        "2025-03-11T09:15",
        "Daily standup", "Office", false, recurringOptions);
    String logOutput = log.toString();
    assertTrue(logOutput.contains("addRecurringEvent(Standup, 2025-03-11T09:00, " +
        "2025-03-11T09:15, MTW, 3"));
    assertTrue(result.equals(Constants.EVENT_SUCCESSFUL));
  }

  @Test
  public void testCreateEventRecurringUntil() {
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IFeatures features = new CalendarFeaturesImpl(mockManager);
    String recurringOptions = "repeats F until 2025-03-20T00:00";
    String result = features.createEvent("Workshop", "2025-03-12T14:00",
        "2025-03-12T16:00",
        "Java Workshop", "Lab", false, recurringOptions);
    String logOutput = log.toString();
    assertTrue(logOutput.contains("addRecurringEvent(Workshop, 2025-03-12T14:00, " +
        "2025-03-12T16:00, F, 0, 2025-03-20T00:00"));
    assertTrue(result.equals(Constants.EVENT_SUCCESSFUL));
  }

  @Test
  public void testEditSingleEvent() {
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IFeatures features = new CalendarFeaturesImpl(mockManager);
    String result = features.editSingleEvent("name", "Meeting",
        "2025-03-10T10:00", "2025-03-10T11:00", "Standup");
    String logOutput = log.toString();
    assertTrue(logOutput.contains("editSingleEvent(name, Meeting, 2025-03-10T10:00, " +
        "2025-03-10T11:00, Standup)"));
    assertTrue(result.equals(Constants.EVENT_EDIT_SUCCESSFUL));
  }

  @Test
  public void testEditMultipleEvents_NoFrom() {
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IFeatures features = new CalendarFeaturesImpl(mockManager);
    String result = features.editMultipleEvents("description", "Meeting",
        "", "Updated description");
    String logOutput = log.toString();
    assertTrue(logOutput.contains("editEvents(description, Meeting, Updated description)"));
    assertTrue(result.equals(Constants.EVENT_EDIT_SUCCESSFUL));
  }

  @Test
  public void testEditMultipleEvents_WithFrom() {
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IFeatures features = new CalendarFeaturesImpl(mockManager);
    String result = features.editMultipleEvents("location", "Meeting",
        "2025-03-10T10:00", "New Room");
    String logOutput = log.toString();
    assertTrue(logOutput.contains("editEventsFrom(location, Meeting, 2025-03-10T10:00, New Room)"));
    assertTrue(result.equals(Constants.EVENT_EDIT_SUCCESSFUL));
  }

  @Test
  public void testGetEventsOn() {
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IFeatures features = new CalendarFeaturesImpl(mockManager);
    String events = features.getEventsOn("2025-03-10");
    String logOutput = log.toString();
    assertTrue(logOutput.contains("printEventsOn(2025-03-10)"));
    assertTrue(events.equals("Dummy Event"));
  }

  @Test
  public void testEditCalendar() {
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IFeatures features = new CalendarFeaturesImpl(mockManager);
    features.editCalendar("OldCal", "timezone", "America/New_York");
    String logOutput = log.toString();
    assertTrue(logOutput.contains("editCalendar(OldCal, timezone, America/New_York)"));
  }

  @Test
  public void testExportCalendar() {
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IFeatures features = new CalendarFeaturesImpl(mockManager);
    String result = features.exportCalendar("exportFile.csv");
    String logOutput = log.toString();
    assertTrue(logOutput.contains("getAllEvents()"));
    assertTrue(result.contains("exportFile.csv"));
  }

  @Test
  public void testImportCalendar() {
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IFeatures features = new CalendarFeaturesImpl(mockManager);
    String result = features.importCalendar("importFile.csv");
    assertEquals(result,"Error reading file: importFile.csv (The system cannot find the file specified)");
  }

  @Test
  public void testGetActiveCalendarTimezone() {
    StringBuilder log = new StringBuilder();
    ICalendarManager mockManager = new MockCalendarManager(log);
    IFeatures features = new CalendarFeaturesImpl(mockManager);
    ZoneId zone = features.getActiveCalendarTimezone();
    assertEquals(ZoneId.systemDefault(), zone);
  }

  /**
   * A simple mock for the CalendarManager that records method calls.
   * It returns a dummy active calendar and logs operations.
   */
  private static class MockCalendarManager implements ICalendarManager {

    private final StringBuilder log;
    private final ICalendar dummyCalendar;

    /**
     * Constructs the mock CalendarManager.
     *
     * @param log the StringBuilder that records log messages.
     */
    public MockCalendarManager(StringBuilder log) {
      this.log = log;
      this.dummyCalendar = new DummyCalendar(log);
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
      return dummyCalendar;
    }


    @Override
    public ZoneId getActiveCalendarTimezone() {
      log.append("getActiveCalendarTimezone()\n");
      return ZoneId.systemDefault();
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

  /**
   * A simple dummy implementation of ICalendar that logs event operations.
   */
  private static class DummyCalendar implements ICalendar {

    private final StringBuilder log;

    /**
     * Constructs the dummy calendar.
     *
     * @param log the StringBuilder to log messages.
     */
    public DummyCalendar(StringBuilder log) {
      this.log = log;
    }

    @Override
    public boolean addEvent(IEvent event, boolean autoDecline) {
      log.append(String.format("addEvent(%s, %s, %s)\n",
          event.getSubject(),
          event.getStart().toString(),
          event.getEnd().toString()));
      return true;
    }

    @Override
    public boolean addRecurringEvent(String eventName, LocalDateTime startDateTime,
                                     LocalDateTime endDateTime, String recurrenceDaysStr,
                                     int occurrences,
                                     LocalDateTime recurrenceUntil, String description,
                                     String location,
                                     boolean isPrivate) {
      log.append(String.format("addRecurringEvent(%s, %s, %s, %s, %d, %s, %s, %s, %b)\n",
          eventName,
          startDateTime.toString(),
          endDateTime.toString(),
          recurrenceDaysStr,
          occurrences,
          recurrenceUntil == null ? "null" : recurrenceUntil.toString(),
          description,
          location,
          isPrivate));
      return true;
    }

    @Override
    public boolean editSingleEvent(String property, String eventName, String startStr,
                                   String endStr, String newValue) {
      log.append(String.format("editSingleEvent(%s, %s, %s, %s, %s)\n",
          property, eventName, startStr, endStr, newValue));
      return true;
    }

    @Override
    public boolean editEventsFrom(String property, String eventName, String startStr,
                                  String newValue) {
      log.append(String.format("editEventsFrom(%s, %s, %s, %s)\n",
          property, eventName, startStr, newValue));
      return true;
    }

    @Override
    public boolean editEvents(String property, String eventName, String newValue) {
      log.append(String.format("editEvents(%s, %s, %s)\n",
          property, eventName, newValue));
      return true;
    }

    @Override
    public String printEventsOn(String dateStr) {
      log.append(String.format("printEventsOn(%s)\n", dateStr));
      return "Dummy Event";
    }

    @Override
    public String printEventsFrom(String startStr, String endStr) {
      log.append(String.format("printEventsFrom(%s, %s)\n", startStr, endStr));
      return "";
    }

    @Override
    public boolean isBusy(String dateTimeStr) {
      log.append(String.format("isBusy(%s)\n", dateTimeStr));
      return false;
    }

    @Override
    public void updateEvent(IEvent event, String property, String newValue) {
      log.append(String.format("updateEvent(%s, %s, %s)\n",
          event.getSubject(), property, newValue));
    }

    @Override
    public IEvent findEventByNameAndStart(String eventName, LocalDateTime start) {
      log.append(String.format("findEventByNameAndStart(%s, %s)\n",
          eventName, start.toString()));
      return null;
    }

    @Override
    public List<IEvent> getEventsInLocalDay(LocalDate localDate) {
      log.append(String.format("getEventsInLocalDay(%s)\n", localDate.toString()));
      return new ArrayList<>();
    }

    @Override
    public List<IEvent> getEventsInLocalDateRange(LocalDate start, LocalDate end) {
      log.append(String.format("getEventsInLocalDateRange(%s, %s)\n",
          start.toString(), end.toString()));
      return new ArrayList<>();
    }

    @Override
    public List<IEvent> getAllEvents() {
      log.append("getAllEvents()\n");
      return new ArrayList<>();
    }
  }
}
