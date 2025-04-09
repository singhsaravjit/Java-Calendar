package dto;

/**
 * A simple data transfer object that holds details for creating an event.
 * This includes the event name, start and end times, description, location,
 * whether the event is private, and any recurring options.
 */
public class CreateEventDTO {

  public final String eventName;
  public final String startDateTime;
  public final String endDateTime;
  public final String description;
  public final String location;
  public final boolean isPrivate;
  public final String recurringOptions;

  /**
   * Constructs a CreateEventDTO with all required event details.
   *
   * @param eventName        the name of the event
   * @param startDateTime    the start date and time of the event
   * @param endDateTime      the end date and time of the event
   * @param description      a description of the event
   * @param location         the location of the event
   * @param isPrivate        true if the event is private; false otherwise
   * @param recurringOptions the recurring options for the event
   */
  public CreateEventDTO(String eventName, String startDateTime, String endDateTime,
                        String description, String location, boolean isPrivate,
      String recurringOptions) {
    this.eventName = eventName;
    this.startDateTime = startDateTime;
    this.endDateTime = endDateTime;
    this.description = description;
    this.location = location;
    this.isPrivate = isPrivate;
    this.recurringOptions = recurringOptions;
  }
}
