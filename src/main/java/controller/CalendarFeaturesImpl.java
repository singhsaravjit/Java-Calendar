package controller;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import model.CalendarWithTimeZone;
import model.ICalendar;
import model.ICalendarManager;
import model.IEvent;
import model.SingleEvent;

import static controller.CommandParsingUtils.FORMAT;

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
      // Create a single event.
      IEvent event = new SingleEvent(subject, start, end, description, location, isPrivate);
      active.addEvent(event, false);
    } else {
      // Parse the recurringOptions string.
      // Expected formats:
      // "repeats MTW for 3 times" or "repeats MT until 2025-05-01T00:00"
      String[] tokens = recurringOptions.split(" ");
      if (tokens.length < 3) {
        throw new IllegalArgumentException("Invalid recurring options format.");
      }
      // tokens[0] should be "repeats"
      String days = tokens[1]; // e.g., "MTW"
      if (tokens[2].equalsIgnoreCase("for")) {
        // Format: repeats <days> for <count> times
        if (tokens.length < 5) {
          throw new IllegalArgumentException("Incomplete recurring options for count.");
        }
        try {
          int count = Integer.parseInt(tokens[3]);
          // Call addRecurringEvent using count; here we pass the original recurringOptions for reference.

          active.addRecurringEvent(subject, start, end, days, count, null, description, location, isPrivate);
        } catch (NumberFormatException e) {
          throw new IllegalArgumentException("Invalid count in recurring options.");
        }
      } else if (tokens[2].equalsIgnoreCase("until")) {
        // Format: repeats <days> until <untilDateTime>
        if (tokens.length < 4) {
          throw new IllegalArgumentException("Incomplete recurring options for until date.");
        }
        String untilDateTime = tokens[3];
        LocalDateTime untilTime=LocalDateTime.parse(untilDateTime, FORMAT);
        active.addRecurringEvent(subject, start, end, days, 0, untilTime, description, location, isPrivate);
      } else {
        throw new IllegalArgumentException("Recurring options must contain either 'for' or 'until'.");
      }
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

  @Override
  public String exportCalendar(String filePath) {
    // Create an ExportCommandHandler instance with your calendarManager.
    ExportCommandHandler exportHandler = new ExportCommandHandler(calendarManager);
    // Build a tokens array matching the expected format by ExportCommandHandler.
    String[] tokens = new String[] { "export", "cal", filePath };
    // Call the handler and return its result.
    return exportHandler.handleCommand(tokens);
  }

  @Override
  public String importCalendar(String filePath) {
    // Create an ImportCommandHandler instance with your calendarManager.
    ImportCommandHandler importHandler = new ImportCommandHandler(calendarManager);
    // Build a tokens array; note: if your filename contains spaces, the handler will concatenate them.
    String[] tokens = new String[] { "import", "cal", filePath };
    return importHandler.handleCommand(tokens);
  }

  @Override
  public ZoneId getActiveCalendarTimezone()
  {
    return calendarManager.getActiveCalendarTimezone();
  }

}
