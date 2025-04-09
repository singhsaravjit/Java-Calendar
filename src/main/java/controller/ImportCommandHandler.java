package controller;


import importer.CSVImporter;
import importer.IImporter;
import model.ICalendar;
import model.ICalendarManager;
import util.Constants;

public class ImportCommandHandler implements ICommandHandler{

  private final ICalendarManager calendarManager;
  private final IImporter importer;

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
    // Concatenate remaining tokens in case the filename has spaces.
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
