package dto;

public class CreateEventDTO {

  public final String eventName;
  public final String startDateTime;
  public final String endDateTime;
  public final String description;
  public final String location;
  public final boolean isPrivate;
  public final String recurringOptions;

  public CreateEventDTO(String eventName, String startDateTime, String endDateTime,
      String description, String location, boolean isPrivate, String recurringOptions) {
    this.eventName = eventName;
    this.startDateTime = startDateTime;
    this.endDateTime = endDateTime;
    this.description = description;
    this.location = location;
    this.isPrivate = isPrivate;
    this.recurringOptions = recurringOptions;
  }
}
