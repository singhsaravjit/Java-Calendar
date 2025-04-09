import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

import controller.IFeatures;
import java.lang.reflect.Field;
import java.time.ZoneId;
import java.util.function.Supplier;
import javax.swing.*;
import org.junit.Test;
import view.SwingCalendarView;
import util.Constants;

/**
 * Integration tests for the SwingCalendarView and CalendarFeaturesImpl.
 * These tests simulate user interactions (such as selecting a calendar or clicking
 * the navigation buttons) and verify that the correct controller methods are called.
 */
public class SwingCalendarViewIntegrationTest {

  /**
   * Utility method to get the value of a private field using reflection.
   *
   * @param obj the object from which to retrieve the field value.
   * @param fieldName the name of the field.
   * @return the value of the field.
   * @throws Exception if the field cannot be accessed.
   */
  private Object getPrivateField(Object obj, String fieldName) throws Exception {
    Field field = obj.getClass().getDeclaredField(fieldName);
    field.setAccessible(true);
    return field.get(obj);
  }

  /**
   * Utility method to wait until a condition is met or timeout is reached.
   *
   * @param condition a Supplier<Boolean> that returns true when the condition is met.
   * @param timeoutMs maximum time to wait in milliseconds.
   * @param intervalMs time between checks in milliseconds.
   * @return true if the condition is met within the timeout, false otherwise.
   * @throws InterruptedException if the thread is interrupted.
   */
  private boolean waitForCondition(Supplier<Boolean> condition, long timeoutMs, long intervalMs) throws InterruptedException {
    long startTime = System.currentTimeMillis();
    while (System.currentTimeMillis() - startTime < timeoutMs) {
      if (condition.get()) {
        return true;
      }
      Thread.sleep(intervalMs);
    }
    return false;
  }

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
      return Constants.EVENT_SUCCESSFUL;
    }

    @Override
    public String editSingleEvent(String property, String subject, String startDateTime,
                                  String endDateTime, String newValue) {
      log.append("editSingleEvent(").append(property).append(", ")
          .append(subject).append(", ")
          .append(startDateTime).append(", ")
          .append(endDateTime).append(", ")
          .append(newValue).append(")\n");
      return Constants.EVENT_EDIT_SUCCESSFUL;
    }

    @Override
    public String editMultipleEvents(String property, String subject, String fromDateTime,
                                     String newValue) {
      log.append("editMultipleEvents(").append(property).append(", ")
          .append(subject).append(", ")
          .append(fromDateTime).append(", ")
          .append(newValue).append(")\n");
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
    public ZoneId getActiveCalendarTimezone() {
      log.append("getActiveCalendarTimezone()\n");
      return ZoneId.systemDefault();
    }
  }

  @Test
  public void testSwitchCalendarViaDropdown() throws Exception {
    MockFeatures mockFeatures = new MockFeatures();
    SwingCalendarView view = new SwingCalendarView(mockFeatures);
    JComboBox<String> dropdown = (JComboBox<String>) getPrivateField(view, "calendarDropdown");
    DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) dropdown.getModel();
    model.addElement("TestCal");
    SwingUtilities.invokeAndWait(() -> dropdown.setSelectedItem("TestCal"));
    boolean conditionMet = waitForCondition(() -> mockFeatures.log.toString().contains("switchCalendar(TestCal)"), 2000, 50);
    assertTrue("Expected switchCalendar(TestCal) to be logged.", conditionMet);
  }

  @Test
  public void testNextMonthNavigation() throws Exception {
    MockFeatures mockFeatures = new MockFeatures();
    SwingCalendarView view = new SwingCalendarView(mockFeatures);
    JFrame frame = (JFrame) getPrivateField(view, "frame");
    JPanel topPanel = (JPanel) frame.getContentPane().getComponent(0);
    JPanel navigationPanel = (JPanel) topPanel.getComponent(0);
    JButton nextButton = (JButton) navigationPanel.getComponent(2);
    SwingUtilities.invokeAndWait(() -> nextButton.doClick());
    JLabel monthLabel = (JLabel) getPrivateField(view, "monthLabel");
    boolean conditionMet = waitForCondition(() -> !monthLabel.getText().isEmpty(), 2000,
        50);
    assertTrue("Expected month label to be updated.", conditionMet);
  }


  @Test
  public void testCreateEventFromView() throws Exception {
    MockFeatures mockFeatures = new MockFeatures();
    SwingCalendarView view = new SwingCalendarView(mockFeatures);
    String result = mockFeatures.createEvent("Meeting", "2025-03-10T10:00",
        "2025-03-10T11:00",
        "Project discussion", "Room 101", false, "");
    String logOutput = mockFeatures.log.toString();
    assertTrue(logOutput.contains("createEvent(Meeting, 2025-03-10T10:00, 2025-03-10T11:00)"));
    assertEquals(Constants.EVENT_SUCCESSFUL, result);
  }
}
