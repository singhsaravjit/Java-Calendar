package controller;

import exporter.CSVExporter;
import exporter.IExporter;
import importer.CSVImporter;
import importer.IImporter;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import model.ICalendar;
import model.ICalendarManager;
import model.IEvent;
import model.SingleEvent;
import util.Constants;

/**
 * This abstract class is used to handle all the common calendar operations. It behaves as the super
 * class for both the GUI controller and the text-based controller.
 */
public abstract class AbstractCalendarController implements ICalendarController {

  protected final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm");

  protected final ICalendarManager calendarManager;
  private final IExporter exporter;
  private final IImporter importer;

  /**
   * Constructor that sets up the calendar manager.
   *
   * @param calendarManager the calendar manager to use for operations
   */
  public AbstractCalendarController(ICalendarManager calendarManager) {
    this.calendarManager = calendarManager;
    this.exporter = new CSVExporter();
    this.importer = new CSVImporter();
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
  public String printEventsOn(String startDateTime) {
    ICalendar active = calendarManager.getActiveCalendar();
    if (active == null) {
      return Constants.NO_ACTIVE_CALENDAR;
    }
    return active.printEventsOn(startDateTime);
  }

  @Override
  public String printEventsFrom(String startDateTime, String endDateTime) {
    ICalendar active = calendarManager.getActiveCalendar();
    if (active == null) {
      return Constants.NO_ACTIVE_CALENDAR;
    }
    return active.printEventsFrom(startDateTime, endDateTime);
  }

  @Override
  public String createEvent(String subject, String startDateTime, String endDateTime,
      String description, String location, boolean isPrivate, String weekDays, int occurrencesInInt,
      LocalDateTime recurrenceUntil, boolean isRecurring) {
    LocalDateTime start = parseDateTime(startDateTime);
    LocalDateTime end = parseDateTime(endDateTime);
    ICalendar active = calendarManager.getActiveCalendar();
    boolean result;
    if (active == null) {
      return Constants.NO_ACTIVE_CALENDAR;
    }
    try {
      if (isRecurring) {
        result = active.addRecurringEvent(subject, start, end, weekDays,
            occurrencesInInt, recurrenceUntil,
            description, location, isPrivate);
        return result ? Constants.EVENT_SUCCESSFUL : Constants.NO_ACTIVE_CALENDAR;
      } else {
        IEvent event = new SingleEvent(subject, start, end, description, location, isPrivate);
        result = active.addEvent(event, false);
        return result ? Constants.EVENT_SUCCESSFUL : Constants.NO_ACTIVE_CALENDAR;
      }
    } catch (Exception e) {
      return e.getMessage();
    }
  }

  @Override
  public String editSingleEvent(String property, String subject, String startDateTime,
      String endDateTime, String newValue) {
    boolean result = calendarManager.getActiveCalendar()
        .editSingleEvent(property, subject, startDateTime, endDateTime, newValue);
    return result ? Constants.EVENT_EDIT_SUCCESSFUL : Constants.EVENT_EDIT_UNSUCCESSFUL;
  }

  @Override
  public String editMultipleEvents(String property, String subject, String fromDateTime,
      String newValue) {
    ICalendar active = calendarManager.getActiveCalendar();
    if (active == null) {
      return Constants.NO_ACTIVE_CALENDAR;
    }
    boolean result;
    if (fromDateTime == null || fromDateTime.isEmpty()) {
      result = active.editEvents(property, subject, newValue);
      return result ? Constants.EVENT_EDIT_SUCCESSFUL : Constants.EVENT_EDIT_UNSUCCESSFUL;
    } else {
      result = active.editEventsFrom(property, subject, fromDateTime, newValue);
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
    ICalendar active = calendarManager.getActiveCalendar();
    if (active == null) {
      return Constants.NO_ACTIVE_CALENDAR;
    }
    return exporter.exportCalendar(active, filePath);
  }

  @Override
  public String importCalendar(String filePath) {
    ICalendar active = calendarManager.getActiveCalendar();
    if (active == null) {
      return Constants.NO_ACTIVE_CALENDAR;
    }
    return importer.importCalendar(active, filePath);
  }

  @Override
  public ZoneId getActiveCalendarTimezone() {
    return calendarManager.getActiveCalendarTimezone();
  }

  @Override
  public void copyEventsOn(String sourceCalendarDate, String targetCalendarName,
      String targetCalendarDate) {
    calendarManager.copyEventsOn(sourceCalendarDate, targetCalendarName, targetCalendarDate);
  }

  @Override
  public void copyEvent(String eventName, LocalDateTime sourceCalendarDateTime,
      String targetCalendarName, LocalDateTime targetCalendarDateTime) {
    calendarManager.copyEvent(eventName, sourceCalendarDateTime, targetCalendarName,
        targetCalendarDateTime);
  }

  @Override
  public void copyEventsBetween(String sourceCalendarStartDate, String sourceCalendarEndDate,
      String targetCalendarName, String targetCalendarDate) {
    calendarManager.copyEventsBetween(sourceCalendarStartDate, sourceCalendarEndDate,
        targetCalendarName, targetCalendarDate);
  }

  @Override
  public String isBusy(String dateTimeInString) {
    ICalendar active = calendarManager.getActiveCalendar();
    if (active == null) {
      return Constants.NO_ACTIVE_CALENDAR;
    }
    boolean busy = active.isBusy(dateTimeInString);
    return busy ? Constants.USER_BUSY : Constants.USER_AVAILABLE;
  }

  /**
   * This helper method is used to parse the dateTimeString from String to LocalDateTime.
   *
   * @param dateTimeStr represents the datetime in string format.
   * @return the datetime in LocalDateTime
   */
  private LocalDateTime parseDateTime(String dateTimeStr) {
    return LocalDateTime.parse(dateTimeStr, FORMAT);
  }

}
