package exporter;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import model.ICalendar;
import model.IEvent;

/**
 * This class implements the IExported interface and here we are exporting the calendar with all of
 * its events into a CSV file.
 */
public class CSVExporter implements IExporter {

  @Override
  public String exportCalendar(ICalendar calendar, String fileName) {
    StringBuilder sb = new StringBuilder();
    sb.append(
        "Subject,Start Date,Start Time,End Date,End Time,All Day Event,"
            + "Description,Location,Private\n");
    for (IEvent e : calendar.getAllEvents()) {
      sb.append(e.toCSV()).append("\n");
    }
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
      writer.write(sb.toString());
    } catch (IOException ex) {
      return "Error exporting calendar: " + ex.getMessage();
    }
    return new java.io.File(fileName).getAbsolutePath();
  }
}
