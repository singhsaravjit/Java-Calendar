package util;

/**
 * This class contains all the constant strings used for command validation, error messages, and
 * success messages. This constants file makes sure that we have all the messages in one place which
 * can be edited moving forward.
 */
public class Constants {

  public static String COMMAND_ABSENT = "Empty command";
  public static String UNEXPECTED_KEYWORD = "Unexpected keyword: Not allowed";
  public static String START_TIME_MISSING = "Start Time is missing";
  public static String UNSUPPORTED_FORMAT = "Format not supported for date time component";
  public static String TO_ABSENT = "Missing 'to' keyword";
  public static String END_TIME_MISSING = "Missing End Date after 'to' keyword";
  public static String MISSING_DATE_ALL_DAY = "Missing date for all-day event";
  public static String MISSING_WEEKDAYS = "Missing recurring weekdays";
  public static String MISSING_FOR_UNTIL = "For or Until is missing for recurring events";
  public static String INVALID_TYPE = "Invalid type for recurrence";
  public static String MISSING_RECURRENCE_NUMBER = "Missing number of recurrences";
  public static String MISSING_TIMES = "Missing 'times' keyword after number of recurrences";
  public static String MISSING_END_RECURRENCE = "Missing recurrences end date time";
  public static String MISSING_DESCRIPTION = "Description is missing";
  public static String MISSING_LOCATION = "Location is missing";
  public static String MISSING_EVENT_NAME = "No Event name giving";
  public static String MISSING_START_DATE = "Start Date is missing";
  public static String MISSING_END_DATE = "End Date is missing";
  public static String EVENT_SUCCESSFUL = "Event Created Successfully";
  public static String EVENT_EDIT_SUCCESSFUL = "Event Updated Successfully";
  public static String EVENT_EDIT_UNSUCCESSFUL = "Event can not be updated";
  public static String EVENT_COPY_SUCCESSFUL = "Copied event successfully";
  public static String EVENT_COPY_UNSUCCESSFUL_SINGLE = "Error copying single event: ";
  public static String EVENT_COPY_UNSUCCESSFUL_MULTIPLE = "  Error copying events on day: ";
  public static String CREATE_CALENDAR_SUCCESSFUL_ = "Calendar created";
  public static String UPDATE_CALENDAR_SUCCESSFUL = "Calendar updated successfully.";
  public static String TRUE_FALSE = "True or False is required for public/private";
  public static String SINGLE_EVENT_UPDATE_ERROR = "Single event update requires 'from' and 'to' "
      + "times";
  public static String MISSING_EVENT_PRINT = "Events after print is required";
  public static String MISSING__PRINT_TYPE = "Missing print type: on or from";
  public static String MISSING_CAL = "Cal after export is required";
  public static String MISSING_FILE_NAME = "Missing file name";
  public static String MISSING_STATUS = "Status after show is required";
  public static String MISSING_ON_STATUS = "On after status is required";
  public static String USER_BUSY = "User is busy";
  public static String USER_AVAILABLE = "User is available";
  public static String MISSING_QUOTES = "Missing closing quote for value";
  public static String INVALID_PRINT_TYPE = "Error: Unknown print type. Use 'on' or 'from'";
  public static String MISSING_DATE_PRINT = "Error: Missing date for 'print events on";
  public static String NO_ACTIVE_CALENDAR = "Error: No Active Calendar found";
  public static String MISSING_EVENT_COPY = "Error: Missing 'event' or 'events' after '";
  public static String INVALID_COPY = "Error: Invalid copy type: ";
  public static String MISSING_ON_COPY = "Error: Missing 'on' after event name";
  public static String MISSING_DATE_ON_COPY = "Error: Missing date/time after 'on'";
  public static String MISSING_TARGET = "Missing '--target' keyword";
  public static String MISSING_TARGET_CALENDAR = "Missing target calendar name after '--target'";
  public static String MISSING_DATE_TO_COPY = "Missing new date/time after 'to'";
  public static String INVALID_COPY_EVENTS_TYPE = "Invalid copy events type, 'ON' or 'BETWEEN' "
      + "expected";
  public static String MISSING_TO = "Missing 'to' keyword";
  public static String MISSING_DATE_BETWEEN_COPY = "Error: Missing date/time after 'between'";
  public static String MISSING_AND_BETWEEN_COPY = "Missing 'and' after start date in 'copy events"
      + " between'";
  public static String MISSING_TARGET_DATE = "Missing target date after target calendar name";
  public static String MISSING_EVENT_CALENDAR_KEYWORD = "Missing keyword 'event/calendar' after "
      + "create";
  public static String INVALID_KEYWORD_AFTER_CREATE = "Invalid keyword after create";
  public static String MISSING_CALENDAR_NAME = "Error: Calendar name missing";
  public static String MISSING_TIMEZONE = "Error: Timezone is missing";
  public static String CALENDAR_NAME_REQUIRED = "Calendar name is required to create calendar";
  public static String TIMEZONE_REQUIRED = "Time zone is required to create calendar";
  public static String OCCURRENCES_NEGATIVE_ZERO = "Occurrences must be greater than 0";
  public static String MISSING_KEYWORD_AFTER_EDIT = "Missing keyword 'event/events/calendar'"
      + " after edit";
  public static String INVALID_KEYWORD_AFTER_EDIT = "Invalid keyword after edit";
  public static String MISSING_PROPERTY = "Error: Missing property value after --property";
  public static String MISSING_NEW_VALUE = "Error: Missing new value for edit";
  public static String MISSING_ARGUMENTS_EDIT = "Missing arguments for edit calendar command";
  public static String CALENDAR_MISSING = "Calendar is missing in use command";
  public static String MISSING_NAME_KEYWORD = "Error: Missing --name keyword";
  public static String USING_CALENDAR = "Now using calendar: ";
  public static String TRUE = "TRUE";
  public static String FALSE = "FALSE";
  public static String ALLOWED_WEEKDAYS = "MTWRFSU";
  public static String NO_TARGET_CALENDAR = "Target calendar does not exist:";
  public static String START_DATE_AFTER_END_DATE = "Start date should be before end date";
  public static String START_TIME_AFTER_END_TIME = "Start time must be before end time";
  public static String CONFLICT_EVENTS = "Conflict with existing event";
  public static final int MAX_DISPLAY = 2;

}
