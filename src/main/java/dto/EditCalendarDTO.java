package dto;

public class EditCalendarDTO {

  public final String calendarName;
  public final String property;
  public final String newValue;

  public EditCalendarDTO(String calendarName, String property, String newValue) {
    this.calendarName = calendarName;
    this.property = property;
    this.newValue = newValue;
  }

}
