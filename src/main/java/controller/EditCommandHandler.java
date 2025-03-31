package controller;

import static controller.CommandParsingUtils.extractValue;
import static controller.CommandParsingUtils.initializeParameters;

import controller.CommandParsingUtils.CommandParameters;
import exception.CalendarOperationException;
import model.ICalendar;
import model.ICalendarManager;
import util.Constants;

/**
 * This class is used to handles the "edit" command, which can edit either a calendar or events. If
 * the command is "edit calendar", it modifies calendar properties like name/timezone. If command
 * belongs to edit event/events, it changes event properties, such as time range or description.
 */
public class EditCommandHandler implements ICommandHandler {

  private final ICalendarManager iCalendarManager;

  /**
   * This constructor is used to initialize an EditCommandHandler that uses the given calendar
   * manager to perform edits on calendars and events.
   *
   * @param iCalendarManager represents a manager that perform  all the edit operations on
   *                         calendar/event.
   */
  public EditCommandHandler(ICalendarManager iCalendarManager) {
    this.iCalendarManager = iCalendarManager;
  }

  /**
   * This method is used to handle the edit command and decides how to process the "edit" command
   * based on the next keyword in the token. If it's "calendar", we edit a calendar. If it's "event"
   * or "events", we edit event details. Otherwise, returns an error message.
   *
   * @param tokens represents the command entered by user as an array of string.
   * @return the message to the user about success or failure.
   */
  @Override
  public String handleCommand(String[] tokens) {
    int position = 1;
    if (position >= tokens.length) {
      return Constants.MISSING_KEYWORD_AFTER_EDIT;
    }
    String createType = tokens[position].toLowerCase();
    if (createType.equals("calendar")) {
      return handleEditCalendar(tokens);
    } else if (createType.equals("event") || createType.equals("events")) {
      return editCommand(tokens);
    } else {
      return Constants.INVALID_KEYWORD_AFTER_EDIT;
    }
  }

  /**
   * This private helper method is used to edit all the properties of a calendar. It reads command
   * for "edit calendar" and extracts which calendar to edit, which property to change, and the new
   * value.
   *
   * @param tokens represents the command entered by user as an array of string.
   * @return the message to the user about success or failure.
   */
  private String handleEditCalendar(String[] tokens) {
    int position = 2;
    String calendarName = null;
    String property = null;
    String newValue = null;

    while (position < tokens.length) {
      String token = tokens[position].toLowerCase();
      switch (token) {
        case "--name":
          position++;
          if (position >= tokens.length) {
            return Constants.MISSING_CALENDAR_NAME;
          }
          int[] posName = new int[]{position};
          try {
            calendarName = extractValue(tokens, posName);
          } catch (IllegalArgumentException e) {
            return e.getMessage();
          }
          position = posName[0];
          break;
        case "--property":
          position++;
          if (position >= tokens.length) {
            return Constants.MISSING_PROPERTY;
          }
          property = tokens[position];
          position++;
          if (position >= tokens.length) {
            return Constants.MISSING_NEW_VALUE;
          }
          int[] posNewValue = new int[]{position};
          try {
            newValue = extractValue(tokens, posNewValue);
          } catch (IllegalArgumentException e) {
            return e.getMessage();
          }
          position = posNewValue[0];
          break;
        default:
          return Constants.UNEXPECTED_KEYWORD + token;
      }
    }
    if (calendarName == null || property == null) {
      return Constants.MISSING_ARGUMENTS_EDIT;
    }
    try {
      iCalendarManager.editCalendar(calendarName, property, newValue);
      return Constants.UPDATE_CALENDAR_SUCCESSFUL;
    } catch (IllegalArgumentException e) {
      return e.getMessage();
    }
  }


  /**
   * Processes the 'edit' command tokens to update event properties.
   *
   * @param tokens an array of tokens representing the edit command and its parameters
   * @return String for the result of the edit operation
   */
  private String editCommand(String[] tokens) {
    CommandParameters params = initializeParameters();
    params.commandType = "edit";
    int position = 1;
    params.targetType = tokens[position];
    position++;
    try {
      position = parseEditCommandTokens(tokens, position, params);
    } catch (CalendarOperationException e) {
      return e.getMessage();
    }
    String validationResult = validateEditCommandParameters(params);
    if (validationResult != null) {
      return validationResult;
    }
    return executeEditOperation(params);
  }


  /**
   * Parses tokens for the edit command and extracts relevant parameters.
   *
   * @param tokens   an array of tokens representing the edit command
   * @param position the current token position
   * @param params   the CommandParameters object to populate
   * @return the updated token position after parsing
   * @throws CalendarOperationException if an unexpected token or error is encountered during
   *                                    parsing
   */
  private int parseEditCommandTokens(String[] tokens, int position, CommandParameters params)
      throws CalendarOperationException {
    while (position < tokens.length) {
      String token = tokens[position];
      if (params.property == null) {
        params.property = token;
        position++;
      } else if (params.eventName == null) {
        position = extractEventName(tokens, position, params);
      } else if (token.equalsIgnoreCase("from")) {
        position = extractStartTime(tokens, position, params);
      } else if (token.equalsIgnoreCase("to")) {
        position = extractEndTime(tokens, position, params);
      } else if (token.equalsIgnoreCase("with")) {
        position = extractUpdatedValueWithKeyword(tokens, position, params);
      } else if ((params.property.equalsIgnoreCase("repeats")
          || params.property.equalsIgnoreCase("for")
          || params.property.equalsIgnoreCase("until"))
          && params.updatedValue == null) {
        position = extractUpdatedValue(tokens, position, params);
      } else if (params.updatedValue == null) {
        position = extractUpdatedValue(tokens, position, params);
      } else {
        throw new CalendarOperationException(Constants.UNEXPECTED_KEYWORD + token);
      }
    }

    return position;
  }

