package view;


/**
 * The ICalendarView interface defines the contract for a user interface view in the calendar
 * application. Implementations of this interface are responsible for capturing input from the user,
 * which can then be processed by the controller to perform various calendar operations.
 */
public interface ICalendarView {

  /**
   * Captures input from the user. This method should implement the logic to receive user commands
   * and display relevant information, enabling interaction with the calendar application.
   */
  void input();
}
