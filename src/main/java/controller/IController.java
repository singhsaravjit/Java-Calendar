package controller;

/**
 * An interface for a controller that processes user commands. This interface defines the contract
 * for handling user input commands in the application. Implementations of this interface are
 * expected to parse and process input strings and produce corresponding output responses.
 */
public interface IController {

  /**
   * Processes the given user command and returns a result. This method takes a command string,
   * processes it according to the application logic, and returns a response string. The response
   * can be a confirmation, an error message, or any other appropriate output based on the command.
   *
   * @param command the user input command to process
   * @return String representing the result of processing the command
   */
  String processInput(String command);
}