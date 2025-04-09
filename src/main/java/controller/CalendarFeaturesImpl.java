package controller;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import model.ICalendar;
import model.ICalendarManager;
import model.IEvent;
import model.SingleEvent;
import util.Constants;


/**
 * This class implements the IFeatures interface.
 * It provides the main functions for managing calendars and events,
 * such as creating calendars, switching calendars, and creating or editing events.
 * All date and time strings are expected in the format.
 */
public class CalendarFeaturesImpl implements IFeatures {

  private final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm");

  private final ICalendarManager calendarManager;

  /**
   * Constructor that sets up the calendar manager.
   *
   * @param calendarManager the calendar manager to use for operations
   */
  public CalendarFeaturesImpl(ICalendarManager calendarManager) {
    this.calendarManager = calendarManager;
  }

  @Override
  public void createCalendar(String name, String timezone) {
    calendarManager.createCalendar(name, timezone);
  }

  @Override
  public void switchCalendar(String calendarName) {
    calendarManager.useCalendar(calendarName);
  }

  @Override
  public String createEvent(String subject, String startDateTime, String endDateTime, String description, String location, boolean isPrivate, String recurringOptions) {
    LocalDateTime start = LocalDateTime.parse(startDateTime, FORMAT);
    LocalDateTime end = LocalDateTime.parse(endDateTime, FORMAT);
    boolean result;
    ICalendar active = calendarManager.getActiveCalendar();
    if (recurringOptions == null || recurringOptions.isEmpty()) {
      IEvent event = new SingleEvent(subject, start, end, description, location, isPrivate);
      result = active.addEvent(event, false);
      return result ? Constants.EVENT_SUCCESSFUL : Constants.NO_ACTIVE_CALENDAR;
    } else {
      String[] tokens = recurringOptions.split(" ");
      if (tokens.length < 3) {
        throw new IllegalArgumentException("Invalid recurring options format.");
      }
      String days = tokens[1];
      if (tokens[2].equalsIgnoreCase("for")) {
        if (tokens.length < 5) {
          throw new IllegalArgumentException("Incomplete recurring options for count.");
        }
        try {
          int count = Integer.parseInt(tokens[3]);
          result = active.addRecurringEvent(subject, start, end, days, count, null, description, location, isPrivate);
          return result ? Constants.EVENT_SUCCESSFUL : Constants.NO_ACTIVE_CALENDAR;
        } catch (NumberFormatException e) {
          throw new IllegalArgumentException("Invalid count in recurring options.");
        }
      } else if (tokens[2].equalsIgnoreCase("until")) {
        if (tokens.length < 4) {
          throw new IllegalArgumentException("Incomplete recurring options for until date.");
        }
        String untilDateTime = tokens[3];
        LocalDateTime untilTime = LocalDateTime.parse(untilDateTime, FORMAT);
        result = active.addRecurringEvent(subject, start, end, days, 0, untilTime, description, location, isPrivate);
        return result ? Constants.EVENT_SUCCESSFUL : Constants.NO_ACTIVE_CALENDAR;
      } else {
        throw new IllegalArgumentException("Recurring options must contain either 'for' or 'until'.");
      }
    }
  }


  @Override
  public String editSingleEvent(String property, String subject, String startDateTime, String endDateTime, String newValue) {
    boolean result = calendarManager.getActiveCalendar().editSingleEvent(property, subject, startDateTime, endDateTime, newValue);
    return result ? Constants.EVENT_EDIT_SUCCESSFUL : Constants.EVENT_EDIT_UNSUCCESSFUL;
  }

  @Override
  public String editMultipleEvents(String property, String subject, String fromDateTime, String newValue) {
    boolean result;
    if (fromDateTime == null || fromDateTime.isEmpty()) {
      result = calendarManager.getActiveCalendar().editEvents(property, subject, newValue);
      return result ? Constants.EVENT_EDIT_SUCCESSFUL : Constants.EVENT_EDIT_UNSUCCESSFUL;
    } else {
      result = calendarManager.getActiveCalendar().editEventsFrom(property, subject, fromDateTime, newValue);
      return result ? Constants.EVENT_EDIT_SUCCESSFUL : Constants.EVENT_EDIT_UNSUCCESSFUL;
    }
  }

  @Override
  public String getEventsOn(String date) {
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
    String[] tokens = new String[]{"export", "cal", filePath};
    // Call the handler and return its result.
    return exportHandler.handleCommand(tokens);
  }

  @Override
  public String importCalendar(String filePath) {
    // Create an ImportCommandHandler instance with your calendarManager.
    ImportCommandHandler importHandler = new ImportCommandHandler(calendarManager);
    // Build a tokens array; note: if your filename contains spaces, the handler will concatenate them.
    String[] tokens = new String[]{"import", "cal", filePath};
    return importHandler.handleCommand(tokens);
  }

  @Override
  public ZoneId getActiveCalendarTimezone() {
    return calendarManager.getActiveCalendarTimezone();
  }

}
