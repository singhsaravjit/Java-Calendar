package controller;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * An interface for a controller that processes user commands. This interface defines the contract
 * for handling user input commands in the application. Implementations of this interface are
 * expected to parse and process input strings and produce corresponding output responses.
 */
public interface ICalendarController {

  /**
   * Processes the given user command and returns a result. This method takes a command string,
   * processes it according to the application logic, and returns a response string. The response
   * can be a confirmation, an error message, or any other appropriate output based on the command.
   *
   * @param command the user input command to process
   * @return String representing the result of processing the command
   */
  String processInput(String command);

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
   * This method is used to print the events on a specific date.
   *
   * @param startDateTime represents the start datetime on which we need to print the event.
   * @return all the events on that day in String format.
   */
  String printEventsOn(String startDateTime);

  /**
   * This method is used to print the events from a specific interval.
   *
   * @param startDateTime represents the start datetime from which we need to print the event.
   * @param endDateTime   represents the end datetime to which we need to print the event.
   * @return all the events between that interval in String format.
   */
  String printEventsFrom(String startDateTime, String endDateTime);

  /**
   * Creates a new event with the provided details.
   *
   * @param subject          the title or subject of the event.
   * @param startDateTime    the start date and time of the event.
   * @param endDateTime      the end date and time of the event.
   * @param description      a short description of the event.
   * @param location         the location where the event takes place.
   * @param isPrivate        true if the event should be private; false if it is public.
   * @param weekDays         represents the weekdays on which the recurring events need to be
   *                         created.
   * @param occurrencesInInt represents the value of how many times a specific event needs to be
   *                         created.
   * @param recurrenceUntil  represents the date till which the events need to created in recurring
   *                         way.
   * @param isRecurring      represents the flag which will be true for recurring events otherwise
   *                         false.
   * @return a message that indicates whether the event was created successfully
   */
  String createEvent(String subject, String startDateTime, String endDateTime,
      String description, String location,
      boolean isPrivate, String weekDays, int occurrencesInInt,
      LocalDateTime recurrenceUntil, boolean isRecurring);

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

  /**
   * This method is used to copy the events on a specific date from one calendar to another
   * calendar.
   *
   * @param sourceCalendarDate represents the date on which the events need to be copied from source
   *                           calendar.
   * @param targetCalendarName represents the target calendar name to which events needs to be
   *                           copied.
   * @param targetCalendarDate represents the target calendar date for the events to be copied.
   */
  void copyEventsOn(String sourceCalendarDate, String targetCalendarName,
      String targetCalendarDate);

  /**
   * This method is used to copy a specific event from one calendar to another calendar.
   *
   * @param eventName              represents the event name need to be copied.
   * @param sourceCalendarDateTime represents the date on which the events need to be copied from
   *                               source calendar.
   * @param targetCalendarName     represents the target calendar name to which events needs to be
   *                               copied.
   * @param targetCalendarDateTime represents the target calendar date for the events to be copied.
   */
  void copyEvent(String eventName, LocalDateTime sourceCalendarDateTime, String targetCalendarName,
      LocalDateTime targetCalendarDateTime);

  /**
   * This method is used to copy the events for a specific interval from one calendar to another
   * calendar.
   *
   * @param sourceCalendarStartDate represents the date from which the events need to be copied from
   *                                source calendar.
   * @param sourceCalendarEndDate   represents the date to which the events need to be copied from
   *                                source calendar.
   * @param targetCalendarName      represents the target calendar name to which events needs to be
   *                                copied.
   * @param targetCalendarDate      represents the target calendar date for the events to be
   *                                copied.
   */
  void copyEventsBetween(String sourceCalendarStartDate, String sourceCalendarEndDate,
      String targetCalendarName, String targetCalendarDate);

  /**
   * This method is used to check if the user is busy on a specific date or not.
   *
   * @param dateTimeInString represents the datetime in string on which user status needs to be
   *                         checked.
   * @return the status of the user on a specific date.
   */
  String isBusy(String dateTimeInString);
}