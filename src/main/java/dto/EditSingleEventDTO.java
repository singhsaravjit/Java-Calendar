package dto;

/**
 * This class holds the details needed to edit a single event. It contains the event name, the
 * current start and end times, the property to change, and the new value for that property.
 */
public class EditSingleEventDTO {

  public final String eventName;
  public final String startValue;
  public final String endValue;
  public final String property;
  public final String newValue;

  /**
   * Constructs an EditSingleEventDTO with all the required details.
   *
   * @param eventName  the name of the event
   * @param startValue the current start date and time of the event
   * @param endValue   the current end date and time of the event
   * @param property   the property to change
   * @param newValue   the new value for the property
   */
  public EditSingleEventDTO(String eventName, String startValue, String endValue,
      String property, String newValue) {
    this.eventName = eventName;
    this.startValue = startValue;
    this.endValue = endValue;
    this.property = property;
    this.newValue = newValue;
  }
}
