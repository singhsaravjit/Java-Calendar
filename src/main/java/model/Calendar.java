package model;

/**
 * The Calendar class implements the ICalendar interface to manage calendar events. This class
 * maintains a list of events both single and recurring and provides methods to add, edit, export,
 * and query events. Recurring events are managed via a mapping between their unique identifiers and
 * their recurrence definitions.
 */
public class Calendar extends AbstractCalendar {

  /**
   * Constructs a new Calendar instance with empty event lists.
   */
  public Calendar() {
    super();
  }

}
