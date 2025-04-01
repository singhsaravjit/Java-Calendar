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

public class CSVImporter implements IImporter{

  public static final DateTimeFormatter FORMAT_24 = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm")
      .withResolverStyle(ResolverStyle.STRICT);

  public static final DateTimeFormatter FORMAT_12 = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'hh:mm a")
      .withResolverStyle(ResolverStyle.STRICT);

  private LocalDateTime parseDateTime(String dateStr, String timeStr) {
    // Replace "/" with "-" in the date string.
    String formattedDate = dateStr.trim().replace("/", "-");
    String combined = formattedDate + "T" + timeStr.trim();
    // Check if the combined string contains AM or PM (case-insensitive).
    if (combined.toUpperCase().contains("AM") || combined.toUpperCase().contains("PM")) {
      return LocalDateTime.parse(combined, FORMAT_12);
    } else {
      return LocalDateTime.parse(combined, FORMAT_24);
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
          String allDay = tokens[5].trim();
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
