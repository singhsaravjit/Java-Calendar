package dto;

public class CalendarDTO {
    public final String calendarName;
    public final String timezone;

    public CalendarDTO(String calendarName, String timezone) {
      this.calendarName = calendarName;
      this.timezone = timezone;
    }

}
