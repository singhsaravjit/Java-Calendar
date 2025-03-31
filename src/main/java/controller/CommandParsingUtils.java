package controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import util.Constants;

/**
 * This utility class is used here to help parsing the command tokens. It has all the properties
 * which will be used to pare the input command to validate it and process it. This class will also
 * contain the common method that can be used across several controllers classes. It also provides
 * some parameters for date/time format that can be used for input parsing date.
 */
public class CommandParsingUtils {

  /**
   * This variable is used to strict the date-time format as (yyyy-MM-dd'T'HH:mm) which will be used
   * for commands that require both date and time. Example: 2025-03-24T11:11.
   */
  public static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm")
      .withResolverStyle(ResolverStyle.STRICT);
  /**
   * This variable is used to strict the date format as (yyyy-MM-dd) which will be used for commands
   * that require only date. Example: 2025-03-24.
   */
  public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd")
      .withResolverStyle(ResolverStyle.STRICT);

  /**
   * This is an inner static class that holds all the parameter fields that are needed when parsing
   * different command types.
   */
  public static class CommandParameters {

    boolean autoDecline = false;
    String eventName = null;
    LocalDateTime startDateTime = null;
    LocalDateTime endDateTime = null;
    boolean isRecurring = false;
    String weekDays = null;
    int occurrences = -1;
    LocalDateTime recurrenceUntil = null;
    String description = "";
    String location = "";
    Boolean isPrivate = null;
    String commandType = null;
    String targetType = null;
    String property = null;
    String startTimeStr = null;
    String endTimeStr = null;
    String updatedValue = null;
    String printResult = null;
  }

  /**
   * Constructor is used here to initialize a new CommandParameters object with default values.
   *
   * @return a new CommandParameters instance.
   */
  public static CommandParameters initializeParameters() {
    return new CommandParameters();
  }

  /**
   * This helper method is used to extracts a value token from the given tokens array, this is used
   * to handle the quotes if they are present. If a token starts with a quote, this method continues
   * until it finds the matching ending quote. It also updates the position array to move past the
   * extracted value.
   *
   * @param tokens tokens the array of command tokens
   * @param pos    represents a single element array that tracks the current index in tokens.
   * @return the extracted value as a String
   */
  static String extractValue(String[] tokens, int[] pos) {
    int position = pos[0];
    String token = tokens[position];
    String value;
    if (token.startsWith("\"")) {
      if (token.endsWith("\"") && token.length() > 1) {
        value = token.substring(1, token.length() - 1).trim();
        pos[0] = position + 1;
        return value;
      } else {
        StringBuilder builder = new StringBuilder();
        builder.append(token.substring(1));
        position++;
        while (position < tokens.length && !tokens[position].endsWith("\"")) {
          builder.append(" ");
          builder.append(tokens[position]);
          position++;
        }
        if (position >= tokens.length) {
          throw new IllegalArgumentException(Constants.MISSING_QUOTES);
        }
        String lastToken = tokens[position];
        builder.append(" ");
        builder.append(lastToken.substring(0, lastToken.length() - 1));
        value = builder.toString().trim();
        pos[0] = position + 1;
        return value;
      }
    } else {
      value = token.trim();
      pos[0] = position + 1;
      return value;
    }
  }
}
