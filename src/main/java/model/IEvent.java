package model;

import java.time.LocalDateTime;

/**
 * The IEvent interface represents a calendar event with basic properties and operations.
 * Implementations of this interface provide methods to access and modify event details such as the
 * subject, start and end times, description, location, and privacy status. Additionally,
 * implementations can check for conflicts with other events and export event details in CSV
 * format.
 */
public interface IEvent {

  /**
   * Retrieves the subject of the event.
   *
   * @return String representing the subject of the event
   */
  String getSubject();

  /**
   * Sets the subject of the event.
   *
   * @param subject the subject to be set for the event
   */
  void setSubject(String subject);

  /**
   * Retrieves the start date and time of the event.
   *
   * @return a LocalDateTime representing when the event starts
   */
  LocalDateTime getStart();

  /**
   * Sets the start date and time of the event.
   *
   * @param start the start date and time to be set for the event
   */
  void setStart(LocalDateTime start);

  /**
   * Retrieves the end date and time of the event.
   *
   * @return a LocalDateTime representing when the event ends
   */
  LocalDateTime getEnd();

  /**
   * Sets the end date and time of the event.
   *
   * @param end the end date and time to be set for the event
   */
  void setEnd(LocalDateTime end);

  /**
   * Sets the description of the event.
   *
   * @param description the description to be set for the event
   */
  void setDescription(String description);

  /**
   * This method is used to get the description of the event.
   *
   * @return the description of an event.
   */
  String getDescription();

  /**
   * This method is used to get the location of the event.
   *
   * @return the location of an event.
   */
  String getLocation();

  /**
   * This method is used to identify if the event is private or public.
   *
   * @return true if the event is private else false.
   */
  Boolean getPrivate();

  /**
   * Sets the location of the event.
   *
   * @param location the location to be set for the event
   */
  void setLocation(String location);

  /**
   * Sets the privacy status of the event.
   *
   * @param isPrivate true to mark the event as private or false otherwise
   */
  void setPrivate(boolean isPrivate);

  /**
   * Returns true if this event conflicts with the 'other' event.
   */
  boolean conflictWith(IEvent other);

  /**
   * Exports this event to CSV format (line).
   */
  String toCSV();

}