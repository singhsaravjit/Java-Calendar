package controller;

import java.time.ZoneId;

public interface Features {

  void createCalendar(String name, String timezone);
  void switchCalendar(String calendarName);
  String createEvent(String subject, String startDateTime, String endDateTime,
      String description, String location,
      boolean isPrivate, String recurringOptions);
  String editSingleEvent(String property, String subject, String startDateTime, String endDateTime, String newValue);
  String editMultipleEvents(String property, String subject, String fromDateTime, String newValue);
  String getEventsOn(String date);
  void editCalendar(String calendarName, String property, String newValue);
  String exportCalendar(String filePath);
  String importCalendar(String filePath);
  ZoneId getActiveCalendarTimezone();
}
