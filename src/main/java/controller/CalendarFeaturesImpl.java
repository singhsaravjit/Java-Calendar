package controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import model.ICalendar;
import model.ICalendarManager;
import model.IEvent;
import model.SingleEvent;

public class CalendarFeaturesImpl implements Features {

  private final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm");

  private final ICalendarManager calendarManager;

  public CalendarFeaturesImpl(ICalendarManager calendarManager) {
    this.calendarManager = calendarManager;
  }

  @Override
  public void createCalendar(String name, String timezone) {
    // Directly call the model‐level API (assumed to be provided in the CalendarManager)
    calendarManager.createCalendar(name, timezone);
  }

  @Override
  public void switchCalendar(String calendarName) {
    calendarManager.useCalendar(calendarName);
  }

  @Override
  public void createEvent(String subject, String startDateTime, String endDateTime,
      String description, String location,
      boolean isPrivate, String recurringOptions) {
    LocalDateTime start = LocalDateTime.parse(startDateTime, FORMAT);
    LocalDateTime end = LocalDateTime.parse(endDateTime, FORMAT);
    ICalendar active = calendarManager.getActiveCalendar();
    if (recurringOptions == null || recurringOptions.isEmpty()) {
      // Create a single event
      IEvent event = new SingleEvent(subject, start, end, description, location, isPrivate);
      active.addEvent(event, false);
    } else {
      // Create a recurring event. (For simplicity, we pass recurringOptions directly.
      // In a real system you would parse and validate these parameters.)
      // For example, assume recurringOptions is a string like "repeats MTW for 3 times" or "repeats MT until 2025-05-01T00:00"
      active.addRecurringEvent(subject, start, end, recurringOptions, 0, null, description, location, isPrivate);
    }
  }

  @Override
  public void editSingleEvent(String property, String subject, String startDateTime, String endDateTime, String newValue) {
    // Here we parse the date strings into LocalDateTime and call the model’s editSingleEvent method.
    LocalDateTime start = LocalDateTime.parse(startDateTime, FORMAT);
    LocalDateTime end = LocalDateTime.parse(endDateTime, FORMAT);
    // Assuming the model method can take string representations; otherwise pass the parsed values.
    calendarManager.getActiveCalendar().editSingleEvent(property, subject, startDateTime, endDateTime, newValue);
  }

  @Override
  public void editMultipleEvents(String property, String subject, String fromDateTime, String newValue) {
    if (fromDateTime == null || fromDateTime.isEmpty()) {
      calendarManager.getActiveCalendar().editEvents(property, subject, newValue);
    } else {
      calendarManager.getActiveCalendar().editEventsFrom(property, subject, fromDateTime, newValue);
    }
  }

  @Override
  public String getEventsOn(String date) {
    // Assuming the date is in yyyy-MM-dd format.
    return calendarManager.getActiveCalendar().printEventsOn(date);
  }

  @Override
  public void editCalendar(String calendarName, String property, String newValue) {
    calendarManager.editCalendar(calendarName, property, newValue);
  }


}
