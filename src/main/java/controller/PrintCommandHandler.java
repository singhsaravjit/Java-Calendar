package controller;

import static controller.CommandParsingUtils.initializeParameters;

import controller.CommandParsingUtils.CommandParameters;
import exception.CalendarOperationException;
import model.ICalendar;
import model.ICalendarManager;
import util.Constants;

/**
 * This class is used to handle the "print events" command. This command can print events on a
 * specific day or between two dates/times. First it will check if the calendar is in use or not and
 * then retrieve and list the events.
 */
public class PrintCommandHandler implements ICommandHandler {

  private final ICalendarManager iCalendarManager;

  /**
   * This constructor is used to initialize a PrintCommandHandler that uses the calendar manager to
   * find the active calendar and print its events.
   *
   * @param iCalendarManager represents the manager that find the active calendar and print the
   *                         events.
   */
  public PrintCommandHandler(ICalendarManager iCalendarManager) {
    this.iCalendarManager = iCalendarManager;
  }

  /**
   * This method is used to process "print events" commands. It checks if the user wants to print
   * events "on" a specific date or "from" one date to another.
   *
   * @param tokens represents the command entered by user as an array of string.
   * @return the message to the user about success or failure.
   */
  @Override
  public String handleCommand(String[] tokens) {
    CommandParameters params = initializeParameters();
    params.commandType = "print";
    int position = 1;
    if (tokens.length <= position || !tokens[position].equalsIgnoreCase("events")) {
      return Constants.MISSING_EVENT_PRINT;
    }
    position++;
    if (tokens.length <= position) {
      return Constants.MISSING__PRINT_TYPE;
    }
    try {
      return params.printResult = validatePrintType(tokens, position, params);
    } catch (CalendarOperationException e) {
      return e.getMessage();
    }
  }

  /**
   * Validates the print command type and delegates to the appropriate method.
   *
   * @param tokens   an array of tokens representing the print command parameters
   * @param position the current token position
   * @param params   the CommandParameters object to populate with print parameters
   * @return the printed events as a String
   * @throws CalendarOperationException if the print type is not recognized
   */
  private String validatePrintType(String[] tokens, int position, CommandParameters params)
      throws CalendarOperationException {
    String printType = tokens[position];
    if (printType.equalsIgnoreCase("on")) {
      position++;
      return printEventsOnKeyword(tokens, position);
    } else if (printType.equalsIgnoreCase("from")) {
      position++;
      return printEventsFromKeyword(tokens, position);
    } else {
      throw new CalendarOperationException(Constants.INVALID_PRINT_TYPE);
    }
  }

  /**
   * Processes the print events on command and returns the events for the specified date.
   *
   * @param tokens   an array of tokens representing the command parameters
   * @param position the current token position
   * @return a String containing a bulleted list of events on the specified date
   * @throws CalendarOperationException if the date is missing
   */
  private String printEventsOnKeyword(String[] tokens, int position)
      throws CalendarOperationException {
    if (tokens.length <= position) {
      throw new CalendarOperationException(Constants.MISSING_DATE_PRINT);
    }
    String startDateTime = tokens[position];
    ICalendar activeCalendar = iCalendarManager.getActiveCalendar();
    if (activeCalendar == null) {
      return Constants.NO_ACTIVE_CALENDAR;
    }
    return activeCalendar.printEventsOn(startDateTime);
  }

  /**
   * Processes the print events from command and returns the events within the specified datetime
   * range.
   *
   * @param tokens   an array of tokens representing the command parameters
   * @param position the current token position
   * @return a String containing a bulleted list of events in the specified range
   * @throws CalendarOperationException if the start or end datetime is missing or improperly
   *                                    formatted
   */
  private String printEventsFromKeyword(String[] tokens, int position)
      throws CalendarOperationException {
    if (tokens.length <= position) {
      throw new CalendarOperationException(Constants.MISSING_START_DATE);
    }
    String startDateTime = tokens[position];
    position++;

    if (tokens.length <= position || !tokens[position].equalsIgnoreCase("to")) {
      throw new CalendarOperationException(Constants.TO_ABSENT);
    }
    position++;
    if (tokens.length <= position) {
      throw new CalendarOperationException(Constants.MISSING_END_DATE);
    }
    String endDateTime = tokens[position];
    ICalendar activeCalendar = iCalendarManager.getActiveCalendar();
    if (activeCalendar == null) {
      return Constants.NO_ACTIVE_CALENDAR;
    }
    return activeCalendar.printEventsFrom(startDateTime, endDateTime);
  }
}
