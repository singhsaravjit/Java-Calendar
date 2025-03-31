package model;

import java.time.LocalDateTime;

/**
 * The SingleEvent class represents a non-recurring calendar event. This class extends the
 * AbstractEvent class and provides additional functionality specific to single events, such as CSV
 * export and handling auto-decline for conflicting events.
 */
public class SingleEvent extends AbstractEvent {

  private String recurringEventId;

  /**
   * Constructs a new SingleEvent with the specified details.
   *
   * @param subject     the subject or title of the event
   * @param start       the start date and time of the event
   * @param end         the end date and time of the event
   * @param description a description of the event
   * @param location    the location where the event takes place
   * @param isPrivate   whether the event is private
   */
  public SingleEvent(String subject, LocalDateTime start, LocalDateTime end, String description,
      String location, boolean isPrivate) {
    super(subject, start, end, description, location, isPrivate);
  }

  /**
   * Retrieves the recurring event identifier associated with this event.
   *
   * @return a String representing the recurring event ID, or null if not set
   */
  public String getRecurringEventId() {
    return recurringEventId;
  }

  /**
   * Sets the recurring event identifier for this event.
   *
   * @param recurringEventId the recurring event ID to set
   */
  public void setRecurringEventId(String recurringEventId) {
    this.recurringEventId = recurringEventId;
  }

}