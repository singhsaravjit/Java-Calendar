package controller;

import static controller.CommandParsingUtils.FORMAT;
import static controller.CommandParsingUtils.extractValue;
import exception.CalendarOperationException;
import java.time.LocalDateTime;
import model.ICalendarManager;
import util.Constants;

/**
 * This class is used to handles all the commands that start with the keyword "copy". These commands
 * can copy single events or multiple events (on a specific date or between two dates) to a target
 * calendar. Target calendar can be of same time-zone or different.
 */
public class CopyCommandHandler implements ICommandHandler {

  private final ICalendarManager iCalendarManager;

  /**
   * This constructor is used to initialize a CopyCommandHandler that makes use of provided calendar
   * manager to carry out several copy operations.
   *
   * @param iCalendarManager represents the manager that performs all the copy operations.
   */
  public CopyCommandHandler(ICalendarManager iCalendarManager) {
    this.iCalendarManager = iCalendarManager;
  }

  /**
   * This method is implementing the method from interface and managing all the logic of how to
   * process the "copy" command based on whether the user wants to copy a single event or multiple
   * events. It validated if the command is valid or not, and based on the request of the user, it
   * will redirect to specific method for copying single event or multiple events.
   *
   * @param tokens represents the command entered by user as an array of string.
   * @return the message to the user about success or failure.
   */
  @Override
  public String handleCommand(String[] tokens) {
    int position = 1;
    if (tokens.length <= position) {
      return Constants.MISSING_EVENT_COPY;
    }
    String copyType = tokens[1].toLowerCase();
    switch (copyType) {
      case "event":
        try {
          return handleCopySingleEvent(tokens);
        } catch (CalendarOperationException e) {
          return e.getMessage();
        }
      case "events":
        return handleCopyMultipleEvents(tokens);
      default:
        return Constants.INVALID_COPY + copyType;
    }
  }

  /**
   * This helper method is responsible for coping a single event. This method first validate the
   * command and if it is valid then allow the user to copy the events otherwise will throw the
   * respective error message.
   *
   * @param tokens represents the command entered by user as an array of string.
   * @return the message to the user about success or failure.
   * @throws CalendarOperationException if the date/time or event-name can not be parsed.
   */
  private String handleCopySingleEvent(String[] tokens) throws CalendarOperationException {
    int position = 2;
    if (tokens.length <= position) {
      return Constants.MISSING_EVENT_NAME;
    }
    int[] pos = new int[]{position};
    String eventName;
    try {
      eventName = extractValue(tokens, pos);
    } catch (IllegalArgumentException e) {
      return e.getMessage();
    }
    position = pos[0];
    if (tokens.length <= position || !tokens[position].equalsIgnoreCase("on")) {
      return Constants.MISSING_ON_COPY;
    }
    position++;
    if (tokens.length <= position) {
      return Constants.MISSING_DATE_ON_COPY;
    }
    LocalDateTime sourceCalendarDateTime;
    try {
      sourceCalendarDateTime = LocalDateTime.parse(tokens[position], FORMAT);
    } catch (Exception e) {
      throw new CalendarOperationException(Constants.UNSUPPORTED_FORMAT);
    }
    position++;

    if (tokens.length <= position || !tokens[position].equalsIgnoreCase("--target")) {
      return Constants.MISSING_TARGET;
    }
    position++;
    if (tokens.length <= position) {
      return Constants.MISSING_TARGET_CALENDAR;
    }
    int[] posTarget = new int[]{position};
    String targetCalendarName;
    try {
      targetCalendarName = extractValue(tokens, posTarget);
    } catch (IllegalArgumentException e) {
      return e.getMessage();
    }
    position = posTarget[0];
    if (tokens.length <= position || !tokens[position].equalsIgnoreCase("to")) {
      return Constants.TO_ABSENT;
    }
    position++;
    if (tokens.length <= position) {
      return Constants.MISSING_DATE_TO_COPY;
    }
    LocalDateTime targetCalendarDateTime;
    try {
      targetCalendarDateTime = LocalDateTime.parse(tokens[position], FORMAT);
    } catch (Exception e) {
      throw new CalendarOperationException(Constants.UNSUPPORTED_FORMAT);
    }
    try {
      iCalendarManager.copyEvent(eventName, sourceCalendarDateTime, targetCalendarName,
          targetCalendarDateTime);
      return Constants.EVENT_COPY_SUCCESSFUL;
    } catch (Exception e) {
      return Constants.EVENT_COPY_UNSUCCESSFUL_SINGLE + e.getMessage();
    }
  }

