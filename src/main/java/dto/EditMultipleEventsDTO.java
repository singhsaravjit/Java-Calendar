package dto;

/**
 * This class is used to hold the result of editing multiple events.
 */
public class EditMultipleEventsDTO {

  public final String eventName;
  public final String property;
  public final String newValue;
  public final String fromValue;

  /**
   * This constructor is used to set all the details entered the edit multiple event dialog.
   *
   * @param eventName represents the event name.
   * @param property  represents the property edited.
   * @param newValue  represents the new value.
   * @param fromValue represents the "from" date time value.
   */
  public EditMultipleEventsDTO(String eventName, String property, String newValue,
      String fromValue) {
    this.eventName = eventName;
    this.property = property;
    this.newValue = newValue;
    this.fromValue = fromValue;
  }

}
