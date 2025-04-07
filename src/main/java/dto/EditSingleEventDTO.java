package dto;

public class EditSingleEventDTO {

  public final String eventName;
  public final String startValue;
  public final String endValue;
  public final String property;
  public final String newValue;

  public EditSingleEventDTO(String eventName, String startValue, String endValue, String property, String newValue) {
    this.eventName = eventName;
    this.startValue = startValue;
    this.endValue = endValue;
    this.property = property;
    this.newValue = newValue;
  }
}