  /**
   * Extracts the event name from the tokens.
   *
   * @param tokens   an array of tokens representing the command
   * @param position the current token position
   * @param params   the CommandParameters object to populate with the event name
   * @return the updated token position after extracting the event name
   * @throws CalendarOperationException if an error occurs during extraction
   */
  private int extractEventName(String[] tokens, int position, CommandParameters params)
      throws CalendarOperationException {
    int[] wrapper = new int[]{position};
    try {
      params.eventName = extractValue(tokens, wrapper);
    } catch (IllegalArgumentException e) {
      throw new CalendarOperationException(e.getMessage());
    }
    return wrapper[0];
  }

  /**
   * Extracts the start time value from the tokens.
   *
   * @param tokens   an array of tokens representing the command
   * @param position the current token position (expected to be at the "from" keyword)
   * @param params   the CommandParameters object to populate with the start time string
   * @return the updated token position after extracting the start time
   * @throws CalendarOperationException if the start time is missing
   */
  private int extractStartTime(String[] tokens, int position, CommandParameters params)
      throws CalendarOperationException {
    position++;
    if (position >= tokens.length) {
      throw new CalendarOperationException(Constants.MISSING_START_DATE);
    }
    params.startTimeStr = tokens[position];
    position++;
    return position;
  }

  /**
   * Extracts the end time value from the tokens.
   *
   * @param tokens   an array of tokens representing the command
   * @param position the current token position (expected to be at the "to" keyword)
   * @param params   the CommandParameters object to populate with the end time string
   * @return the updated token position after extracting the end time
   * @throws CalendarOperationException if the end time is missing
   */
  private int extractEndTime(String[] tokens, int position, CommandParameters params)
      throws CalendarOperationException {
    position++;
    if (position >= tokens.length) {
      throw new CalendarOperationException(Constants.MISSING_END_DATE);
    }
    params.endTimeStr = tokens[position];
    position++;
    return position;
  }

  /**
   * Extracts the updated value after the "with" keyword from the tokens.
   *
   * @param tokens   an array of tokens representing the command
   * @param position the current token position (expected to be at the "with" keyword)
   * @param params   the CommandParameters object to populate with the updated value
   * @return the updated token position after extraction
   * @throws CalendarOperationException if an error occurs during extraction
   */
  private int extractUpdatedValueWithKeyword(String[] tokens, int position,
      CommandParameters params)
      throws CalendarOperationException {
    position++;
    int[] wrapper = new int[]{position};
    try {
      params.updatedValue = extractValue(tokens, wrapper);
    } catch (IllegalArgumentException e) {
      throw new CalendarOperationException(e.getMessage());
    }
    return wrapper[0];
  }

  /**
   * Extracts the updated value from the tokens.
   *
   * @param tokens   an array of tokens representing the command
   * @param position the current token position
   * @param params   the CommandParameters object to populate with the updated value
   * @return the updated token position after extraction
   * @throws CalendarOperationException if an error occurs during extraction
   */
  private int extractUpdatedValue(String[] tokens, int position, CommandParameters params)
      throws CalendarOperationException {
    int[] wrapper = new int[]{position};
    try {
      params.updatedValue = extractValue(tokens, wrapper);
    } catch (IllegalArgumentException e) {
      throw new CalendarOperationException(e.getMessage());
    }
    return wrapper[0];
  }

  /**
   * Validates the parameters for the edit command.
   *
   * @param params the CommandParameters object containing edit command details
   * @return an error message if a required parameter is invalid, or null if all parameters are
   *         valid.
   */
  private String validateEditCommandParameters(CommandParameters params) {
    if (params.property != null
        &&
        (params.property.equalsIgnoreCase("private") || params.property.equalsIgnoreCase(
            "public"))) {
      if (!(params.updatedValue.equalsIgnoreCase("true") || params.updatedValue.equalsIgnoreCase(
          "false"))) {
        return Constants.TRUE_FALSE;
      }
    }
    if (params.targetType.equalsIgnoreCase("event")) {
      if (params.startTimeStr == null || params.endTimeStr == null) {
        return Constants.SINGLE_EVENT_UPDATE_ERROR;
      }
    }
    return null;
  }

  /**
   * Executes the edit operation based on the parsed command parameters.
   *
   * @param params represents the command entered by user as an array of string.
   * @return the message to the user about success or failure.
   */
  private String executeEditOperation(CommandParameters params) {
    try {
      boolean result;
      ICalendar activeCalendar = iCalendarManager.getActiveCalendar();
      if (activeCalendar == null) {
        return Constants.NO_ACTIVE_CALENDAR;
      }
      if (params.targetType.equalsIgnoreCase("event")) {
        result = activeCalendar.editSingleEvent(params.property, params.eventName,
            params.startTimeStr,
            params.endTimeStr, params.updatedValue);
      } else if (params.startTimeStr != null) {
        result = activeCalendar.editEventsFrom(params.property, params.eventName,
            params.startTimeStr,
            params.updatedValue);
      } else {
        result = activeCalendar.editEvents(params.property, params.eventName, params.updatedValue);
      }
      return result ? Constants.EVENT_EDIT_SUCCESSFUL : Constants.EVENT_EDIT_UNSUCCESSFUL;
    } catch (IllegalArgumentException | CalendarOperationException e) {
      return e.getMessage();
    }
  }
}
