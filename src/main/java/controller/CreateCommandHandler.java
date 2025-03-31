package controller;

import static controller.CommandParsingUtils.DATE_FORMAT;
import static controller.CommandParsingUtils.FORMAT;
import static controller.CommandParsingUtils.extractValue;
import static controller.CommandParsingUtils.initializeParameters;

import controller.CommandParsingUtils.CommandParameters;
import exception.CalendarOperationException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import model.ICalendar;
import model.ICalendarManager;
import model.IEvent;
import model.SingleEvent;
import util.Constants;

/**
 * This class is used to  handles the "create" command, which can either create a new calendar or
 * create a new event. Based on the user input, it will either create the calendar or an event if
 * the command is valid.
 */
public class CreateCommandHandler implements ICommandHandler {

  private final ICalendarManager iCalendarManager;

  /**
   * This constructor is initializing a CreateCommandHandler that uses the given calendar manager to
   * carry out create operations such as creating a new calendar or an event.
   *
   * @param iCalendarManager represents the manager that is used to create the calendar or an
   *                         event.
   */
  public CreateCommandHandler(ICalendarManager iCalendarManager) {
    this.iCalendarManager = iCalendarManager;
  }

  /**
   * This method is used to create either a calendar or an event, based on the user command, it will
   * decide either to create a calendar or an event. If the user entered some invalid command,
   * returns an error message.
   *
   * @param tokens represents the command entered by user as an array of string.
   * @return the message to the user about success or failure.
   */
  @Override
  public String handleCommand(String[] tokens) {
    int position = 1;
    if (position >= tokens.length) {
      return Constants.MISSING_EVENT_CALENDAR_KEYWORD;
    }
    String createType = tokens[position].toLowerCase();
    if (createType.equals("event")) {
      return createCommand(tokens);
    } else if (createType.equals("calendar")) {
      return createCalendarCommand(tokens);
    } else {
      return Constants.INVALID_KEYWORD_AFTER_CREATE;
    }
  }

