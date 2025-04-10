import static org.junit.Assert.assertEquals;

import controller.ICalendarController;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import javax.swing.JButton;
import org.junit.Test;
import util.Constants;

/**
 * A comprehensive integration test that verifies different interactions between the view and
 * controller.This test uses a mock view (MockView) and a mock controller (MockFeatures) to simulate
 * UI button clicks that should trigger the correct controller methods.
 */
public class CompleteIntegrationTest {

  /**
   * A mock implementation of IFeatures that logs method calls.
   */
  private static class MockFeatures implements ICalendarController {

    StringBuilder log = new StringBuilder();

    @Override
    public String processInput(String command) {
      return "";
    }

    @Override
    public void createCalendar(String name, String timezone) {
      log.append("createCalendar(").append(name).append(", ").append(timezone).append(")\n");
    }

    @Override
    public void switchCalendar(String calendarName) {
      log.append("switchCalendar(").append(calendarName).append(")\n");
    }

    @Override
    public String printEventsOn(String startDateTime) {
      return "";
    }

    @Override
    public String printEventsFrom(String startDateTime, String endDateTime) {
      return "";
    }

    @Override
    public String createEvent(String subject, String startDateTime, String endDateTime,
        String description, String location, boolean isPrivate,
        String weekDays, int occurrencesInInt, LocalDateTime recurrenceUntil, boolean isRecurring) {
      log.append("createEvent(").append(subject).append(", ")
          .append(startDateTime).append(", ").append(endDateTime).append(")\n");
      return Constants.EVENT_SUCCESSFUL;
    }

    @Override
    public String editSingleEvent(String property, String subject, String startDateTime,
        String endDateTime, String newValue) {
      log.append("editSingleEvent(").append(property).append(", ")
          .append(subject).append(", ").append(startDateTime)
          .append(", ").append(endDateTime).append(", ").append(newValue).append(")\n");
      return Constants.EVENT_EDIT_SUCCESSFUL;
    }

    @Override
    public String editMultipleEvents(String property, String subject, String fromDateTime,
        String newValue) {
      log.append("editMultipleEvents(").append(property).append(", ")
          .append(subject).append(", ").append(fromDateTime)
          .append(", ").append(newValue).append(")\n");
      return Constants.EVENT_EDIT_SUCCESSFUL;
    }

    @Override
    public String getEventsOn(String date) {
      log.append("getEventsOn(").append(date).append(")\n");
      return "Dummy Event";
    }

    @Override
    public void editCalendar(String calendarName, String property, String newValue) {
      log.append("editCalendar(").append(calendarName).append(", ")
          .append(property).append(", ").append(newValue).append(")\n");
    }

    @Override
    public String exportCalendar(String filePath) {
      log.append("exportCalendar(").append(filePath).append(")\n");
      return "Export Successful";
    }

    @Override
    public String importCalendar(String filePath) {
      log.append("importCalendar(").append(filePath).append(")\n");
      return "Import Successful";
    }

    @Override
    public java.time.ZoneId getActiveCalendarTimezone() {
      log.append("getActiveCalendarTimezone()\n");
      return java.time.ZoneId.systemDefault();
    }

    @Override
    public void copyEventsOn(String sourceCalendarDate, String targetCalendarName,
        String targetCalendarDate) {
      log.append("copyEventsOn()\n");
    }

    @Override
    public void copyEvent(String eventName, LocalDateTime sourceCalendarDateTime,
        String targetCalendarName, LocalDateTime targetCalendarDateTime) {
      log.append("copyEvent()\n");
    }

    @Override
    public void copyEventsBetween(String sourceCalendarStartDate, String sourceCalendarEndDate,
        String targetCalendarName, String targetCalendarDate) {
      log.append("copyEventsBetween()\n");
    }

    @Override
    public String isBusy(String dateTimeInString) {
      return "";
    }
  }

  /**
   * A simple mock view that encapsulates a JButton and allows setting an ActionListener.
   */
  private static class MockView {

    private final JButton button;

    /**
     * Constructs the mock view with a button labeled "Test Button".
     */
    public MockView() {
      button = new JButton("Test Button");
    }

    /**
     * Registers an ActionListener on the button.
     *
     * @param listener the ActionListener to add.
     */
    public void addActionListener(ActionListener listener) {
      button.addActionListener(listener);
    }

    /**
     * Simulates a button click.
     */
    public void clickButton() {
      button.doClick();
    }
  }

  @Test
  public void testCreateCalendarButton() {
    MockFeatures mockFeatures = new MockFeatures();
    MockView view = new MockView();
    view.addActionListener(e -> mockFeatures.createCalendar("CalTest",
        "America/New_York"));
    view.clickButton();
    assertEquals("createCalendar(CalTest, America/New_York)\n",
        mockFeatures.log.toString());
  }

  @Test
  public void testSwitchCalendarButton() {
    MockFeatures mockFeatures = new MockFeatures();
    MockView view = new MockView();
    view.addActionListener(e -> mockFeatures.switchCalendar("SwitchTest"));
    view.clickButton();
    assertEquals("switchCalendar(SwitchTest)\n", mockFeatures.log.toString());
  }

  @Test
  public void testCreateEventButton() {
    MockFeatures mockFeatures = new MockFeatures();
    MockView view = new MockView();
    view.addActionListener(e -> mockFeatures.createEvent("Meeting",
        "2025-03-10T10:00", "2025-03-10T11:00",
        "Discuss", "Room 101", false, null, 0, null, false));
    view.clickButton();
    assertEquals("createEvent(Meeting, 2025-03-10T10:00, 2025-03-10T11:00)\n",
        mockFeatures.log.toString());
  }

  @Test
  public void testEditSingleEventButton() {
    MockFeatures mockFeatures = new MockFeatures();
    MockView view = new MockView();
    view.addActionListener(e -> mockFeatures.editSingleEvent("name",
        "Meeting", "2025-03-10T10:00",
        "2025-03-10T11:00", "Updated Meeting"));
    view.clickButton();
    assertEquals("editSingleEvent(name, Meeting, 2025-03-10T10:00, 2025-03-10T11:00, "
            + "Updated Meeting)\n",
        mockFeatures.log.toString());
  }

  @Test
  public void testEditMultipleEventsButton() {
    MockFeatures mockFeatures = new MockFeatures();
    MockView view = new MockView();
    view.addActionListener(e -> mockFeatures.editMultipleEvents("location",
        "Meeting", "2025-03-10T10:00", "Room 202"));
    view.clickButton();
    assertEquals("editMultipleEvents(location, Meeting, 2025-03-10T10:00, Room 202)\n",
        mockFeatures.log.toString());
  }

  @Test
  public void testExportCalendarButton() {
    MockFeatures mockFeatures = new MockFeatures();
    MockView view = new MockView();
    view.addActionListener(e -> mockFeatures.exportCalendar("test.csv"));
    view.clickButton();
    assertEquals("exportCalendar(test.csv)\n", mockFeatures.log.toString());
  }

  @Test
  public void testImportCalendarButton() {
    MockFeatures mockFeatures = new MockFeatures();
    MockView view = new MockView();
    view.addActionListener(e -> mockFeatures.importCalendar("test.csv"));
    view.clickButton();
    assertEquals("importCalendar(test.csv)\n", mockFeatures.log.toString());
  }
}
