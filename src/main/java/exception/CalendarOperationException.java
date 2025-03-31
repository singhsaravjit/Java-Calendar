package exception;

/**
 * This class is defined as a custom exception class that is used to return a custom error message
 * to the user if an invalid command is entered.
 */
public class CalendarOperationException extends RuntimeException {

  /**
   *This constructor is used to initialize a calendarOperationException that will be used to return
   * the error message.
   *
   * @param message represents the custom exception message.
   */
  public CalendarOperationException(String message) {
    super(message);
  }

}
