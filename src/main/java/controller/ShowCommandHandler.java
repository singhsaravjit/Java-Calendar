package controller;

import model.ICalendar;
import model.ICalendarManager;
import util.Constants;

/**
 * This class is used to handle the "show status on" command, which checks if the user is busy or
 * free at that specific time.
 */
public class ShowCommandHandler implements ICommandHandler {

  private final ICalendarManager iCalendarManager;

  /**
   * This constructor is used to initialize a ShowCommandHandler that uses the calendar manager to
   * determine if user is busy at that time or not.
   *
   * @param iCalendarManager represents a manager that perform the check if user is busy or not.
   */
  public ShowCommandHandler(ICalendarManager iCalendarManager) {
    this.iCalendarManager = iCalendarManager;
  }

  /**
   * This method is used to processes "show status on" by verifying the user command and checking if
   * there's an active calendar or not. If active calendar is present then check if that time user
   * is busy or available.
   *
   * @param tokens represents the command entered by user as an array of string.
   * @return the message to the user about success or failure.
   */
  @Override
  public String handleCommand(String[] tokens) {
    int position = 1;
    if (tokens.length <= position || !tokens[position].equalsIgnoreCase("status")) {
      return Constants.MISSING_STATUS;
    }
    position++;
    if (tokens.length <= position || !tokens[position].equalsIgnoreCase("on")) {
      return Constants.MISSING_ON_STATUS;
    }
    position++;
    if (tokens.length <= position) {
      return Constants.MISSING_START_DATE;
    }
    String dateTimeInString = tokens[position];
    ICalendar activeCalendar = iCalendarManager.getActiveCalendar();
    if (activeCalendar == null) {
      return Constants.NO_ACTIVE_CALENDAR;
    }
    boolean busy = activeCalendar.isBusy(dateTimeInString);
    return busy ? Constants.USER_BUSY : Constants.USER_AVAILABLE;
  }
}
