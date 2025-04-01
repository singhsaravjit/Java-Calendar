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

public class CSVImporter implements IImporter {

  // Formatter for ISO format (e.g., "2025-04-01T12:12")
  public static final DateTimeFormatter FORMAT_ISO = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm")
      .withResolverStyle(ResolverStyle.STRICT);

  // Formatter for export file format using 24-hour clock (e.g., "04/01/2025T12:12")
  public static final DateTimeFormatter FORMAT_EXPORT = DateTimeFormatter.ofPattern("MM/dd/uuuu'T'HH:mm")
      .withResolverStyle(ResolverStyle.STRICT);

  // Formatter for export file format using 12-hour clock with AM/PM (e.g., "04/01/2025T12:12 PM")
  public static final DateTimeFormatter FORMAT_EXPORT_AMPM = DateTimeFormatter.ofPattern("MM/dd/uuuu'T'hh:mm a")
      .withResolverStyle(ResolverStyle.STRICT);

  /**
   * Helper method to parse a LocalDateTime from a date string and a time string.
   * <p>
   * If the date string contains "/" then it assumes the export format. It further checks if the
   * time string contains "AM" or "PM" (ignoring case) and uses the appropriate formatter.
   * </p>
   *
   * @param dateStr the date string from CSV.
   * @param timeStr the time string from CSV.
   * @return the parsed LocalDateTime.
   */
  private LocalDateTime parseDateTime(String dateStr, String timeStr) {
    String trimmedDate = dateStr.trim();
    String trimmedTime = timeStr.trim();
    String combined = trimmedDate + "T" + trimmedTime;
    // Remove BOM if present.
    if (combined.startsWith("\uFEFF")) {
      combined = combined.substring(1).trim();
    }
    if (trimmedDate.contains("/")) { // using export format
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
          String subject = tokens[0].trim();
          String startDateStr = tokens[1].trim();
          String startTimeStr = tokens[2].trim();
          String endDateStr = tokens[3].trim();
          String endTimeStr = tokens[4].trim();
          String allDay = tokens[5].trim(); // (not used in current implementation)
          String description = tokens[6].trim();
          String location = tokens[7].trim();
          String isPrivateStr = tokens[8].trim();

          LocalDateTime startDateTime = parseDateTime(startDateStr, startTimeStr);
          LocalDateTime endDateTime = parseDateTime(endDateStr, endTimeStr);
          boolean isPrivate = Boolean.parseBoolean(isPrivateStr);

          IEvent event = new SingleEvent(subject, startDateTime, endDateTime, description, location, isPrivate);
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
}
