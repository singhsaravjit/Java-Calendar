package dto;

/**
 * A simple data transfer object that holds information for editing a calendar.
 * It contains the current calendar name, the property to change, and the new value.
 */
public class EditCalendarDTO {

  public final String calendarName;
  public final String property;
  public final String newValue;

  /**
   * Constructs an EditCalendarDTO with the given calendar name, property, and new value.
   *
   * @param calendarName the current name of the calendar
   * @param property     the property to be changed
   * @param newValue     the new value for the property
   */
  public EditCalendarDTO(String calendarName, String property, String newValue) {
    this.calendarName = calendarName;
    this.property = property;
    this.newValue = newValue;
  }

}
