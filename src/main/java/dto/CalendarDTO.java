package dto;

/**
 * A simple data transfer object that holds calendar information.
 * It stores the calendar's name and its timezone.
 */
public class CalendarDTO {
  public final String calendarName;
  public final String timezone;

  /**
   * Constructs a CalendarDTO with the provided calendar name and timezone.
   *
   * @param calendarName the name of the calendar
   * @param timezone     the timezone of the calendar
   */
  public CalendarDTO(String calendarName, String timezone) {
    this.calendarName = calendarName;
    this.timezone = timezone;
  }

}
