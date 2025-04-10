package view;

import controller.ICalendarController;
import java.io.IOException;
import java.util.Scanner;

/**
 * This class represents an interactive console-based view for the calendar application. It allows
 * users to enter commands and receive responses from the CalendarController.
 */
public class InteractiveCalendarView implements ICalendarView {

  private final ICalendarController controller;
  private final Appendable out;
  private final Readable in;

  /**
   * Constructs an InteractiveCalendarView with the given controller, input stream, and output
   * stream.
   *
   * @param controller the calendar controller responsible for processing user commands
   * @param in         the input stream from which user input is read
   * @param out        the output stream where responses are printed
   */
  public InteractiveCalendarView(ICalendarController controller, Readable in, Appendable out) {
    this.controller = controller;
    this.in = in;
    this.out = out;
  }

  @Override
  public void input() {
    Scanner scanner = new Scanner(in);
    while (true) {
      if (!scanner.hasNextLine()) {
        break;
      }
      String input = scanner.nextLine();
      if (input.equalsIgnoreCase("exit")) {
        break;
      }
      try {
        String result = controller.processInput(input);
        out.append(result).append("\n");
      } catch (Exception e) {
        try {
          out.append(e.getMessage()).append("\n");
        } catch (IOException ex) {
          System.err.println("Could not write error message: " + ex.getMessage());
        }
      }
    }
  }
}

