import controller.CalendarFeaturesController;
import controller.ICalendarController;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.io.Reader;
import controller.CalendarCommandController;
import model.CalendarManager;
import model.ICalendarManager;
import view.ICalendarView;
import view.InteractiveCalendarView;
import view.HeadlessCalendarView;
import view.SwingCalendarView;

import static javax.swing.SwingUtilities.invokeLater;

/**
 * The main entry point for the Calendar application. Allows users to select between Interactive,
 * Headless and GUI modes.
 */
public class CalendarApp {

  /**
   * The main entry point for the Calendar application.
   *
   * @param args Command-line arguments.
   */
  public static void main(String[] args) {
    ICalendarManager manager = new CalendarManager();
    ICalendarController controller = new CalendarCommandController(manager);
    ICalendarController uiController = new CalendarFeaturesController(manager);
    ICalendarView calendarView;

    if (args.length == 0) {
      invokeLater(() -> new SwingCalendarView(uiController));
    } else if (args[0].equalsIgnoreCase("--mode")) {
      if (args.length < 2) {
        System.out.println("Usage: --mode <headless|interactive> [<script-file>]");
        System.exit(1);
      }
      String mode = args[1].toLowerCase();
      switch (mode) {
        case "headless":
          if (args.length != 3) {
            System.out.println("Usage: --mode headless <path-of-script-file>");
            System.exit(1);
          }
          String filePath = args[2];
          try (Reader fileReader = new FileReader(filePath)) {
            System.out.println("Headless Mode Selected");
            calendarView = new HeadlessCalendarView(controller, fileReader, System.out);
            calendarView.input();
          } catch (Exception e) {
            System.out.println("Error opening file: " + e.getMessage());
            System.exit(1);
          }
          break;
        case "interactive":
          if (args.length != 2) {
            System.out.println("Usage: --mode interactive");
            System.exit(1);
          }
          System.out.println("Interactive Mode Selected. Type your commands (or 'exit' to quit):");
          Reader consoleReader = new InputStreamReader(System.in);
          calendarView = new InteractiveCalendarView(controller, consoleReader, System.out);
          calendarView.input();
          break;
        default:
          System.out.println("Invalid mode. Please use either 'headless' or 'interactive'.");
          System.out.println("Usage: --mode headless <path-of-script-file> or --mode interactive");
          System.exit(1);
      }
    } else {
      System.out.println("Invalid argument. Use --mode headless <file> or --mode interactive "
          + "or leave it empty for GUI");
      System.exit(1);
    }
  }
}
