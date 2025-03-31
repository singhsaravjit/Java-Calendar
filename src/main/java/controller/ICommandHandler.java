package controller;

/**
 * This interface represents a handler for each command type. Several classes will implement this
 * interface and parse the given tokens(command) and return a result message or an error message
 * based on what the command does.
 */
public interface ICommandHandler {

  /**
   * Reads and processes the user command, then returns either success message or an error message.
   *
   * @param tokens the CommandParameters object containing edit command details.
   * @return String indicating the result pass or fail.
   */
  String handleCommand(String[] tokens);

}
