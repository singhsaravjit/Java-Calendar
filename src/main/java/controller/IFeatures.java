package controller;

import java.time.ZoneId;

/**
 * IFeatures is an interface that defines the common calendar functions.
 * It lets us create and switch calendars, create and edit events, export and import calendars,
 * and get the active calendar's timezone.
 */
public interface IFeatures {

  /**
   * Creates a new calendar with a given name and timezone.
   *
   * @param name     the name to give the new calendar
   * @param timezone the timezone for the new calendar
   */
  void createCalendar(String name, String timezone);

  /**
   * Switches the active calendar to the one with the given name.
   *
   * @param calendarName the name of the calendar to switch to
   */
  void switchCalendar(String calendarName);

  /**
   * Creates a new event with the provided details.
   *
   * @param subject          the title or subject of the event
   * @param startDateTime    the start date and time of the event
   * @param endDateTime      the end date and time of the event
   * @param description      a short description of the event
   * @param location         the location where the event takes place
   * @param isPrivate        true if the event should be private; false if it is public
   * @param recurringOptions recurrence information
   * @return a message that indicates whether the event was created successfully
   */
  String createEvent(String subject, String startDateTime, String endDateTime,
                     String description, String location,
                     boolean isPrivate, String recurringOptions);

  /**
   * Edits a single event by changing one property.
   *
   * @param property      the property to update (for example, name or description)
   * @param subject       the subject of the event to update
   * @param startDateTime the start date and time of the event
   * @param endDateTime   the end date and time of the event
   * @param newValue      the new value for the property
   * @return a message that indicates whether the edit was successful
   */
  String editSingleEvent(String property, String subject, String startDateTime,
      String endDateTime, String newValue);

  /**
   * Edits multiple events by updating a property for all events matching the criteria.
   *
   * @param property     the property to update
   * @param subject      the event name to match for editing
   * @param fromDateTime the start date and time from which events should be edited
   * @param newValue     the new value for the property
   * @return a message that indicates whether the edit was successful
   */
  String editMultipleEvents(String property, String subject, String fromDateTime, String newValue);

  /**
   * Returns a list of events on a specific date.
   *
   * @param date the date for which to retrieve events
   * @return a string listing the events for the given date
   */
  String getEventsOn(String date);

  /**
   * Edits a calendar's property.
   *
   * @param calendarName the name of the calendar to edit
   * @param property     the property to change (for example, name or timezone)
   * @param newValue     the new value for the property
   */
  void editCalendar(String calendarName, String property, String newValue);

  /**
   * Exports the current calendar to a file.
   *
   * @param filePath the path to the file where the calendar will be saved
   * @return a message that indicates whether the export was successful
   */
  String exportCalendar(String filePath);

  /**
   * Imports a calendar from a file.
   *
   * @param filePath the path to the file to import
   * @return a message that indicates whether the import was successful
   */
  String importCalendar(String filePath);

  /**
   * Returns the timezone of the active calendar.
   *
   * @return the ZoneId representing the active calendar's timezone
   */
  ZoneId getActiveCalendarTimezone();
}
