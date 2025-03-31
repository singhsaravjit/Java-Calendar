package controller;

import exporter.CSVExporter;
import exporter.IExporter;
import model.ICalendar;
import model.ICalendarManager;
import util.Constants;

/**
 * This class is used to handles the "export" command, which exports the active calendar to a csv
 * file. As of now, it uses a CSVExporter to produce a CSV file of all events. In the future, any
 * other types of file can also be exported.
 */
public class ExportCommandHandler implements ICommandHandler {

  private final ICalendarManager iCalendarManager;
  private final IExporter exporter;

  /**
   * This constructor is used to initialize an ExportCommandHandler that uses the calendar manager
   * to find the active calendar, and a CSVExporter to write calendar data to a file.
   *
   * @param iCalendarManager represents the manager that is used to find the active calendar and do
   *                         call the respective method for exporting a calendar.
   */
  public ExportCommandHandler(ICalendarManager iCalendarManager) {
    this.iCalendarManager = iCalendarManager;
    this.exporter = new CSVExporter();
  }

  /**
   * This method is used to process the "export cal command to export the calendar. It checks for a
   * valid file name, and also checks if there is an active calendar or not, and then calls the
   * exporter to export the calendar events.
   *
   * @param tokens represents the command entered by user as an array of string.
   * @return String indicating the result pass or fail
   */
  @Override
  public String handleCommand(String[] tokens) {
    int position = 1;
    if (tokens.length <= position || !tokens[position].equalsIgnoreCase("cal")) {
      return Constants.MISSING_CAL;
    }
    position++;
    if (tokens.length <= position) {
      return Constants.MISSING_FILE_NAME;
    }
    String fileName = tokens[position];
    ICalendar activeCalendar = iCalendarManager.getActiveCalendar();
    if (activeCalendar == null) {
      return Constants.NO_ACTIVE_CALENDAR;
    }
    return exporter.exportCalendar(activeCalendar, fileName);
  }
}
