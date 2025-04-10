package dto;

import java.time.LocalDateTime;

/**
 * A simple data transfer object that holds details for creating an event. This includes the event
 * name, start and end times, description, location, whether the event is private, and any recurring
 * options.
 */
public class CreateEventDTO {

  public final String eventName;
  public final String startDateTime;
  public final String endDateTime;
  public final String description;
  public final String location;
  public final boolean isPrivate;
  public final String weekDays;
  public final int occurrencesInInt;
  public final LocalDateTime recurrenceUntil;
  public final boolean isRecurring;

  /**
   * Constructs a CreateEventDTO with all required event details.
   *
   * @param eventName        the name of the event
   * @param startDateTime    the start date and time of the event
   * @param endDateTime      the end date and time of the event
   * @param description      a description of the event
   * @param location         the location of the event
   * @param isPrivate        true if the event is private; false otherwise
   * @param weekDays         represents the weekdays on which the recurring events need to be
   *                         created.
   * @param occurrencesInInt represents the value of how many times a specific event needs to be
   *                         created.
   * @param recurrenceUntil  represents the date till which the events need to created in recurring
   *                         way.
   * @param isRecurring      represents the flag which will be true for recurring events otherwise
   *                         false.
   */
  public CreateEventDTO(String eventName, String startDateTime, String endDateTime,
      String description, String location, boolean isPrivate,
      String weekDays, int occurrencesInInt, LocalDateTime recurrenceUntil,
      boolean isRecurring) {
    this.eventName = eventName;
    this.startDateTime = startDateTime;
    this.endDateTime = endDateTime;
    this.description = description;
    this.location = location;
    this.isPrivate = isPrivate;
    this.weekDays = weekDays;
    this.occurrencesInInt = occurrencesInInt;
    this.recurrenceUntil = recurrenceUntil;
    this.isRecurring = isRecurring;
  }
}
