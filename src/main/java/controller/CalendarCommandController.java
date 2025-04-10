package controller;

import java.util.HashMap;
import java.util.Map;
import model.ICalendarManager;
import util.Constants;

/**
 * The CalendarController class processes user commands to work on calendar. This controller
 * supports creating, editing, printing, exporting events and checking the calendar busy status. It
 * extends the AbstractCalendarController class and provide calendar operations to an instance of
 * ICalendarController.
 */
public class CalendarCommandController extends AbstractCalendarController {

  private final Map<String, ICommandHandler> commandHandler;

  /**
   * This constructor is used to initialize a new CalendarController and sets up a map that is of
   * CommandHandler. Each command word such as "create", "edit", or "print" is mapped to a handler
   * that uses the given calendar manager to perform its operations.
   *
   * @param iCalendarManager the manager that we initialize based on the command entered by the
   *                         user.
   */
  public CalendarCommandController(ICalendarManager iCalendarManager) {
    super(iCalendarManager);
    commandHandler = new HashMap<>();
    commandHandler.put("create", new CreateCommandHandler(this));
    commandHandler.put("edit", new EditCommandHandler(this));
    commandHandler.put("print", new PrintCommandHandler(this));
    commandHandler.put("export", new ExportCommandHandler(iCalendarManager));
    commandHandler.put("show", new ShowCommandHandler(this));
    commandHandler.put("use", new UseCommandHandler(this));
    commandHandler.put("copy", new CopyCommandHandler(this));
    commandHandler.put("import", new ImportCommandHandler(iCalendarManager));

  }

  /**
   * Processes a given user command and returns the result. The method parsed the command string and
   * perform processing based on the command type create, edit, print, export and show.
   *
   * @param command the user input command to process
   * @return String representing the outcome of the command execution
   */
  @Override
  public String processInput(String command) {
    String commandWithoutWhiteSpace = command.trim();
    if (commandWithoutWhiteSpace.isEmpty()) {
      return Constants.COMMAND_ABSENT;
    }
    String[] tokens = command.trim().split("\\s+");
    String commandType = tokens[0].toLowerCase();
    ICommandHandler handler = commandHandler.get(commandType);
    if (handler == null) {
      throw new IllegalArgumentException("Invalid command type: " + commandType);
    }
    return handler.handleCommand(tokens);
  }
}