  /**
   * This method is used to create a calendar by reading the user input. It expects name and
   * timezone of calendar after "--name" and "--timezone" in the command. If any of these are
   * missing, returns an error. Otherwise, calls the manager to actually create the calendar.
   *
   * @param tokens represents the command entered by user as an array of string.
   * @return the message to the user about success or failure.
   */
  private String createCalendarCommand(String[] tokens) {
    String calendarName = null;
    String timeZone = null;
    int position = 2;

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
        case "--timezone":
          position++;
          if (position >= tokens.length) {
            return Constants.MISSING_TIMEZONE;
          }
          timeZone = tokens[position];
          position++;
          break;
        default:
          return Constants.UNEXPECTED_KEYWORD + token;
      }
    }
    try {
      iCalendarManager.createCalendar(calendarName, timeZone);
      return Constants.CREATE_CALENDAR_SUCCESSFUL_;
    } catch (IllegalArgumentException e) {
      return e.getMessage();
    }
  }

  /**
   * Processes the create command tokens and creates an event accordingly.
   *
   * @param tokens an array of tokens representing the command and its parameters
   * @return the message to the user about success or failure.
   */
  private String createCommand(String[] tokens) {
    CommandParameters params = initializeParameters();
    int position = 1;
    position++;
    if (position < tokens.length && tokens[position].equalsIgnoreCase("--autoDecline")) {
      params.autoDecline = true;
      position++;
    }
    if (tokens.length > position) {
      try {
        int[] posWrapper = new int[]{position};
        params.eventName = extractValue(tokens, posWrapper);
        position = posWrapper[0];
      } catch (IllegalArgumentException e) {
        return e.getMessage();
      }
    }
    while (position < tokens.length) {
      String token = tokens[position];
      try {
        switch (token.toLowerCase()) {
          case "from":
            position++;
            position = validateTimeRange(tokens, position, params);
            break;
          case "on":
            position++;
            position = validateAllDayEvent(tokens, position, params);
            break;
          case "repeats":
            position++;
            position = validateRepeatsKeyword(tokens, position, params);
            break;
          case "description":
            position++;
            position = validateDescription(tokens, position, params);
            break;
          case "location":
            position++;
            position = validateLocation(tokens, position, params);
            break;
          case "private":
            params.isPrivate = true;
            position++;
            break;
          case "public":
            params.isPrivate = false;
            position++;
            break;
          default:
            return Constants.UNEXPECTED_KEYWORD;
        }
      } catch (CalendarOperationException | IllegalArgumentException e) {
        return e.getMessage();
      }
    }
    String invalidCommandMessage = validateEventProperties(params);
    if (invalidCommandMessage != null) {
      return invalidCommandMessage;
    }
    return createEventBasedOnParameters(params);
  }

  /**
   * Validates and extracts the time range parameters for an event.
   *
   * @param tokens   an array of tokens representing the command parameters
   * @param position the current position in the tokens array
   * @param params   the CommandParameters object to populate
   * @return the updated token position after processing the time range
   * @throws CalendarOperationException if required time values are missing or in an unsupported
   *                                    format
   */
  private int validateTimeRange(String[] tokens, int position, CommandParameters params)
      throws CalendarOperationException {
    if (tokens.length <= position) {
      throw new CalendarOperationException(Constants.START_TIME_MISSING);
    }
    String startDateTimeInString = tokens[position];
    try {
      position++;
      params.startDateTime = LocalDateTime.parse(startDateTimeInString, FORMAT);
    } catch (Exception e) {
      throw new CalendarOperationException(Constants.UNSUPPORTED_FORMAT);
    }
    if (tokens.length <= position || !tokens[position].equalsIgnoreCase("to")) {
      throw new CalendarOperationException(Constants.TO_ABSENT);
    }
    position++;
    if (tokens.length <= position) {
      throw new CalendarOperationException(Constants.END_TIME_MISSING);
    }
    String endDateTimeInString = tokens[position];
    try {
      position++;
      params.endDateTime = LocalDateTime.parse(endDateTimeInString, FORMAT);
    } catch (Exception e) {
      throw new CalendarOperationException(Constants.UNSUPPORTED_FORMAT);
    }
    return position;
  }


  /**
   * Validates and extracts parameters for an all-day event.
   *
   * @param tokens   an array of tokens representing the command parameters
   * @param position the current position in the tokens array
   * @param params   the CommandParameters object to populate
   * @return the updated token position after processing the all-day event date
   * @throws CalendarOperationException if the date is missing or in an unsupported format
   */
  private int validateAllDayEvent(String[] tokens, int position, CommandParameters params)
      throws CalendarOperationException {
    if (tokens.length <= position) {
      throw new CalendarOperationException(Constants.MISSING_DATE_ALL_DAY);
    }
    String startDateTimeInString = tokens[position];
    try {
      position++;
      params.startDateTime = LocalDateTime.parse(startDateTimeInString, FORMAT);
      params.endDateTime = params.startDateTime.toLocalDate().plusDays(1).atStartOfDay();
    } catch (Exception e1) {
      try {
        LocalDate startDate = LocalDate.parse(startDateTimeInString, DATE_FORMAT);
        params.startDateTime = startDate.atStartOfDay();
        params.endDateTime = startDate.plusDays(1).atStartOfDay();
      } catch (Exception e) {
        throw new CalendarOperationException(Constants.UNSUPPORTED_FORMAT);
      }
    }
    return position;
  }


  /**
   * Validates and extracts parameters for recurring events.
   *
   * @param tokens   an array of tokens representing the command parameters
   * @param position the current token position
   * @param params   the CommandParameters object to populate
   * @return the updated token position after processing recurrence parameters
   * @throws CalendarOperationException if required recurrence parameters are missing or invalid
   */
  private int validateRepeatsKeyword(String[] tokens, int position, CommandParameters params)
      throws CalendarOperationException {
    params.isRecurring = true;
    if (tokens.length <= position) {
      throw new CalendarOperationException(Constants.MISSING_WEEKDAYS);
    }
    params.weekDays = tokens[position];
    position++;
    if (tokens.length <= position) {
      throw new CalendarOperationException(Constants.MISSING_FOR_UNTIL);
    }
    String recurrenceType = tokens[position];
    position++;
    if (recurrenceType.equalsIgnoreCase("for")) {
      position = validateForKeyword(tokens, position, params);
    } else if (recurrenceType.equalsIgnoreCase("until")) {
      position = validateUntilKeyword(tokens, position, params);
    } else {
      throw new CalendarOperationException(Constants.INVALID_TYPE);
    }
    return position;
  }

  /**
   * Validates and extracts the number of recurrences for a recurring event.
   *
   * @param tokens   an array of tokens representing the command parameters
   * @param position the current token position
   * @param params   the CommandParameters object to populate
   * @return the updated token position after processing recurrence count
   * @throws CalendarOperationException if the recurrence count is missing or invalid
   */
  private int validateForKeyword(String[] tokens, int position, CommandParameters params)
      throws CalendarOperationException {
    if (tokens.length <= position) {
      throw new CalendarOperationException(Constants.MISSING_RECURRENCE_NUMBER);
    }
    String occurrencesInString = tokens[position];
    position++;
    params.occurrences = Integer.parseInt(occurrencesInString);
    if (params.occurrences <= 0) {
      throw new CalendarOperationException(Constants.OCCURRENCES_NEGATIVE_ZERO);
    }

    if (tokens.length <= position || !tokens[position].equalsIgnoreCase("times")) {
      throw new CalendarOperationException(Constants.MISSING_TIMES);
    }
    position++;
    return position;
  }

  /**
   * Validates and extracts the end date for a recurring event.
   *
   * @param tokens   an array of tokens representing the command parameters
   * @param position the current token position
   * @param params   the CommandParameters object to populate
   * @return the updated token position after processing recurrence end date
   * @throws CalendarOperationException if the end date is missing or in an unsupported format
   */
  private int validateUntilKeyword(String[] tokens, int position, CommandParameters params)
      throws CalendarOperationException {
    if (tokens.length <= position) {
      throw new CalendarOperationException(Constants.MISSING_END_RECURRENCE);
    }
    String recurrenceUntilInString = tokens[position];
    try {
      position++;
      params.recurrenceUntil = LocalDate.parse(recurrenceUntilInString, DATE_FORMAT).atStartOfDay();
    } catch (Exception e1) {
      try {
        params.recurrenceUntil = LocalDateTime.parse(recurrenceUntilInString, FORMAT);
      } catch (Exception e) {
        throw new CalendarOperationException(Constants.UNSUPPORTED_FORMAT);
      }
    }
    return position;
  }

  /**
   * Validates and extracts the description value for an event.
   *
   * @param tokens   an array of tokens representing the command parameters
   * @param position the current token position
   * @param params   the CommandParameters object to populate with the description
   * @return the updated token position after processing the description
   * @throws CalendarOperationException if the description is missing or improperly formatted
   */
  private int validateDescription(String[] tokens, int position, CommandParameters params)
      throws CalendarOperationException {
    if (position >= tokens.length) {
      throw new CalendarOperationException(Constants.MISSING_DESCRIPTION);
    }
    int[] posWrapper = new int[]{position};
    try {
      params.description = extractValue(tokens, posWrapper);
    } catch (IllegalArgumentException e) {
      throw new CalendarOperationException(e.getMessage());
    }
    return posWrapper[0];
  }

  /**
   * Validates and extracts the location value for an event.
   *
   * @param tokens   an array of tokens representing the command parameters
   * @param position the current token position
   * @param params   the CommandParameters object to populate with the location
   * @return the updated token position after processing the location
   * @throws CalendarOperationException if the location is missing or improperly formatted
   */
  private int validateLocation(String[] tokens, int position, CommandParameters params)
      throws CalendarOperationException {
    if (position >= tokens.length) {
      throw new CalendarOperationException(Constants.MISSING_LOCATION);
    }
    int[] posWrapper = new int[]{position};
    try {
      params.location = extractValue(tokens, posWrapper);
    } catch (IllegalArgumentException e) {
      throw new CalendarOperationException(e.getMessage());
    }
    return posWrapper[0];
  }

  /**
   * Validates that the necessary event properties have been provided.
   *
   * @param params the CommandParameters object containing event details
   * @return an error message if a required property is missing, or null
   */
  private String validateEventProperties(CommandParameters params) {
    if (params.eventName == null) {
      return Constants.MISSING_EVENT_NAME;
    }
    if (params.startDateTime == null) {
      return Constants.MISSING_START_DATE;
    }
    if (params.endDateTime == null) {
      return Constants.MISSING_END_DATE;
    }
    if (params.isPrivate == null) {
      params.isPrivate = false;
    }
    return null;
  }

  /**
   * Creates an event single or recurring based on the parsed command parameters.
   *
   * @param params the CommandParameters object containing event details
   * @return pass if the event creation is successful, fail or an error message otherwise
   */
  private String createEventBasedOnParameters(CommandParameters params) {
    try {
      boolean result;
      if (params.isRecurring) {
        result = createRecurringEvent(params.eventName, params.startDateTime, params.endDateTime,
            params.weekDays, params.occurrences, params.recurrenceUntil, params.description,
            params.location, params.isPrivate);
      } else {
        result = createSingleEvent(params.eventName, params.startDateTime, params.endDateTime,
            params.description, params.location, params.isPrivate);
      }
      return result ? Constants.EVENT_SUCCESSFUL : Constants.NO_ACTIVE_CALENDAR;
    } catch (Exception e) {
      return e.getMessage();
    }
  }

  /**
   * Creates a single calendar event.
   *
   * @param eventName     the name of the event
   * @param startDateTime the start date and time of the event
   * @param endDateTime   the end date and time of the event
   * @param description   the event description
   * @param location      the event location
   * @param isPrivate     whether the event is private
   * @return true if the event was added successfully or false otherwise
   */
  private boolean createSingleEvent(String eventName, LocalDateTime startDateTime,
      LocalDateTime endDateTime, String description, String location, boolean isPrivate) {
    IEvent singleEvent = new SingleEvent(eventName, startDateTime, endDateTime, description,
        location, isPrivate);
    ICalendar activeCalendar = iCalendarManager.getActiveCalendar();
    if (activeCalendar == null) {
      return false;
    }
    return activeCalendar.addEvent(singleEvent, false);
  }

  /**
   * Creates a recurring calendar event.
   *
   * @param eventName        the name of the event
   * @param startDateTime    the start date and time of the first event occurrence
   * @param endDateTime      the end date and time of the first event occurrence
   * @param weekDays         a string representing the weekdays on which the event recurs
   * @param occurrencesInInt the number of times the event should recur
   * @param recurrenceUntil  the date until which the event recurs
   * @param description      the event description
   * @param location         the event location
   * @param isPrivate        whether the event is private
   * @return true if the recurring event was added successfully or false otherwise
   */
  private boolean createRecurringEvent(String eventName, LocalDateTime startDateTime,
      LocalDateTime endDateTime, String weekDays, int occurrencesInInt,
      LocalDateTime recurrenceUntil,
      String description, String location, boolean isPrivate) {
    ICalendar activeCalendar = iCalendarManager.getActiveCalendar();
    if (activeCalendar == null) {
      throw new CalendarOperationException("No Active Calendar");
    }
    return activeCalendar.addRecurringEvent(eventName, startDateTime, endDateTime, weekDays,
        occurrencesInInt, recurrenceUntil,
        description, location, isPrivate);
  }
}
