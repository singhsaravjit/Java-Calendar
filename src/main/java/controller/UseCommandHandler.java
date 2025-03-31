package controller;

import static controller.CommandParsingUtils.extractValue;

import model.ICalendarManager;
import util.Constants;

/**
 * This class is used to handles the "use calendar" command, which makes the active calendar to the
 * one specified by name.
 */
public class UseCommandHandler implements ICommandHandler {

  private final ICalendarManager iCalendarManager;

  /**
   * This constructor is used to initialize a UseCommandHandler that can switch the active calendar
   * using the provided calendar manager.
   *
   * @param iCalendarManager represent a manager that can be used to switch to a particular calendar
   *                         and make that in use.
   */
  public UseCommandHandler(ICalendarManager iCalendarManager) {
    this.iCalendarManager = iCalendarManager;
  }

  /**
   * This method is used to process "use calendar" command and check if the command is valid or not
   * and then telling the manager to use the specified calendar.
   *
   * @param tokens represents the command entered by user as an array of string.
   * @return the message to the user about success or failure.
   */
  @Override
  public String handleCommand(String[] tokens) {
    int position = 1;
    String calendarName = null;
    if (tokens.length <= position || !tokens[position].equalsIgnoreCase("calendar")) {
      return Constants.CALENDAR_MISSING;
    }
    position++;
    if (tokens.length <= position || !tokens[position].equalsIgnoreCase("--name")) {
      return Constants.MISSING_NAME_KEYWORD;
    }
    position++;
    if (tokens.length <= position) {
      return Constants.MISSING_CALENDAR_NAME;
    }
    int[] posName = new int[] { position };
    try {
      calendarName = extractValue(tokens, posName);
    } catch (IllegalArgumentException e) {
      return e.getMessage();
    }
    position = posName[0];
    if (position < tokens.length) {
      return "Error: Extra arguments after 'use calendar --name " + calendarName + "'";
    }
    try {
      iCalendarManager.useCalendar(calendarName);
      return Constants.USING_CALENDAR + calendarName;
    } catch (IllegalArgumentException e) {
      return e.getMessage();
    }
  }
}
