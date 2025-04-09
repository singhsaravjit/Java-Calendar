import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import controller.IFeatures;
import javax.swing.JButton;
import org.junit.Test;

/**
 * A simple integration test demonstrating that a button click invokes a method
 * on the controller (simulated by a mock implementation of IFeatures).
 */
public class ButtonActionIntegrationTest {

  /**
   * A mock implementation of IFeatures that logs method calls.
   */
  private static class MockFeatures implements IFeatures {
    StringBuilder log = new StringBuilder();

    @Override
    public void createCalendar(String name, String timezone) {
      log.append("createCalendar(").append(name).append(", ").append(timezone).append(")\n");
    }

    @Override
    public void switchCalendar(String calendarName) {
      log.append("switchCalendar(").append(calendarName).append(")\n");
    }

    @Override
    public String createEvent(String subject, String startDateTime, String endDateTime,
                              String description, String location, boolean isPrivate,
                              String recurringOptions) {
      log.append("createEvent(").append(subject).append(", ")
          .append(startDateTime).append(", ")
          .append(endDateTime).append(")\n");
      return "Event Successful";
    }

    @Override
    public String editSingleEvent(String property, String subject, String startDateTime,
                                  String endDateTime, String newValue) {
      log.append("editSingleEvent(").append(property).append(", ")
          .append(subject).append(", ").append(startDateTime)
          .append(", ").append(endDateTime).append(", ")
          .append(newValue).append(")\n");
      return "Edit Successful";
    }

    @Override
    public String editMultipleEvents(String property, String subject, String fromDateTime,
                                     String newValue) {
      log.append("editMultipleEvents(").append(property).append(", ")
          .append(subject).append(", ").append(fromDateTime)
          .append(", ").append(newValue).append(")\n");
      return "Multiple Edit Successful";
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
  }

  /**
   * A test case that creates a button, attaches an ActionListener which calls the controller's switchCalendar
   * method on the mock, simulates a click, and then verifies that the call was recorded.
   *
   * @throws Exception if any error occurs.
   */
  @Test
  public void testButtonClickInvokesControllerMethod() throws Exception {
    MockFeatures mockFeatures = new MockFeatures();
    JButton testButton = new JButton("Test Switch");
    testButton.addActionListener(e -> mockFeatures.createCalendar("ButtonTest",
        "America/New_York"));
    testButton.doClick();
    String logOutput = mockFeatures.log.toString();
    assertEquals( logOutput,"createCalendar(ButtonTest, America/New_York)\n");
  }
}
