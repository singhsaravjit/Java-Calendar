package importer;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.ICalendar;
import model.IEvent;
import model.SingleEvent;

public class CSVImporter implements IImporter{

  private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
  private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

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
          String subject = tokens[0].trim();
          String startDateStr = tokens[1].trim();
          String startTimeStr = tokens[2].trim();
          String endDateStr = tokens[3].trim();
          String endTimeStr = tokens[4].trim();
          String allDay = tokens[5].trim();
          String description = tokens[6].trim();
          String location = tokens[7].trim();
          String isPrivateStr = tokens[8].trim();
          LocalDateTime startDateTime = LocalDateTime.parse(startDateStr + "T" + startTimeStr,
              DateTimeFormatter.ISO_LOCAL_DATE_TIME);
          LocalDateTime endDateTime = LocalDateTime.parse(endDateStr + "T" + endTimeStr,
              DateTimeFormatter.ISO_LOCAL_DATE_TIME);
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
