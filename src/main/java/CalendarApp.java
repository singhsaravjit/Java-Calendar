import controller.CalendarFeaturesImpl;
import controller.Features;
import controller.IController;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.io.Reader;
import controller.CalendarController;
import model.CalendarManager;
import model.ICalendarManager;
import view.ICalendarView;
import view.InteractiveCalendarView;
import view.HeadlessCalendarView;
import view.SwingCalendarView;

/**
 * The main entry point for the Calendar application. Allows users to select between Interactive ,
 * Headless  and GUI modes.
 */
public class CalendarApp {

  /**
   * The main entry point for the Calendar application.
   *
   * @param args Command-line arguments.
   */
  public static void main(String[] args) {
    ICalendarManager manager = new CalendarManager();
    IController controller = new CalendarController(manager);
    Features features = new CalendarFeaturesImpl(manager);
    ICalendarView calendarView;

    if (args.length == 0) {
      System.out.println("Error: No arguments provided. Use --headless <file> or --interactive.");
      System.exit(1);
    }
    if(args[0].equalsIgnoreCase("--mode")) {
      if (args[1].equalsIgnoreCase("headless")) {
        if (args.length != 3) {
          System.out.println("Usage: --headless <path-of-script-file>");
          System.exit(1);
        }
        String filePath = args[2];
        try (Reader fileReader = new FileReader(filePath)) {
          System.out.println("Headless Mode Selected");
          calendarView = new HeadlessCalendarView(controller, fileReader, System.out);
          calendarView.input();
        } catch (Exception e) {
          System.out.println("Error opening file: " + e.getMessage());
        }
      } else if (args[1].equalsIgnoreCase("interactive")) {
        System.out.println("Interactive Mode Selected. Type your commands (or 'exit' to quit):");
        Reader consoleReader = new InputStreamReader(System.in);
        calendarView = new InteractiveCalendarView(controller, consoleReader, System.out);
        calendarView.input();
      }
    }else if ("--gui".equalsIgnoreCase(args[0])) {
      javax.swing.SwingUtilities.invokeLater(() -> {
        new SwingCalendarView(features);
      });
    }else {
      System.out.println("Invalid argument. Use --headless <file> or --interactive.");
      System.exit(1);
    }
  }
}