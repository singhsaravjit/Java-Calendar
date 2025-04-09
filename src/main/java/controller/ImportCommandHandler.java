package controller;

import model.ICalendarManager;
import util.Constants;

/**
 * This class is used to handles the command to import a calendar.
 * This class processes an import command by reading tokens from the user input. It then calls the
 * calendar manager to import a calendar from a specified file.
 */
public class ImportCommandHandler implements ICommandHandler {

  private final ICalendarManager calendarManager;

  /**
   * This constructor is used to create an ImportCommandHandler.
   * @param calendarManager the calendar manager that handles calendar operations.
   */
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
    StringBuilder fileNameBuilder = new StringBuilder();
    for (int i = 2; i < tokens.length; i++) {
      fileNameBuilder.append(tokens[i]).append(" ");
    }
    String fileName = fileNameBuilder.toString().trim();
    return calendarManager.importCalendar(fileName);
  }
}
