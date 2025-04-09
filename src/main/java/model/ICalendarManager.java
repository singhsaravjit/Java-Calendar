package model;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * This interface managing multiple calendars and allows operations such as creating calendars,
 * editing their properties, switching to active calendar, and also make possible to copy events in
 * different calendars or within same calendar.
 */
public interface ICalendarManager {

  /**
   * This method is used to create a new calendar with the given name and timezone. The name of the
   * calendar should be unique.
   *
   * @param calendarName represents the name of the calendar that needs to be created.
   * @param timezone     the timezone at which the calendar needs to be created. ex:
   *                     America/New_York
   */
  void createCalendar(String calendarName, String timezone);

  /**
   * This method is used to edit the calendar properties such as name, timezone.
   *
   * @param calendarName the calendar name that needs to be edited.
   * @param property     the property of the calendar that needs to be edited.
   * @param newValue     the new value for that property.
   */
  void editCalendar(String calendarName, String property, String newValue);

  /**
   * This method is used to make a calendar as an active one, so it can be used to perform multiple
   * operation.
   *
   * @param calendarName represents the calendar name that we wish to use.
   */
  void useCalendar(String calendarName);

  /**
   * This method is used to copy a single event from the active calendar to another calendar, and
   * passing the new start time in the target calendar.
   *
   * @param eventName        represents the name of the event that needs to be copied.
   * @param eventStart       represent the start date of the event that needs to be copied.
   * @param targetCalendar   represents the calendar at which the events need to be copied.
   * @param targetEventStart represents the new start date/time in the target calendar.
   */
  void copyEvent(String eventName, LocalDateTime eventStart, String targetCalendar,
      LocalDateTime targetEventStart);

  /**
   * This method is used to copy all events from the active calendar that occur on a specific date
   * to another calendar, on a new date specified in the target calendar.
   *
   * @param dateInSourceCalendar represents the date of the events in source calendar.
   * @param targetCalendarName   represents the target calendar name.
   * @param dateInTargetCalendar represents the new start date/time in the target calendar.
   */
  void copyEventsOn(String dateInSourceCalendar, String targetCalendarName,
      String dateInTargetCalendar);

  /**
   * This method is used to copy all events from a start date to an end date from the active
   * calendar into another calendar, starting at a new date.
   *
   * @param startDateInSourceCalendar represents the start date in the active calendar.
   * @param endDateInSourceCalendar   represents the start date in the active calendar.
   * @param targetCalendarName        represents the target calendar name.
   * @param targetCalendarStartDate   represents the new start date/time in the target calendar.
   */
  void copyEventsBetween(String startDateInSourceCalendar, String endDateInSourceCalendar,
      String targetCalendarName, String targetCalendarStartDate);


  /**
   * This method is used to find the currently active calendar object, or null if none is selected.
   *
   * @return the active ICalendar instance, or null if no calendar is active
   */
  ICalendar getActiveCalendar();

  /**
   * This method is used to get the timezone of the active calendar.
   * @return the timezone of the active calendar.
   */
  ZoneId getActiveCalendarTimezone();

}
