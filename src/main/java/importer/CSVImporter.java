package importer;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import model.ICalendar;
import model.IEvent;
import model.SingleEvent;

/**
 * This class implements the IImporter interface and here we are importing the calendar with all of
 * its events from a CSV file.
 */
public class CSVImporter implements IImporter {

  public static final DateTimeFormatter FORMAT_ISO = DateTimeFormatter.ofPattern(
          "uuuu-MM-dd'T'HH:mm")
      .withResolverStyle(ResolverStyle.STRICT);

  public static final DateTimeFormatter FORMAT_EXPORT = DateTimeFormatter.ofPattern(
          "MM/dd/uuuu'T'HH:mm")
      .withResolverStyle(ResolverStyle.STRICT);

  public static final DateTimeFormatter FORMAT_EXPORT_AMPM = DateTimeFormatter.ofPattern(
          "MM/dd/uuuu'T'hh:mm a")
      .withResolverStyle(ResolverStyle.STRICT);

  private LocalDateTime parseDateTime(String dateStr, String timeStr) {
    String trimmedDate = dateStr.trim();
    String trimmedTime = timeStr.trim();
    String combined = trimmedDate + "T" + trimmedTime;
    if (combined.startsWith("\uFEFF")) {
      combined = combined.substring(1).trim();
    }
    if (trimmedDate.contains("/")) {
      if (trimmedTime.toUpperCase().contains("AM") || trimmedTime.toUpperCase().contains("PM")) {
        return LocalDateTime.parse(combined, FORMAT_EXPORT_AMPM);
      } else {
        return LocalDateTime.parse(combined, FORMAT_EXPORT);
      }
    } else {
      return LocalDateTime.parse(combined, FORMAT_ISO);
    }
  }

  @Override
  public String importCalendar(ICalendar calendar, String fileName) {
    List<String> errors = new ArrayList<>();
    int importedCount = 0;
    try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
      String header = br.readLine();
      if (header == null) {
        return "Error: Empty file.";
      }
      String line;
      while ((line = br.readLine()) != null) {
        try {
          String[] tokens = line.split(",");
          if (tokens.length < 9) {
            errors.add("Insufficient data in line: " + line);
            continue;
          }
          String subject = removeEnclosingQuotes(tokens[0]);
          String startDateStr = removeEnclosingQuotes(tokens[1]);
          String startTimeStr = removeEnclosingQuotes(tokens[2]);
          String endDateStr = removeEnclosingQuotes(tokens[3]);
          String endTimeStr = removeEnclosingQuotes(tokens[4]);
          String description = removeEnclosingQuotes(tokens[6]);
          String location = removeEnclosingQuotes(tokens[7]);
          String isPrivateStr = removeEnclosingQuotes(tokens[8]);

          LocalDateTime startDateTime = parseDateTime(startDateStr, startTimeStr);
          LocalDateTime endDateTime = parseDateTime(endDateStr, endTimeStr);
          boolean isPrivate = Boolean.parseBoolean(isPrivateStr);

          IEvent event = new SingleEvent(subject, startDateTime, endDateTime, description, location,
              isPrivate);
          boolean added = calendar.addEvent(event, false);
          if (!added) {
            errors.add("Conflict when adding event: " + subject);
          } else {
            importedCount++;
          }
        } catch (Exception ex) {
          errors.add("Error parsing line: " + line + " (" + ex.getMessage() + ")");
        }
      }
    } catch (Exception e) {
      return "Error reading file: " + e.getMessage();
    }
    StringBuilder result = new StringBuilder();
    result.append("Imported ").append(importedCount).append(" events.");
    if (!errors.isEmpty()) {
      result.append(" Some errors occurred:\n");
      for (String error : errors) {
        result.append(error).append("\n");
      }
    }
    return result.toString();
  }

  /**
   * This helper method is used to remove the enclosing quotes from the given string.
   *
   * @param token represents entered input string
   * @return the string without enclosing quotes.
   */
  private String removeEnclosingQuotes(String token) {
    token = token.trim();
    if (token.startsWith("\"") && token.endsWith("\"") && token.length() >= 2) {
      return token.substring(1, token.length() - 1);
    }
    return token;
  }

}
