package controller;


import importer.CSVImporter;
import importer.IImporter;
import model.ICalendar;
import model.ICalendarManager;
import util.Constants;

/**
 * This class is used to handles the command to import a calendar.
 * This class processes an import command by reading tokens from the user input. It then calls the
 * calendar manager to import a calendar from a specified file.
 */
public class ImportCommandHandler implements ICommandHandler {

  private final ICalendarManager calendarManager;
  private final IImporter importer;

  /**
   * This constructor is used to create an ImportCommandHandler.
   * @param calendarManager the calendar manager that handles calendar operations.
   */
  public ImportCommandHandler(ICalendarManager calendarManager) {
    this.calendarManager = calendarManager;
    this.importer = new CSVImporter();
  }

  @Override
  public String handleCommand(String[] tokens) {
    if (tokens.length < 3) {
      return "Error: Missing filename for import.";
    }
    if (!tokens[1].equalsIgnoreCase("cal")) {
      return Constants.UNEXPECTED_KEYWORD + tokens[1];
    }
    StringBuilder fileNameBuilder = new StringBuilder();
    for (int i = 2; i < tokens.length; i++) {
      fileNameBuilder.append(tokens[i]).append(" ");
    }
    String fileName = fileNameBuilder.toString().trim();
    ICalendar activeCalendar = calendarManager.getActiveCalendar();
    if (activeCalendar == null) {
      return Constants.NO_ACTIVE_CALENDAR;
    }
    return importer.importCalendar(activeCalendar, fileName);
  }
}