  /**
   * This helper method is used to processes a command to copy multiple events. Based on the user
   * request, either copy the events based on "ON" or copying the events for "BETWEEN", this method
   * will call the respective helper method to process the command.
   *
   * @param tokens represents the command entered by user as an array of string.
   * @return the message to the user about success or failure.
   */
  private String handleCopyMultipleEvents(String[] tokens) {
    int position = 2;
    String copyType = tokens[position].toLowerCase();
    position++;
    if (copyType.equals("on")) {
      return copyEventsOn(tokens, position);
    } else if (copyType.equals("between")) {
      return copyEventsBetween(tokens, position);
    } else {
      return Constants.INVALID_COPY_EVENTS_TYPE;
    }
  }

  /**
   * This helper method used to handles copying all events that occur on a specific date to a target
   * calendar. The command should contain the source date, the target calendar name, and the target
   * date. This method will throw the error message if the command is not valid.
   *
   * @param tokens   represents the command entered by user as an array of string.
   * @param position position the current index in the tokens array.
   * @return the message to the user about success or failure.
   */
  private String copyEventsOn(String[] tokens, int position) {
    if (position >= tokens.length) {
      return Constants.MISSING_DATE_ON_COPY;
    }
    String sourceCalendarDate = tokens[position];
    position++;

    int[] pos = new int[]{position};
    String[] validationResults = new String[2];
    String validationError = validateTargetCalendarDateAndName(tokens, pos, validationResults);
    if (validationError != null) {
      return validationError;
    }
    String targetCalendarName = validationResults[0];
    String targetCalendarDate = validationResults[1];
    try {
      iCalendarManager.copyEventsOn(sourceCalendarDate, targetCalendarName, targetCalendarDate);
      return Constants.EVENT_COPY_SUCCESSFUL;
    } catch (Exception e) {
      return Constants.EVENT_COPY_UNSUCCESSFUL_MULTIPLE + e.getMessage();
    }
  }

  /**
   * This helper method is used to handles copying all events between two dates to a target
   * calendar, starting at a new date. The command should contain the start date, the end date, the
   * target calendar name, and the new date in the target calendar. If anything is not valid, the
   * command will throw the specific error message to the user.
   *
   * @param tokens   represents the command entered by user as an array of string.
   * @param position position the current index in the tokens array.
   * @return the message to the user about success or failure.
   */
  private String copyEventsBetween(String[] tokens, int position) {
    if (tokens.length <= position) {
      return Constants.MISSING_DATE_BETWEEN_COPY;
    }
    String sourceCalendarStartDate = tokens[position];
    position++;
    if (tokens.length <= position || !tokens[position].equalsIgnoreCase("and")) {
      return Constants.MISSING_AND_BETWEEN_COPY;
    }
    position++;
    if (tokens.length <= position) {
      return Constants.MISSING_END_DATE;
    }
    String sourceCalendarEndDate = tokens[position];
    position++;
    int[] pos = new int[]{position};
    String[] validationResults = new String[2];
    String validationError = validateTargetCalendarDateAndName(tokens, pos, validationResults);
    if (validationError != null) {
      return validationError;
    }
    String targetCalendarName = validationResults[0];
    String targetCalendarDate = validationResults[1];
    try {
      iCalendarManager.copyEventsBetween(sourceCalendarStartDate, sourceCalendarEndDate,
          targetCalendarName, targetCalendarDate);
      return Constants.EVENT_COPY_SUCCESSFUL;
    } catch (Exception e) {
      return Constants.EVENT_COPY_UNSUCCESSFUL_MULTIPLE + e.getMessage();
    }
  }

  /**
   * This helper method is used to validate the target calendar name and date, it checks if these
   * properties are provided in the command or not, if provided, then it will check either it is
   * valid or not.
   *
   * @param tokens            represents the command entered by user as an array of string.
   * @param pos               position to track for target calendar name and date validation.
   * @param validationResults an array of string for storing the calendarName and calendar date.
   * @return the error message if the command is invalid otherwise return null.
   */
  private String validateTargetCalendarDateAndName(String[] tokens, int[] pos,
      String[] validationResults) {
    int position = pos[0];
    if (position >= tokens.length || !tokens[position].equalsIgnoreCase("--target")) {
      return Constants.MISSING_TARGET;
    }
    position++;
    if (position >= tokens.length) {
      return Constants.MISSING_TARGET_CALENDAR;
    }
    int[] namePos = new int[]{position};
    String targetCalendarName;
    try {
      targetCalendarName = extractValue(tokens, namePos);
    } catch (IllegalArgumentException e) {
      return e.getMessage();
    }
    position = namePos[0];
    if (position >= tokens.length || !tokens[position].equalsIgnoreCase("to")) {
      return Constants.MISSING_TO;
    }
    position++;
    if (position >= tokens.length) {
      return Constants.MISSING_DATE_TO_COPY;
    }
    String targetCalendarDate = tokens[position];
    position++;
    validationResults[0] = targetCalendarName;
    validationResults[1] = targetCalendarDate;
    pos[0] = position;
    return null;
  }

}
