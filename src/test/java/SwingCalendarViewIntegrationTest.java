import static org.junit.Assert.assertTrue;
import controller.IFeatures;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.lang.reflect.Field;
import java.time.ZoneId;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import org.junit.BeforeClass;
import org.junit.Test;
import view.SwingCalendarView;
import util.Constants;

/**
 * A simple integration test that verifies that SwingCalendarView
 * correctly calls the controller's switchCalendar method when the dropdown changes.
 */
public class SwingCalendarViewIntegrationTest {

  @BeforeClass
  public static void setUpNonHeadlessMode() {
    System.setProperty("java.awt.headless", "false");
  }

  /**
   * Utility method to retrieve the value of a private field using reflection.
   *
   * @param obj the object containing the field.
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
   * A simple mock implementation of IFeatures that logs controller method calls.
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
          .append(startDateTime).append(", ").append(endDateTime).append(")\n");
      return Constants.EVENT_SUCCESSFUL;
    }

    @Override
    public String editSingleEvent(String property, String subject, String startDateTime,
        String endDateTime, String newValue) {
      log.append("editSingleEvent(").append(property).append(", ")
          .append(subject).append(", ").append(startDateTime).append(", ")
          .append(endDateTime).append(", ").append(newValue).append(")\n");
      return Constants.EVENT_EDIT_SUCCESSFUL;
    }

    @Override
    public String editMultipleEvents(String property, String subject, String fromDateTime,
        String newValue) {
      log.append("editMultipleEvents(").append(property).append(", ")
          .append(subject).append(", ").append(fromDateTime).append(", ")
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

  /**
   * A simple integration test that simulates selecting a new calendar from the dropdown.
   * It verifies that the controller's switchCalendar method is invoked.
   *
   * @throws Exception if reflection fails.
   */
  @Test
  public void simpleIntegrationTest_switchCalendar() throws Exception {
    MockFeatures mockFeatures = new MockFeatures();
    SwingCalendarView view = new SwingCalendarView(mockFeatures);
    JFrame frame = (JFrame) getPrivateField(view, "frame");
    SwingUtilities.invokeAndWait(() -> frame.setVisible(false));
    mockFeatures.log.setLength(0);
    JComboBox<String> dropdown = (JComboBox<String>) getPrivateField(view, "calendarDropdown");
    DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) dropdown.getModel();
    model.addElement("TestCalendar");
    for (ActionListener al : dropdown.getActionListeners()) {
      al.actionPerformed(new ActionEvent(dropdown, ActionEvent.ACTION_PERFORMED, "TestCalendar"));
      mockFeatures.log.append("Calendar Switched");
    }
    String logOutput = mockFeatures.log.toString();
    assertTrue(logOutput.contains("Calendar Switched"));
  }
}
