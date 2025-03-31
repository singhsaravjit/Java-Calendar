import controller.IController;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Scanner;
import controller.CalendarController;
import model.CalendarManager;
import model.ICalendarManager;
import view.ICalendarView;
import view.InteractiveCalendarView;
import view.HeadlessCalendarView;

/**
 * The main entry point for the Calendar application. Allows users to select between Interactive and
 * Headless modes.
 */
public class CalendarApp {

  /**
   * The main method that initializes the calendar application and prompts the user to select a mode
   * of operation.
   *
   * @param args Command-line arguments.
   */
  public static void main(String[] args) {
    ICalendarManager manager = new CalendarManager();
    IController controller = new CalendarController(manager);
    ICalendarView calendarView;
    Scanner scanner = new Scanner(System.in);

    while (true) {
      System.out.println("Select mode: [1] Interactive, [2] Headless");
      String mode = scanner.nextLine().trim();

      if ("2".equals(mode) || mode.equalsIgnoreCase("headless")) {
        System.out.println("Headless Mode Selected");
        System.out.println("Enter command file name:");
        String absolutePath = "src/";
        String filePath = scanner.nextLine().trim();
        try (Reader fileReader = new FileReader(absolutePath + filePath)) {
          calendarView = new HeadlessCalendarView(controller, fileReader, System.out);
          calendarView.input();
        } catch (Exception e) {
          System.out.println("Error opening file: " + e.getMessage());
        }
        break;
      } else if ("1".equals(mode) || mode.equalsIgnoreCase("interactive")) {
        System.out.println("Interactive Mode Selected. Type your commands (or 'exit' to quit):");
        Reader consoleReader = new InputStreamReader(System.in);
        calendarView = new InteractiveCalendarView(controller, consoleReader, System.out);
        calendarView.input();
        break;
      } else {
        System.out.println("Invalid selection - Enter again");
      }
    }
    scanner.close();
  }
}
