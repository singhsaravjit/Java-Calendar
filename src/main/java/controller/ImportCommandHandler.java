package controller;

import model.ICalendarManager;
import util.Constants;

public class ImportCommandHandler implements ICommandHandler{

  private final ICalendarManager calendarManager;

  public ImportCommandHandler(ICalendarManager calendarManager) {
    this.calendarManager = calendarManager;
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
    try {
      return calendarManager.importCalendar(fileName);
    } catch (Exception e) {
      return "Error during import: " + e.getMessage();
    }
  }
}
