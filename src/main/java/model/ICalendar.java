package model;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;

/**
 * The ICalendar interface defines the operations for a virtual calendar application. This interface
 * includes methods for adding events both single and recurring, editing events, exporting the
 * calendar to a CSV file, printing events, checking busy status, and updating events
 * Implementations of this interface are responsible for managing and manipulating calendar events.
 */
public interface ICalendar {

  /**
   * Adds an event to the calendar.
   *
   * @param event       the event to be added
   * @return true if the event was successfully added or false otherwise
   */
  boolean addEvent(IEvent event, boolean autoDecline);

  /**
   * Adds a recurring event to the calendar.
   *
   * @param eventName         the name or subject of the event
   * @param startDateTime     the start date and time of the first occurrence
   * @param endDateTime       the end date and time of the first occurrence
   * @param recurrenceDaysStr a string representing the days on which the event recurs
   * @param occurrences       the number of times the event should occur
   * @param recurrenceUntil   the date until which the event recurs
   * @param description       a description of the event
   * @param location          the location where the event takes place
   * @param isPrivate         whether the event is private
   * @return true if the recurring event was successfully added or false otherwise
   */
  boolean addRecurringEvent(String eventName, LocalDateTime startDateTime,
      LocalDateTime endDateTime, String recurrenceDaysStr, int occurrences,
      LocalDateTime recurrenceUntil, String description, String location, boolean isPrivate);

  /**
   * Edits a single event that matches the subject, start, and end time.
   *
   * @param property  the property to be edited
   * @param eventName the name of the event to be edited
   * @param startStr  the start datetime of the event in string format
   * @param endStr    the end datetime of the event in string format
   * @param newValue  the new value to update the property with
   * @return true if the event was successfully edited or false otherwise
   */
  boolean editSingleEvent(String property, String eventName, String startStr, String endStr,
      String newValue);

  /**
   * Edits all events with a specific name starting at a specific time.
   *
   * @param property  the property to be edited
   * @param eventName the name of the events to be edited
   * @param startStr  the start datetime of the events in string format
   * @param newValue  the new value to update the property with
   * @return true if the events were successfully edited or false otherwise
   */
  boolean editEventsFrom(String property, String eventName, String startStr, String newValue);

  /**
   * Edits all events with the given name (bulk update).
   *
   * @param property  the property to be edited
   * @param eventName the name of the events to be edited
   * @param newValue  the new value to update the property with
   * @return true if the events were successfully edited or false otherwise
   */
  boolean editEvents(String property, String eventName, String newValue);

  /**
   * Prints events on a given day.
   *
   * @param dateStr the date for which events should be printed
   * @return a String containing a formatted list of events on the specified date
   */
  String printEventsOn(String dateStr);

  /**
   * Prints events in a given interval.
   *
   * @param startStr the start date/time of the interval
   * @param endStr   the end date/time of the interval
   * @return a String containing a formatted list of events within the specified interval
   */
  String printEventsFrom(String startStr, String endStr);

  /**
   * Returns true if the user is busy at a specific datetime.
   *
   * @param dateTimeStr the date/time to check
   * @return true if there is an event scheduled at the specified time or false otherwise
   */
  boolean isBusy(String dateTimeStr);

  /**
   * Updates the given event by modifying the specified property with a new value.
   *
   * @param event    the event to update
   * @param property the property to be updated
   * @param newValue the new value for the property
   */
  void updateEvent(IEvent event, String property, String newValue);

  /**
   * Returns a single event by matching name and start time exactly, or null if not found.
   */
  IEvent findEventByNameAndStart(String eventName, LocalDateTime start);

  /**
   * Returns all events that occur on the given local date (start.toLocalDate()).
   */
  List<IEvent> getEventsInLocalDay(LocalDate localDate);

  /**
   * Returns all events whose start date is between start and end inclusive.
   */
  List<IEvent> getEventsInLocalDateRange(LocalDate start, LocalDate end);

  /**
   * Returns the list of events in the calendar.
   *
   * @return a List of IEvent objects
   */
  List<IEvent> getAllEvents();
}