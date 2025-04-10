package view;

import controller.ICalendarController;
import java.io.IOException;
import java.util.Scanner;

/**
 * A headless mode implementation of the calendar view that reads commands from a file and processes
 * them via the CalendarController.
 */
public class HeadlessCalendarView implements ICalendarView {

  private final ICalendarController controller;
  private final Readable in;
  private final Appendable out;

  /**
   * Constructs a HeadlessCalendarView with the specified controller, command file, and output
   * stream.
   *
   * @param controller the calendar controller responsible for processing commands
   * @param in         the name of the file containing commands to execute
   * @param out        the output stream where responses are printed
   */
  public HeadlessCalendarView(ICalendarController controller, Readable in, Appendable out) {
    this.controller = controller;
    this.in = in;
    this.out = out;
  }

  @Override
  public void input() {
    Scanner reader = new Scanner(in);
    while (reader.hasNextLine()) {
      String command = reader.nextLine().trim();
      if (command.equalsIgnoreCase("exit")) {
        break;
      }
      if (command.isEmpty()) {
        continue;
      }
      try {
        String result = controller.processInput(command);
        out.append(result).append("\n");
      } catch (Exception e) {
        try {
          out.append("Error: ").append(e.getMessage()).append("\n");
        } catch (IOException ioE) {
          System.err.println("Could not write error message: " + ioE.getMessage());
        }
        break;
      }
    }
  }
}
