import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Paths;
import controller.ICalendarController;
import model.CalendarManager;
import model.ICalendarManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import controller.CalendarCommandController;
import org.junit.rules.TemporaryFolder;
import util.Constants;
import view.HeadlessCalendarView;
import view.ICalendarView;
import view.InteractiveCalendarView;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * This test class is used to test the various functionality of the Calendar, ensures that various
 * user inputs in an interactive calendar system or headless system are handled correctly, covering
 * scenarios for valid and invalid commands. This test cases validate error handling, checks which
 * command is being entered, and missing input scenarios to make sure that calendar application
 * works properly. Also, print the events for the user for the specific date range, and returns if
 * the user is busy or available for the particular time.
 */
public class CalendarControllerTest {

  ICalendarView calendarView;

  @Rule
  public TemporaryFolder tempFolder = new TemporaryFolder();

  private File testFile;

  @Before
  public void setUp() throws Exception {
    testFile = tempFolder.newFile("testExport.csv");
  }

  @After
  public void after() {
    if (new File("calendar.csv").exists()) {
      new File("calendar.csv").delete();
    }
  }

  @Test
  public void testEmptyCommand() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Empty command";
    String output = testCommand("   \nexit\n", expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testInvalidCommand() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Invalid command type: invalidcommand";
    String output = testCommand("invalidcommand\nexit\n", expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidMissingEvent() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Missing keyword 'event/calendar' after create";
    String output = testCommand("create\nexit\n", expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));

  }

  @Test
  public void testCreateInvalidMissingEventName() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "No Event name giving";
    String output = testCommand("create event\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidWrongKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Invalid keyword after create";
    String output = testCommand("create something\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidMissingEventNameAutoDecline() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "No Event name giving";
    String output = testCommand("create event --autoDecline\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidMissingQuotes() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Missing closing quote for value";
    String output = testCommand("create event --autoDecline \"event name\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidMissingTo() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Missing 'to' keyword";
    String output = testCommand("create event \"Team Meeting\" from"
            + " 2025-03-10T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidMissingToBeforeUntil() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Missing 'to' keyword";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 until"
            + " 2025-03-10T13:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidMissingEndTime() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Missing End Date after 'to' keyword";
    String output = testCommand("create event \"Team Meeting\" from "
            + "2025-03-10T12:12 to\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidStartDateFormat() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Format not supported for date time component";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10 to 2025-03-10T13:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidEndDateFormat() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Format not supported for date time component";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateMissingAllDayDate() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Missing date for all-day event";
    String output = testCommand("create event \"Team Meeting\" "
            + "on\nexit\n",
        Constants.MISSING_DATE_ALL_DAY);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateAllDayDateExtraKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Unexpected keyword: Not allowed";
    String output = testCommand("create event \"Team Meeting\" on 2025-03-10 "
            + "invalid\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateMissingDaysAfterRepeat() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Missing recurring weekdays";
    String output = testCommand(
        "create event meeting from 2025-03-10T12:12 to 2025-03-10T12:12 "
            + "repeats\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateMissingNumberAfterFor() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Missing number of recurrences";
    String output = testCommand(
        "create event meeting from 2025-03-10T12:12 to 2025-03-10T12:12 "
            + "repeats MT for\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateMissingTimeAfterRepeat() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n"
        + "Missing 'times' keyword after number of recurrences";
    String output = testCommand(
        "create event meeting from 2025-03-10T12:12 to 2025-03-10T12:12 "
            + "repeats MT for 2\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCreateUntilWithoutRepeats() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Unexpected keyword: Not allowed";
    String output = testCommand(
        "create event meeting from 2025-03-10T12:12 to 2025-03-10T12:12 until"
            + " 2025-04-12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateSuccessfulAllDayEvent() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Team Meeting', start=2025-03-10T00:00, end=2025-03-11T00:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand("create event \"Team Meeting\" on"
            + " 2025-03-10T00:00\n"
            + "print events from 2025-01-01T12:12 to 2025-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains("Event Created Successfully"));
  }

  @Test
  public void testCreateSuccessfulAllDayEventAndPrint() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "- Event [subject='Team Meeting', start=2025-03-10T00:00, end=2025-03-11T00:00,"
        + " description='', location='', isPrivate=false]";
    String output = testCommand("create event \"Team Meeting\" on"
            + " 2025-03-10T00:00\n" +
            "print events from 2025-03-09T00:00 to 2025-03-15T00:00\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains("Event Created Successfully"));
  }

  @Test
  public void testCreateSuccessfulEventAutoDecline() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Team Meeting', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event --autoDecline \"Team Meeting\" from 2025-03-10T12:12 to"
            + " 2025-03-10T13:12\nprint events from 2025-01-01T12:12 to 2025-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateSuccessfulAllDayEventAutoDecline() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Lunch Break', start=2020-03-10T12:12, end=2020-03-11T00:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event --autoDecline \"Lunch Break\" on 2020-03-10T12:12\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidMissing() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Invalid command type: createe";
    String output = testCommand(
        "createe event --autoDecline \"Team Meeting\" from "
            + "2025-03-10T12:12 to 2025-03-10T13:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidMultiWordWithoutQuotes() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Unexpected keyword: Not allowed";
    String output = testCommand(
        "create event Team Meeting from 2025-03-10T12:12 to "
            + "2025-03-10T13:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventNameWithQuotes() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Team Meeting', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventNameWithQuotesAndPrint() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "- Event [subject='Team Meeting', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12\n" +
            "print events on 2025-03-10\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidMissingFrom() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Unexpected keyword: Not allowed";
    String output = testCommand(
        "create event \"Team Meeting\" 2025-03-10T12:12 to 2025-03-10T13:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidMissingStartDate() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Format not supported for date time component";
    String output = testCommand("create event \"Team Meeting\" from to "
            + "2025-03-10T13:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidMissingToKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Missing 'to' keyword";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 "
            + "2025-03-10T13:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidMissingEndTimeAfterTo() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Missing End Date after 'to' keyword";
    String output = testCommand("create event \"Team Meeting\" from "
            + "2025-03-10T12:12 to\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidDateTimeFormatWrongSeparator() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Format not supported for date time component";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025/03/10T12:12 to "
            + "2025-03-10T13:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidDateTimeFormatMissingDigit() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Format not supported for date time component";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:1 to "
            + "2025-03-10T13:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidDateTimeFormatWrongTime() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Format not supported for date time component";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T25:12 to "
            + "2025-03-10T26:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidDateTimeFormatFebruary() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Format not supported for date time component";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-02-30T12:12 to "
            + "2025-02-30T13:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidDateTimeFormatMarchDays() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Format not supported for date time component";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-32T12:12 to "
            + "2025-03-32T13:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidDateTimeFormatAprilDays() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Format not supported for date time component";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-04-31T12:12 to "
            + "2025-04-31T13:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventNameKeyword() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='from', start=2025-03-10T12:12, end=2025-03-10T13:12, description='', "
        + "location='', isPrivate=false]";
    String output = testCommand(
        "create event \"from\" from 2025-03-10T12:12 to"
            + " 2025-03-10T13:12\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventAutoDecline() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Conflict Event', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event --autoDecline \"Conflict Event\" from "
            + "2025-03-10T12:12 to 2025-03-10T13:12\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidSingleWordEventName() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Meeting', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event Meeting from 2025-03-10T12:12 to"
            + " 2025-03-10T13:12\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidSingleWordEventNameAndPrint() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "- Event [subject='Meeting', start=2025-03-10T12:12, end=2025-03-10T13:12,"
        + " description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event Meeting from 2025-03-10T12:12 to"
            + " 2025-03-10T13:12\n" +
            "print events on 2025-03-10\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventNameSpace() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Team Sync Meeting', start=2025-03-10T09:00, end=2025-03-10T10:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Team  Sync Meeting\" from 2025-03-10T09:00 "
            + "to 2025-03-10T10:00\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventDescription() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Client Call', start=2025-03-10T14:00, end=2025-03-10T15:00, "
        + "description='Discuss_contract', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Client Call\" from 2025-03-10T14:00 to "
            + "2025-03-10T15:00 description Discuss_contract\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventLocation() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Client Call', start=2025-03-10T14:00, end=2025-03-10T15:00, "
        + "description='', location='ConferenceRoom_1', isPrivate=false]";
    String output = testCommand(
        "create event \"Client Call\" from 2025-03-10T14:00 to "
            + "2025-03-10T15:00 location ConferenceRoom_1\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventDescriptionLocation() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Client Call', start=2025-03-10T14:00, end=2025-03-10T15:00, "
        + "description='Contract_review', location='Office_5', isPrivate=false]";
    String output = testCommand(
        "create event \"Client Call\" from 2025-03-10T14:00 to"
            + " 2025-03-10T15:00 description Contract_review location Office_5\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventPrivate() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Board Meeting', start=2025-03-10T09:00, end=2025-03-10T11:00, "
        + "description='', location='', isPrivate=true]";
    String output = testCommand(
        "create event \"Board Meeting\" from 2025-03-10T09:00 to "
            + "2025-03-10T11:00 private\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventPublic() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Board Meeting', start=2025-03-10T09:00, end=2025-03-10T11:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Board Meeting\" from 2025-03-10T09:00 to "
            + "2025-03-10T11:00 public\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidRecurrenceEventRepeatsTimes() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Weekly Sync', start=2023-03-13T12:12, end=2023-03-13T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Sync', start=2023-03-14T12:12, end=2023-03-14T13:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event --autoDecline \"Weekly Sync\" from "
            + "2023-03-10T12:12 to 2023-03-10T13:12 repeats MTW for 2 times\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidRecurrenceEventRepeatsUntil() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Weekly Sync', start=2022-03-14T12:12, end=2022-03-14T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Sync', start=2022-03-15T12:12, end=2022-03-15T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Sync', start=2022-03-16T12:12, end=2022-03-16T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Sync', start=2022-03-21T12:12, end=2022-03-21T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Sync', start=2022-03-22T12:12, end=2022-03-22T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Sync', start=2022-03-23T12:12, end=2022-03-23T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Sync', start=2022-03-28T12:12, end=2022-03-28T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Sync', start=2022-03-29T12:12, end=2022-03-29T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Sync', start=2022-03-30T12:12, end=2022-03-30T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Sync', start=2022-04-04T12:12, end=2022-04-04T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Sync', start=2022-04-05T12:12, end=2022-04-05T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Sync', start=2022-04-06T12:12, end=2022-04-06T13:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Weekly Sync\" from 2022-03-10T12:12 to "
            + "2022-03-10T13:12 repeats MTW until 2022-04-10\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidForUntilMissing() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "For or Until is missing for recurring events";
    String output = testCommand(
        "create event \"Weekly Sync\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 repeats MTW\n"
            + "exit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidTypeForRecurrence() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Invalid type for recurrence\n"
        + "No events found between 2010-01-01T12:12 and 2030-12-12T12:12";
    String output = testCommand(
        "create event \"Weekly Sync\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 repeats MTW during 2025-04-10T12:12\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidNumberForRecurrence() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "For input string: \"abc\"\n"
        + "No events found between 2010-01-01T12:12 and 2030-12-12T12:12";
    String output = testCommand(
        "create event \"Weekly Sync\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 repeats MTW for abc\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidRecurringAllDayEvent() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Daily Standup', start=2021-03-10T09:00, end=2021-03-11T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Standup', start=2021-03-11T09:00, end=2021-03-12T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Standup', start=2021-03-12T09:00, end=2021-03-13T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Standup', start=2021-03-15T09:00, end=2021-03-16T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Standup', start=2021-03-16T09:00, end=2021-03-17T00:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Daily Standup\" on 2021-03-10T09:00 repeats MTWRF "
            + "for 5 times\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCreateValidRecurringEventLocationPublic() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Sprint Review', start=2025-03-14T14:00, end=2025-03-14T15:00, "
        + "description='', location='Room_101', isPrivate=false]\n"
        + "- Event [subject='Sprint Review', start=2025-03-21T14:00, end=2025-03-21T15:00, "
        + "description='', location='Room_101', isPrivate=false]\n"
        + "- Event [subject='Sprint Review', start=2025-03-28T14:00, end=2025-03-28T15:00, "
        + "description='', location='Room_101', isPrivate=false]\n"
        + "- Event [subject='Sprint Review', start=2025-04-04T14:00, end=2025-04-04T15:00, "
        + "description='', location='Room_101', isPrivate=false]";
    String output = testCommand(
        "create event \"Sprint Review\" from 2025-03-10T14:00 to "
            + "2025-03-10T15:00 repeats F until 2025-04-10 location Room_101 public\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidRecurringEventWithBigName() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Quarterly Strategy Meeting', start=2025-03-11T09:00, "
        + "end=2025-03-11T11:00, description='', location='', isPrivate=false]\n"
        + "- Event [subject='Quarterly Strategy Meeting', start=2025-03-13T09:00, "
        + "end=2025-03-13T11:00, description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event --autoDecline \"Quarterly Strategy Meeting\" "
            + "from 2025-03-10T09:00 to 2025-03-10T11:00 repeats TR for 2 times\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventMixedOrderParameters() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Team Outing', start=2025-03-10T16:00, end=2025-03-10T18:00, "
        + "description='Fun_day', location='Park', isPrivate=false]";
    String output = testCommand(
        "create event \"Team Outing\" from 2025-03-10T16:00 to"
            + " 2025-03-10T18:00 location Park description Fun_day public\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidEventDescriptionMissing() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Description is missing";
    String output = testCommand(
        "create event \"Team Outing\" from 2025-03-10T16:00 to "
            + "2025-03-10T18:00 description\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidEventLocationMissing() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Location is missing";
    String output = testCommand(
        "create event \"Team Outing\" from 2025-03-10T16:00 to "
            + "2025-03-10T18:00 location\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidEventUnknownKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Unexpected keyword: Not allowed";
    String output = testCommand(
        "create event \"Brainstorm\" from 2025-03-10T10:00 to "
            + "2025-03-10T11:00 extra\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventCaseNotSensitive() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Daily Update', start=2019-03-10T09:00, end=2019-03-10T09:15, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event --autodecline \"Daily Update\" from "
            + "2019-03-10T09:00 to 2019-03-10T09:15\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidEventNameMissingNoSpace() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Invalid keyword after create";
    String output = testCommand("create "
            + "event\"FaultyEvent\"from2025-03-10T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidEventRecurrenceType() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Invalid type for recurrence";
    String output = testCommand(
        "create event \"Weekly Check\" from 2025-03-10T10:00 to "
            + "2025-03-10T11:00 repeats for 3\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidWeekdaysRecurrence() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Invalid weekday character: X";
    String output = testCommand(
        "create event \"Weekly Check\" from 2025-03-10T10:00 to "
            + "2025-03-10T11:00 repeats MTWXYZ for 2 times\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventWithExtraParameter() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Annual General Meeting', start=2025-03-10T09:00, "
        + "end=2025-03-10T12:00, "
        + "description='Company-wide meeting', location='Main Auditorium', isPrivate=true]";
    String output = testCommand(
        "create event \"Annual General Meeting\" from 2025-03-10T09:00 "
            + "to 2025-03-10T12:00 description \"Company-wide meeting\" "
            + "location \"Main Auditorium\" private\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventWithUntil() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Daily Check-in', start=2025-05-12T00:00, end=2025-05-13T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-13T00:00, end=2025-05-14T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-14T00:00, end=2025-05-15T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-15T00:00, end=2025-05-16T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-16T00:00, end=2025-05-17T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-19T00:00, end=2025-05-20T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-20T00:00, end=2025-05-21T00:00,"
        + " description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-21T00:00, end=2025-05-22T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-22T00:00, end=2025-05-23T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-23T00:00, end=2025-05-24T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-26T00:00, end=2025-05-27T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-27T00:00, end=2025-05-28T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-28T00:00, end=2025-05-29T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-29T00:00, end=2025-05-30T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-05-30T00:00, end=2025-05-31T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-06-02T00:00, end=2025-06-03T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-06-03T00:00, end=2025-06-04T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-06-04T00:00, end=2025-06-05T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-06-05T00:00, end=2025-06-06T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-06-06T00:00, end=2025-06-07T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-06-09T00:00, end=2025-06-10T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-06-10T00:00, end=2025-06-11T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-06-11T00:00, end=2025-06-12T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-06-12T00:00, end=2025-06-13T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-06-13T00:00, end=2025-06-14T00:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Daily Check-in', start=2025-06-16T00:00, end=2025-06-17T00:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Daily Check-in\" on 2025-05-10 repeats MTWRF "
            + "until 2025-06-15\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidEventNameWithDescriptionAsName() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Unexpected keyword: Not allowed";
    String output = testCommand(
        "create event description \"Annual General Meeting\" from"
            + " 2025-03-10T09:00 to 2025-03-10T12:00\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidLocationAsName() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='location', start=2025-03-10T09:00, end=2025-03-10T12:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event location from 2025-03-10T09:00 to 2025-03-10T12:00\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventRepeatsAsName() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='repeats', start=2025-03-10T09:00, end=2025-03-10T12:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event repeats from 2025-03-10T09:00 to 2025-03-10T12:00\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventNameAsPublic() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='public', start=2025-03-10T09:00, end=2025-03-10T12:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event public from 2025-03-10T09:00 to 2025-03-10T12:00\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateValidEventNameAsPrivate() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='private', start=2025-03-10T09:00, end=2025-03-10T12:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event private from 2025-03-10T09:00 to 2025-03-10T12:00\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateEventWithConflict() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Conflict with existing event\n"
        + "- Event [subject='Team Meeting', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]";
    String createMultipleEvents =
        "create event --autoDecline \"Team Meeting\" from 2025-03-10T12:12 to 2025-03-10T13:12\n" +
            "create event --autoDecline \"Overlapping Meeting\" from 2025-03-10T12:30 to "
            + "2025-03-10T13:30\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\n"
            + "exit\n";
    String output = testCommand(createMultipleEvents, expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateDuplicateEvent() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Conflict with existing event\n"
        + "- Event [subject='Team Meeting', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]";
    String createDuplicateEvents =
        "create event --autoDecline \"Team Meeting\" from 2025-03-10T12:12 to 2025-03-10T13:12\n" +
            "create event --autoDecline \"Team Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\n"
            + "exit\n";
    String output = testCommand(createDuplicateEvents, expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventName() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Kickoff', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to 2025-03-10T13:12\n" +
            "edit event name \"Team Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 with \"Project Kickoff\"\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventNameWithSingleAndRecursiveEvent() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "Event Created Successfully\n"
        + "Event Updated Successfully";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to 2025-03-10T13:12\n" +
            "create event \"Team Meeting\" from 2025-03-10T10:12 to "
            + "2025-03-10T11:12 repeats M for 2 times\n"
            +
            "edit events name \"Team Meeting\" \"Team Updated\"\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventNameWithSingleAndRecursiveEventAndPrint() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='Team Updated', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='Team Updated', start=2025-03-10T10:12, end=2025-03-10T11:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to 2025-03-10T13:12\n" +
            "create event \"Team Meeting\" from 2025-03-10T10:12 to "
            + "2025-03-10T11:12 repeats M for 2 times\n"
            +
            "edit events name \"Team Meeting\" \"Team Updated\"\n" +
            "print events from 2025-03-10T10:12 to 2025-03-10T16:12\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventRepeatsWithSingleAndRecursiveEvent() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Team Meeting', start=2025-03-10T10:12, end=2025-03-10T11:12, "
        + "description='', location='', isPrivate=false]\n"
        + "\n"
        + "Event Created Successfully\n"
        + "Invalid weekday character: 3\n"
        + "- Event [subject='Team Meeting', start=2025-03-10T10:12, end=2025-03-10T11:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand("create event \"Team Meeting\" from"
            + " 2025-03-10T10:12 to "
            + "2025-03-10T11:12 repeats M for 1 times\n" +
            "print events from 2025-03-10T10:12 to 2025-04-10T10:12\n"
            + "create event \"Team Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12\n" +
            "edit events repeats \"Team Meeting\" 3 \n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventRepeatsWithSingleAndRecursiveEvent2() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Team Meeting', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-03-10T10:12, end=2025-03-10T11:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-03-11T10:12, end=2025-03-11T11:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to 2025-03-10T13:12\n" +
            "create event \"Team Meeting\" from 2025-03-10T10:12 to"
            + " 2025-03-10T11:12 repeats MTW for 2 times\n"
            +
            "edit events repeats \"Team Meeting\" MTU \n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateAfterExit() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "Event Created Successfully\n"
        + "Event Updated Successfully";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to 2025-03-10T13:12\n" +
            "create event \"Team Meeting\" from 2025-03-10T10:12 to"
            + " 2025-03-10T11:12 repeats MTW for 2 times\n"
            +
            "edit events repeats \"Team Meeting\" MTU \nexit\n"
            + "create calendar --name test --timezone Asia/Kolkata",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditEventMissingEvent() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n"
        + "Event Created Successfully\nMissing keyword 'event/events/calendar' after edit";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to 2025-03-10T13:12\n" +
            "edit\nexit\n",
        "Calendar created\n" +
            "Now using calendar: testCalendar\n"
            + "Event Created Successfully\nMissing keyword 'event/events/calendar' after edit");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventRepeatsFor() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Kickoff', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-03-11T12:12, end=2025-03-11T13:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to"
            + " 2025-03-10T13:12 repeats MTW for 2 times\n"
            +
            "edit event name \"Team Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 with \"Project Kickoff\"\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventRepeatsUntil() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Kickoff', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-03-11T12:12, end=2025-03-11T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-03-17T12:12, end=2025-03-17T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-03-18T12:12, end=2025-03-18T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-03-24T12:12, end=2025-03-24T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-03-25T12:12, end=2025-03-25T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-03-31T12:12, end=2025-03-31T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-04-01T12:12, end=2025-04-01T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-04-07T12:12, end=2025-04-07T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-04-08T12:12, end=2025-04-08T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-04-14T12:12, end=2025-04-14T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-04-15T12:12, end=2025-04-15T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-04-21T12:12, end=2025-04-21T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-04-22T12:12, end=2025-04-22T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-04-28T12:12, end=2025-04-28T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-04-29T12:12, end=2025-04-29T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-05-05T12:12, end=2025-05-05T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-05-06T12:12, end=2025-05-06T13:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 repeats MT until 2025-05-10\n"
            +
            "edit event name \"Team Meeting\" from 2025-03-10T12:12 to"
            + " 2025-03-10T13:12 with \"Project Kickoff\"\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventRepeatsUntilSame() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='Team Meeting', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "\n"
        + "Event Updated Successfully";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 repeats MT until 2025-03-10\n"
            + "print events from 2025-01-01T12:12 to 2025-11-11T12:12\n"
            + "edit event name \"Team Meeting\" from 2025-03-10T12:12 to"
            + " 2025-03-10T13:12 with \"Project Kickoff\"\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventMissingStart() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "Start Date is missing";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to"
            + " 2025-03-10T13:12 repeats MT until 2025-05-10\n"
            +
            "edit event name \"Team Meeting\" from\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventMissingEnd() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "End Date is missing";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 repeats MT until 2025-05-10\n"
            +
            "edit event name \"Team Meeting\" from 2025-03-10T12:12 to\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventDescription() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Kickoff', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='Initial Agenda', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Project Kickoff\" from 2025-03-10T12:12 to"
            + ""
            + " 2025-03-10T13:12\n" +
            "edit event description \"Project Kickoff\" from 2025-03-10T12:12 to"
            + " 2025-03-10T13:12 with \"Initial Agenda\"\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventLocation() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Kickoff', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='Room101', isPrivate=false]";
    String output = testCommand(
        "create event \"Project Kickoff\" from 2025-03-10T12:12 "
            + "to 2025-03-10T13:12\n" +
            "edit event location \"Project Kickoff\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 with Room101\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventPrivate() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Kickoff', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=true]";
    String output = testCommand(
        "create event \"Project Kickoff\" from 2025-03-10T12:12 "
            + "to 2025-03-10T13:12\n" +
            "edit event private \"Project Kickoff\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 with true\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventStartTime() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Kickoff', start=2025-03-10T11:50, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Project Kickoff\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12\n" +
            "edit event from \"Project Kickoff\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 with 2025-03-10T11:50\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventEndTime() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Kickoff', start=2025-03-10T11:50, end=2025-03-10T13:30, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Project Kickoff\" from 2025-03-10T11:50 to "
            + "2025-03-10T13:12\n" +
            "edit event to \"Project Kickoff\" from 2025-03-10T11:50 to "
            + "2025-03-10T13:12 with 2025-03-10T13:30\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventDescAfterNameChange() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Launch', start=2025-03-10T11:50, end=2025-03-10T13:30, "
        + "description='Launch Agenda', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Project Launch\" from 2025-03-10T11:50 to "
            + "2025-03-10T13:30\n" +
            "edit event description \"Project Launch\" from 2025-03-10T11:50 to "
            + "2025-03-10T13:30 with \"Launch Agenda\"\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventLocWithQuotes() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Launch', start=2025-03-10T11:50, end=2025-03-10T13:30, "
        + "description='', location='Main Conference Room', isPrivate=false]";
    String output = testCommand(
        "create event \"Project Launch\" from 2025-03-10T11:50 to "
            + "2025-03-10T13:30\n" +
            "edit event location \"Project Launch\" from 2025-03-10T11:50 to "
            + "2025-03-10T13:30 with \"Main Conference Room\"\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventPubFalse() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Launch', start=2025-03-10T11:50, end=2025-03-10T13:30, "
        + "description='', location='', isPrivate=true]";
    String output = testCommand(
        "create event \"Project Launch\" from 2025-03-10T11:50 to "
            + "2025-03-10T13:30\n" +
            "edit event public \"Project Launch\" from 2025-03-10T11:50 to "
            + "2025-03-10T13:30 with false\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testBulkEditEventsName() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Launch Bulk', start=2025-03-10T11:50, end=2025-03-10T13:30, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Project Launch\" "
            + "from 2025-03-10T11:50 to 2025-03-10T13:30\n" +
            "edit events name \"Project Launch\" from 2025-03-10T11:50"
            + " with \"Project Launch Bulk\"\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testBulkEditEventsDesc() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Launch Bulk', start=2025-03-10T11:50, end=2025-03-10T13:30, "
        + "description='Updated Launch Agenda', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Project Launch Bulk\" from 2025-03-10T11:50 to "
            + "2025-03-10T13:30\n" +
            "edit events description \"Project Launch Bulk\" from 2025-03-10T11:50 "
            + "with \"Updated Launch Agenda\"\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testBulkEditEventsLoc() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Launch Bulk', start=2025-03-10T11:50, end=2025-03-10T13:30, "
        + "description='', location='Conference Room A', isPrivate=false]";
    String output = testCommand(
        "create event \"Project Launch Bulk\" from 2025-03-10T11:50 to "
            + "2025-03-10T13:30\n" +
            "edit events location \"Project Launch Bulk\" from 2025-03-10T11:50 with "
            + "\"Conference Room A\"\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testBulkEditEventsPub() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Launch Bulk', start=2025-03-10T11:50, end=2025-03-10T13:30, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Project Launch Bulk\" from 2025-03-10T11:50 to"
            + " 2025-03-10T13:30\n" +
            "edit events public \"Project Launch Bulk\" from 2025-03-10T11:50 with "
            + "true\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testBulkEditEventsStartTime() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "Event Updated Successfully";
    String output = testCommand(
        "create event \"Project Launch Bulk\" from 2025-03-10T11:50 to "
            + "2025-03-10T13:30\n" +
            "edit events from \"Project Launch Bulk\" from 2025-03-10T11:50 with "
            + "2025-03-10T11:45\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testBulkEditEventsEndTime() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Launch Bulk', start=2025-03-10T11:45, end=2025-03-10T13:45, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Project Launch Bulk\" from 2025-03-10T11:45 to "
            + "2025-03-10T13:30\n" +
            "edit events to \"Project Launch Bulk\" from 2025-03-10T11:45 with"
            + " 2025-03-10T13:45\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventAfterBulkEdit() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Project Launch Final', start=2025-03-10T11:45, end=2025-03-10T13:45, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Project Launch Bulk\" from 2025-03-10T11:45 to "
            + "2025-03-10T13:45\n" +
            "edit event name \"Project Launch Bulk\" from 2025-03-10T11:45 to "
            + "2025-03-10T13:45 with \"Project Launch Final\"\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testMissingEditKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Invalid command type: editt";
    String output = testCommand(
        "editt event name \"Team Meeting\" from 2025-03-10T12:12 "
            + "to 2025-03-10T13:12 with \"Project Kickoff\"\n"
            + "exit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventMissingEventOrEventsKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Invalid keyword after edit";
    String output = testCommand(
        "edit name \"Team Meeting\" from 2025-03-10T12:12 to"
            + " 2025-03-10T13:12 with \"Project Kickoff\"\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventInvalidTargetType() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Invalid keyword after edit";
    String output = testCommand(
        "edit eventt name \"Team Meeting\" from 2025-03-10T12:12 to"
            + " 2025-03-10T13:12 with \"Project Kickoff\"\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventMissingPropertyType() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event can not be updated";
    String output = testCommand(
        "edit event \"Team Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 with \"Project Kickoff\"\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventInvalidPropertyType() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event can not be updated";
    String output = testCommand(
        "edit event status \"Team Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 with \"confirmed\"\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventInvalidEditCommand() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Single event update requires 'from' and 'to' times";
    String output = testCommand(
        "edit event name from 2025-03-10T12:12 to 2025-03-10T13:12 "
            + "with \"Project Kickoff\"\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventInvalidEditMissingFrom() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Single event update requires 'from' and 'to' times";
    String output = testCommand(
        "edit event name \"Team Meeting\" 2025-03-10T12:12 to "
            + "2025-03-10T13:12 with \"Project Kickoff\"\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventInvalidEditMissingDate() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Single event update requires 'from' and 'to' times";
    String output = testCommand(
        "edit event name \"Team Meeting\" from to 2025-03-10T13:12"
            + " with \"Project Kickoff\"\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventInvalidStartTimeFormat() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Invalid format for start-date";
    String output = testCommand(
        "edit event name \"Team Meeting\" from 2025/03/10-12:12 to "
            + "2025-03-10T13:12 with \"Project Kickoff\"\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventMissingWithKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event can not be updated";
    String output = testCommand(
        "edit event name \"Team Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 \"Project Kickoff\"\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventInvalidPrivateValue() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "True or False is required for public/private";
    String output = testCommand(
        "create event \"Project Launch\" from 2025-03-10T11:50 to"
            + " 2025-03-10T13:30\n" +
            "edit event public \"Project Launch\" from 2025-03-10T11:50 to 2025-03-10T13:30"
            + " with maybe\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventEditEventNoEventPresent() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event can not be updated";
    String output = testCommand(
        "edit event name \"Non-Existent Meeting\" from 2025-03-10T12:12 to "
            + "2025-03-10T13:12 with \"Project Kickoff\"\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventWithConflict() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "Conflict with existing event";
    String output = testCommand(
        "create event \"Meeting 1\" from 2025-03-10T12:00 to 2025-03-10T13:00\n" +
            "create event \"Meeting 2\" from 2025-03-10T14:00 to 2025-03-10T15:00\n" +
            "edit event from \"Meeting 2\" from 2025-03-10T14:00 to 2025-03-10T15:00 with "
            + "2025-03-10T12:30\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventWithAutoDecline() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Meeting 1', start=2025-03-10T11:30, end=2025-03-10T13:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event --autoDecline \"Meeting 1\" from 2025-03-10T12:00 to "
            + "2025-03-10T13:00\n" +
            "edit event from \"Meeting 1\" from 2025-03-10T12:00 to 2025-03-10T13:00 with "
            + "2025-03-10T11:30\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventEndBeforeStartTime() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "End time must be after start time";
    String output = testCommand(
        "create event \"Meeting 1\" from 2025-03-10T12:00 to 2025-03-10T13:00\n" +
            "edit event to \"Meeting 1\" from 2025-03-10T12:00 to 2025-03-10T13:00 with "
            + "2025-03-10T11:30\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventUnexpectedKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "Unexpected keyword: Not allowedunexpected";
    String output = testCommand(
        "create event \"Meeting 1\" from 2025-03-10T12:00 to 2025-03-10T13:00\n" +
            "edit event name \"Meeting 1\" from 2025-03-10T12:00 to 2025-03-10T13:00 "
            + "with \"Updated Meeting\" unexpected\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventDateInvalidFormat() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "Invalid date/time format for 'from'";
    String output = testCommand(
        "create event \"Meeting 1\" from 2025-03-10T12:00 to 2025-03-10T13:00\n" +
            "edit event from \"Meeting 1\" from 2025-03-10T12:00 to 2025-03-10T13:00 with"
            + " 2025-02-30T11:30\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventInvalidTimeFormatWith() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "Invalid date/time format for 'from'";
    String output = testCommand(
        "create event \"Meeting 1\" from 2025-03-10T12:00 to 2025-03-10T13:00\n" +
            "edit event from \"Meeting 1\" from 2025-03-10T12:00 to 2025-03-10T13:00 with"
            + " 2025-03-10T25:30\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditEventInvalidTimeFormatWith2() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "Event has no occurrences";
    String output = testCommand(
        "create event test from 2025-03-10T12:00 to "
            + "2025-03-10T13:00 repeats M until 2025-03-30\n" +
            "edit events for test 2\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsOn() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "- Event [subject='meeting', start=2025-03-12T12:12, end=2025-03-12T13:14, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"meeting\" from 2025-03-12T12:12 to 2025-03-12T13:14\n" +
            "print events on 2025-03-12\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsInvalidMissingOnFrom() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "Missing print type: on or from";
    String output = testCommand(
        "create event \"meeting\" from 2025-03-12T12:12 to 2025-03-12T13:14\n" +
            "print events\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsInvalidMissingDate() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "Error: Missing date for 'print events on";
    String output = testCommand(
        "create event \"meeting\" from 2025-03-12T12:12 to 2025-03-12T13:14\n" +
            "print events on\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsInvalidNoEvents() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "No events found on 2025-04-15";
    String output = testCommand(
        "print events on 2025-04-15\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsInvalidDateFormat() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Error: Invalid date format. Expected yyyy-MM-dd.";
    String output = testCommand(
        "print events on 2025/04/15\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsMultipleEvents() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "- Event [subject='morning meeting', start=2025-03-12T09:00, end=2025-03-12T10:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='lunch break', start=2025-03-12T12:00, end=2025-03-12T13:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='afternoon meeting', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"morning meeting\" from "
            + "2025-03-12T09:00 to 2025-03-12T10:00\n" +
            "create event \"lunch break\" from 2025-03-12T12:00 to 2025-03-12T13:00\n" +
            "create event \"afternoon meeting\" from 2025-03-12T14:00 to 2025-03-12T15:00\n" +
            "print events on 2025-03-12\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsValidFromTo() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "- Event [subject='meeting', start=2025-03-12T12:12, end=2025-03-12T13:14, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"meeting\" from 2025-03-12T12:12 to 2025-03-12T13:14\n" +
            "print events from 2025-03-12T12:00 to 2025-03-12T14:00\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsInvalidNoEventsInRange() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n"
        + "No events found between 2025-04-15T10:00 and 2025-04-15T15:00";
    String output = testCommand(
        "print events from 2025-04-15T10:00 to 2025-04-15T15:00\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsInvalidStartDateFormat() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n"
        + "Error: Invalid date/time format. Expected yyyy-MM-dd'T'HH:mm.";
    String output = testCommand(
        "print events from 2025/04/15T10:00 to 2025-04-15T15:00\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsInvalidEndDateFormat() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n"
        + "Error: Invalid date/time format. Expected yyyy-MM-dd'T'HH:mm.";
    String output = testCommand(
        "print events from 2025-04-15T10:00 to 2025/04/15T15:00\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsInvalidMissingToKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Missing 'to' keyword";
    String output = testCommand(
        "print events from 2025-04-15T10:00\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsInvalidMissingEndDate() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "End Date is missing";
    String output = testCommand(
        "print events from 2025-04-15T10:00 to\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsInvalidMissingEventsInRange() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n"
        + "No events found between 2025-04-15T15:00 and 2025-04-15T16:00";
    String output = testCommand(
        "print events from 2025-04-15T15:00 to 2025-04-15T16:00\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsInvalidMissingPrintKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Invalid command type: prnt";
    String output = testCommand(
        "prnt events on 2025-03-12\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsInvalidMissingEventKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Events after print is required";
    String output = testCommand(
        "print evnts on 2025-03-12\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintEventsInvalidMissingPrinttype() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Error: Unknown print type. Use 'on' or 'from'";
    String output = testCommand(
        "print events something 2025-03-12\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintCaseInsensitivity() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n- Event [subject='meeting', "
        + "start=2025-03-12T12:12, end=2025-03-12T13:14, description='', location='', "
        + "isPrivate=false]";
    String output = testCommand(
        "create event \"meeting\" from 2025-03-12T12:12 to"
            + " 2025-03-12T13:14\n" +
            "PRINT EVENTS ON 2025-03-12\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowStatusBusy() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "User is busy\n"
        + "- Event [subject='meeting', start=2025-03-12T12:00, end=2025-03-12T14:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"meeting\" from 2025-03-12T12:00 to 2025-03-12T14:00\n" +
            "show status on 2025-03-12T13:00\n" +
            "print events from 2010-01-01T12:12 to 2030-12-12T12:12\n"
            + "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowStatusAvailable() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "User is available\n"
        + "- Event [subject='meeting', start=2025-03-12T12:00, end=2025-03-12T14:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"meeting\" from 2025-03-12T12:00 to 2025-03-12T14:00\n" +
            "show status on 2025-03-12T15:00\n" +
            "print events from 2010-01-01T12:12 to 2030-12-12T12:12\n"
            + "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowStatusAvailableNoEvents() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "User is available\n"
        + "No events found between 2010-01-01T12:12 and 2030-12-12T12:12";
    String output = testCommand(
        "show status on 2025-03-12T13:00\n" +
            "print events from 2010-01-01T12:12 to 2030-12-12T12:12\n"
            + "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowStatusExactlyAtStartTime() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "User is busy\n"
        + "- Event [subject='meeting', start=2025-03-12T12:00, end=2025-03-12T14:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"meeting\" from 2025-03-12T12:00 to 2025-03-12T14:00\n" +
            "show status on 2025-03-12T12:00\n" +
            "print events from 2010-01-01T12:12 to 2030-12-12T12:12\n"
            + "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowStatusExactlyAtEndTime() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "- Event [subject='meeting', start=2025-03-12T12:00, end=2025-03-12T14:00, "
        + "description='', location='', isPrivate=false]\n"
        + "\n"
        + "User is available";
    String output = testCommand(
        "create event \"meeting\" from 2025-03-12T12:00 to 2025-03-12T14:00\n" +
            "print events from 2010-01-01T12:12 to 2030-12-12T12:12\n"
            + "show status on 2025-03-12T14:00\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowStatusInvalidDateTimeFormat() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "User is available";
    String output = testCommand(
        "show status on 2025/03/12T13:00\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowStatusWithMultipleOverlappingEvents() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n"
        + "Event Created Successfully\nConflict with existing event\nUser is busy";
    String output = testCommand(
        "create event \"meeting 1\" from 2025-03-12T10:00 to 2025-03-12T12:00\n" +
            "create event \"meeting 2\" from 2025-03-12T11:30 to 2025-03-12T13:30\n" +
            "show status on 2025-03-12T11:45\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowStatusWithMultipleOverlappingEventsAndPrint() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "Conflict with existing event\n" +
        "User is busy\n" +
        "- Event [subject='meeting 1', start=2025-03-12T10:00, "
        + "end=2025-03-12T12:00, description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"meeting 1\" from 2025-03-12T10:00 to 2025-03-12T12:00\n" +
            "create event \"meeting 2\" from 2025-03-12T11:30 to 2025-03-12T13:30\n" +
            "show status on 2025-03-12T11:45\n" +
            "print events from 2025-03-12T09:00 to 2025-03-12T14:00\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowStatusBetweenEvents() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n"
        + "Event Created Successfully\nEvent Created Successfully\nUser is available";
    String output = testCommand(
        "create event \"meeting 1\" from 2025-03-12T10:00 to 2025-03-12T11:00\n" +
            "create event \"meeting 2\" from 2025-03-12T12:00 to 2025-03-12T13:00\n" +
            "show status on 2025-03-12T11:30\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowMissingShowKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Invalid command type: shw";
    String output = testCommand(
        "shw status on 2025-03-12T13:00\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowMissingStatusKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Status after show is required";
    String output = testCommand(
        "show stats on 2025-03-12T13:00\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowMissingOnKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "On after status is required";
    String output = testCommand(
        "show status at 2025-03-12T13:00\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowMissingDateTime() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Start Date is missing";
    String output = testCommand(
        "show status on\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowMissingStatus() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Status after show is required";
    String output = testCommand(
        "show\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowMissingOn() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "On after status is required";
    String output = testCommand(
        "show status\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowCaseInsensitivity() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "User is busy\n"
        + "- Event [subject='meeting', start=2025-03-12T12:00, end=2025-03-12T14:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"meeting\" from 2025-03-12T12:00 to 2025-03-12T14:00\n" +
            "SHOW STATUS ON 2025-03-12T13:00\n" +
            "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testImport() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Imported 10 events.\n" +
        "- Event [subject='Lab1', start=2025-04-08T09:00, end=2025-04-08T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Lab1', start=2025-04-15T09:00, end=2025-04-15T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Lab1', start=2025-04-22T09:00, end=2025-04-22T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Lab2', start=2025-04-03T09:00, end=2025-04-03T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Lab2', start=2025-04-10T09:00, end=2025-04-10T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Project Scrum', start=2025-04-07T09:00, end=2025-04-07T11:00, " +
        "description='', location='', isPrivate=false]\n" +
        "- Event [subject='Project Scrum', start=2025-04-14T09:00, end=2025-04-14T11:00, " +
        "description='', location='', isPrivate=false]\n" +
        "- Event [subject='Project Scrum', start=2025-04-21T09:00, end=2025-04-21T11:00, " +
        "description='', location='', isPrivate=false]\n" +
        "- Event [subject='Project Scrum', start=2025-04-28T09:00, end=2025-04-28T11:00, " +
        "description='', location='', isPrivate=false]";
    String output = testCommand(
        "import cal src/ImportedFile.csv\n" +
            "print events from 2025-04-01T10:00 to 2025-04-30T12:12\nexit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testImport2() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Error reading file: src\\UnknownFile.csv (The system cannot find the file specified)\n" +
        "No events found between 2025-04-01T10:00 and 2025-04-30T12:12";
    String output = testCommand(
        "import cal src/UnknownFile.csv\n" +
            "print events from 2025-04-01T10:00 to 2025-04-30T12:12\nexit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testImport3() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Error: Missing filename for import.\n" +
        "No events found between 2025-04-01T10:00 and 2025-04-30T12:12";
    String output = testCommand(
        "import  src/ImportedFile.csv\n" +
            "print events from 2025-04-01T10:00 to 2025-04-30T12:12\nexit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testImport4() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Unexpected keyword: Not allowedcals\n" +
        "No events found between 2025-04-01T10:00 and 2025-04-30T12:12";
    String output = testCommand(
        "import  cals src/ImportedFile.csv\n" +
            "print events from 2025-04-01T10:00 to 2025-04-30T12:12\nexit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testImport6() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Imported 10 events.\n" +
        "- Event [subject='Lab1', start=2025-04-08T09:00, end=2025-04-08T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Lab1', start=2025-04-15T09:00, end=2025-04-15T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Lab1', start=2025-04-22T09:00, end=2025-04-22T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Lab2', start=2025-04-03T09:00, end=2025-04-03T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Lab2', start=2025-04-10T09:00, end=2025-04-10T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Project Scrum', start=2025-04-07T09:00, end=2025-04-07T11:00, " +
        "description='', location='', isPrivate=false]\n" +
        "- Event [subject='Project Scrum', start=2025-04-14T09:00, end=2025-04-14T11:00, " +
        "description='', location='', isPrivate=false]\n" +
        "- Event [subject='Project Scrum', start=2025-04-21T09:00, end=2025-04-21T11:00, " +
        "description='', location='', isPrivate=false]\n" +
        "- Event [subject='Project Scrum', start=2025-04-28T09:00, end=2025-04-28T11:00, " +
        "description='', location='', isPrivate=false]";
    String output = testCommand(
        "import  cal src/ImportedFile2.csv\n" +
            "print events from 2025-04-01T10:00 to 2025-04-30T12:12\nexit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testImport7() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Imported 10 events.\n" +
        "- Event [subject='Lab1', start=2025-04-08T09:00, end=2025-04-08T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Lab1', start=2025-04-15T09:00, end=2025-04-15T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Lab1', start=2025-04-22T09:00, end=2025-04-22T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Lab2', start=2025-04-03T09:00, end=2025-04-03T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Lab2', start=2025-04-10T09:00, end=2025-04-10T10:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='Project Scrum', start=2025-04-07T09:00, end=2025-04-07T11:00, " +
        "description='', location='', isPrivate=false]\n" +
        "- Event [subject='Project Scrum', start=2025-04-14T09:00, end=2025-04-14T11:00, " +
        "description='', location='', isPrivate=false]\n" +
        "- Event [subject='Project Scrum', start=2025-04-21T09:00, end=2025-04-21T11:00, " +
        "description='', location='', isPrivate=false]\n" +
        "- Event [subject='Project Scrum', start=2025-04-28T09:00, end=2025-04-28T11:00, " +
        "description='', location='', isPrivate=false]";
    String output = testCommand(
        "import  cal src/ImportedFile3.csv\n" +
            "print events from 2025-04-01T10:00 to 2025-04-30T12:12\nexit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testExportEmptyCalendar() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully";
    String filename = testFile.getAbsolutePath();
    String output = testCommand(
        "export cal " + filename + "\n" +
            "exit\n",
        filename
    );
    assertTrue(testFile.exists());
    try {
      String content = new String(Files.readAllBytes(Paths.get(filename)));
      assertTrue(content.contains(
          "Subject,Start Date,Start Time,End Date,End Time,All Day Event,Description,"
              + "Location,Private"));
      assertEquals(1, content.split("\n").length);
    } catch (Exception e) {
      fail("Error reading export file: " + e.getMessage());
    }
  }

  @Test
  public void testExportWithEvents() {
    String filename = testFile.getAbsolutePath();
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" + filename;
    String output = testCommand(
        "create event \"Meeting\" from 2025-03-12T12:00 to 2025-03-12T13:00\n" +
            "create event \"Lunch\" from 2025-03-12T13:30 to 2025-03-12T14:30 "
            + "description \"Team lunch\"\n"
            +
            "export cal " + filename + "\n" +
            "exit\n",
        expected
    );
    assertTrue(testFile.exists());
    try {
      String content = new String(Files.readAllBytes(Paths.get(filename)));
      assertTrue(content.contains(
          "Subject,Start Date,Start Time,End Date,End Time,All Day Event,Description,"
              + "Location,Private"));
      assertTrue(content.contains("Meeting"));
      assertTrue(content.contains("Lunch"));
      assertTrue(content.contains("Team lunch"));
      assertEquals(3, content.split("\n").length);
    } catch (Exception e) {
      fail("Error reading export file: " + e.getMessage());
    }
  }

  @Test
  public void testExportWithAllEventProperties() {
    String filename = testFile.getAbsolutePath();
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" + filename;
    String output = testCommand(
        "create event \"Full Details Event\" from 2025-03-12T12:00 to"
            + " 2025-03-12T13:00 " +
            "description \"Detailed description\" location \"Conference Room\" private\n" +
            "export cal " + filename + "\n" +
            "exit\n",
        expected
    );
    assertTrue(testFile.exists());
    try {
      String content = new String(Files.readAllBytes(Paths.get(filename)));
      assertTrue(content.contains("Full Details Event"));
      assertTrue(content.contains("Detailed description"));
      assertTrue(content.contains("Conference Room"));
      assertTrue(content.contains("TRUE"));
    } catch (Exception e) {
      fail("Error reading export file: " + e.getMessage());
    }
  }

  @Test
  public void testExportWithInvalidFilePath() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "Error exporting calendar: \\invalid\\path\\file.csv (The system cannot find the "
        + "path specified)";
    String output = testCommand(
        "create event \"Test\" from 2025-03-12T12:00 to 2025-03-12T13:00\n" +
            "export cal /invalid/path/file.csv\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testExportMissingExportKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Invalid command type: exprt";
    String output = testCommand(
        "exprt cal test.csv\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testExportMissingCalKeyword() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Cal after export is required";
    String output = testCommand(
        "export calendar test.csv\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testExportMissingFilename() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Missing file name";
    String output = testCommand(
        "export cal\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testExportMissingCal() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Cal after export is required";
    String output = testCommand(
        "export\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testExportCaseInsensitivity() {
    String filename = testFile.getAbsolutePath();
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" + filename;
    String output = testCommand(
        "create event \"Meeting\" from 2025-03-12T12:00 to 2025-03-12T13:00\n" +
            "EXPORT CAL " + filename + "\n" +
            "exit\n",
        expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
    assertTrue(testFile.exists());
  }

  @Test
  public void testExportCaseWithFUllDayEvent() {
    String filename = testFile.getAbsolutePath();
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" + filename;
    String output = testCommand(
        "create event \"Meeting one\" from 2025-03-12T00:00 to 2025-03-12T23:59\n" +
            "EXPORT CAL " + filename + "\n" +
            "exit\n",
        expected
    );
    assertTrue(testFile.exists());
  }

  @Test
  public void testExportMultipleTimesOverwrites() {
    String filename = testFile.getAbsolutePath();
    String expected =
        "Calendar created\n" +
            "Now using calendar: testCalendar\n" + "Event Created Successfully\n" + filename
            + "\nEvent Created Successfully\n" + filename;
    String output = testCommand(
        "create event \"First Event\" from 2025-03-12T12:00 to 2025-03-12T13:00\n" +
            "export cal " + filename + "\n" +
            "create event \"Second Event\" from 2025-03-13T12:00 to 2025-03-13T13:00\n" +
            "export cal " + filename + "\n" +
            "exit\n",
        expected
    );
    assertTrue(testFile.exists());
    try {
      String content = new String(Files.readAllBytes(Paths.get(filename)));
      assertTrue(content.contains("First Event"));
      assertTrue(content.contains("Second Event"));
      assertEquals(3, content.split("\n").length);
    } catch (Exception e) {
      fail("Error reading export file: " + e.getMessage());
    }
  }

  @Test
  public void testExportWithAllDayEvent() {
    String filename = testFile.getAbsolutePath();
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" + filename;
    String output = testCommand(
        "create event \"Meeting\" from 2025-03-12T00:00 to 2025-03-12T23:59\n" +
            "export cal " + filename + "\n" +
            "exit\n",
        expected + filename
    );
    assertTrue(testFile.exists());
    try {
      String content = new String(Files.readAllBytes(Paths.get(filename)));
      assertTrue(content.contains("TRUE"));
    } catch (Exception e) {
      fail("Error reading export file: " + e.getMessage());
    }

  }

  @Test
  public void testCreateStartAndEndSameTime() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Start time must be before end time\n" +
        "Start time must be before end time\n" +
        "Event Created Successfully";
    String output = testCommand("create event test from 2025-03-05T10:00 to"
            + " 2025-02-02T11:00\n" +
            "create event test from 2025-03-05T10:00 to 2025-03-05T10:00\n" +
            "create event test from 2025-03-05T10:00 to 2025-03-05T10:01\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateInvalidRecursive() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "Conflict with existing event";
    String output = testCommand("create event test from 2025-03-14T10:00 to"
            + " 2025-03-14T11:00\n" +
            "create event test from 2025-03-13T10:00 to 2025-03-13T11:00 repeats F for 2 "
            + "times\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditInvalidStartTime() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "Invalid date format for 'from' time";
    String output = testCommand("create event test from 2025-03-14T10:00 to"
        + ""
        + " 2025-03-14T11:00\n" +
        "edit events from test from 2025-02-30T10:00 with 2025-03-14T10:00\nexit", expected
    );
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditValidStartTime() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='test', start=2025-03-14T09:00, end=2025-03-14T11:00, description='', "
        + "location='', isPrivate=false]";
    String output = testCommand("create event test from 2025-03-14T10:00 to"
            + " 2025-03-14T11:00\n" +
            "edit events from test from 2025-03-14T10:00 with 2025-03-14T09:00\n" +
            "print events from 2025-03-14T09:00 to 2025-03-14T11:00\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testInValidDay() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Duplicate weekday character: M";
    String output = testCommand(
        "create event test from 2025-03-14T10:00 to 2025-03-14T11:00 "
            + "repeats MM for 2 times\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testInValidDay3() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='test', start=2025-03-14T10:00, end=2025-03-14T12:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand("create event test from 2025-03-14T10:00 "
            + "to 2025-03-14T11:00\n" +
            "edit events to test 2025-03-14T12:00\n" +
            "print events on 2025-03-14\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testInValidDay2() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='test', start=2025-03-17T10:00, end=2025-03-17T11:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-18T10:00, end=2025-03-18T11:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event test from 2025-03-14T10:00 to 2025-03-14T11:00 "
            + "repeats M for 2 times\n" +
            "edit events repeats test MT\n" +
            "print events from 2025-03-14T10:00 to 2025-03-30T11:00\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditValidStartName() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='test1', start=2025-03-14T10:00, end=2025-03-14T11:00, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand("create event test from 2025-03-14T10:00 to "
            + "2025-03-14T11:00\n" +
            "edit events name test test1\n" +
            "print events on 2025-03-14\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditValidDescription() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='test', start=2025-03-14T10:00, end=2025-03-14T11:00, "
        + "description='newdescription', location='', isPrivate=false]";
    String output = testCommand("create event test from 2025-03-14T10:00 to"
            + " 2025-03-14T11:00\n" +
            "edit events description test newdescription\n" +
            "print events on 2025-03-14\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditValidLocation() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='test', start=2025-03-14T10:00, end=2025-03-14T11:00, description='', "
        + "location='boston', isPrivate=false]";
    String output = testCommand("create event test from 2025-03-14T10:00 to"
            + " 2025-03-14T11:00\n" +
            "edit events location test boston\n" +
            "print events on 2025-03-14\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditValidPublic() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='test', start=2025-03-14T10:00, end=2025-03-14T11:00, description='', "
        + "location='', isPrivate=true]";
    String output = testCommand("create event test from 2025-03-14T10:00 to "
            + "2025-03-14T11:00\n" +
            "edit events public test false\n" +
            "print events on 2025-03-14\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditValidPublic2() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "- Event [subject='test', start=2025-03-16T10:00, end=2025-03-16T11:00, "
        + "description='', location='', isPrivate=false]\n" +
        "- Event [subject='test', start=2025-03-23T10:00, end=2025-03-23T11:00,"
        + " description='', location='', isPrivate=false]\n" +
        "\n" +
        "Event has no recurrence until";
    String output = testCommand("create event test from 2025-03-14T10:00 to "
            + "2025-03-14T11:00 repeats U for 2 times\n" +
            "print events from 2025-03-01T10:00 to 2025-03-30T10:00\n" +
            "edit events until test 2025-03-28\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditValidPrivate() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='test', start=2025-03-14T10:00, end=2025-03-14T11:00, description='',"
        + " location='', isPrivate=true]";
    String output = testCommand("create event test from 2025-03-14T10:00 to"
            + " 2025-03-14T11:00\n" +
            "edit events private test true\n" +
            "print events on 2025-03-14\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditValidUntil() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        +
        "Event Updated Successfully\n"
        +
        "- Event [subject='test', start=2025-03-14T10:00, end=2025-03-14T11:00, description='',"
        + " location='', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-21T10:00, end=2025-03-21T11:00, description='', "
        + "location='', isPrivate=false]";
    String output = testCommand(
        "create event test from 2025-03-14T10:00 to 2025-03-14T11:00 repeats F until "
            + "2025-03-30\n" +
            "edit events until test 2025-03-22T12:12\n"
            +
            "print events from 2025-03-12T10:00 to 2025-03-30T10:00\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditValidUntil1() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "End date is before start date";
    String output = testCommand(
        "create event test from 2025-03-14T10:00 to 2025-03-14T11:00 repeats F until "
            + "2025-03-30\n" +
            "edit events until test 2025-03-22T12:12\n"
            +
            "print events from 2025-03-30T10:00 to  2025-03-12T10:00\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditNameAndPrint() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='NewTeam', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='NewDescri', location='NewLocation', isPrivate=true]";
    String output = testCommand(
        "create event Team from 2025-03-10T12:12 to 2025-03-10T13:12 "
            + "description desc location boston public\n"
            +
            "edit events name Team NewTeam\n"
            + "edit events description NewTeam NewDescri\n"
            + "edit events location NewTeam NewLocation\n"
            + "edit events private NewTeam true\n"
            + "print events on 2025-03-10\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditEventForGetId() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Team Meeting', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-03-10T13:14, end=2025-03-10T14:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Team Meeting', start=2025-03-11T13:14, end=2025-03-11T14:12, "
        + "description='', location='', isPrivate=false]";
    String output = testCommand(
        "create event \"Team Meeting\" from 2025-03-10T12:12 to 2025-03-10T13:12\n"
            +
            "create event \"Team Meeting\" from 2025-03-10T13:14 to 2025-03-10T14:12 repeats MT "
            + "for 2 times\n"
            +
            "edit events repeats \"Team Meeting\" MTU\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditRecurringEventOccurrencesValidValue() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-13T14:00, end=2025-03-13T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-14T14:00, end=2025-03-14T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-15T14:00, end=2025-03-15T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-16T14:00, end=2025-03-16T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-17T14:00, end=2025-03-17T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-18T14:00, end=2025-03-18T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-19T14:00, end=2025-03-19T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-20T14:00, end=2025-03-20T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-21T14:00, end=2025-03-21T15:00, "
        + "description='', location='', isPrivate=false]";
    String createAndEditRecurringEvent =
        "create event \"Weekly Meeting\" from 2025-03-12T14:00 to 2025-03-12T15:00 repeats "
            + "MTWRFSU for 50 times\n"
            +
            "edit events for \"Weekly Meeting\" 10\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\n"
            + "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditNameForMultipleEvents() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "- Event [subject='test', start=2025-03-12T14:00, end=2025-03-12T15:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='test', start=2025-03-17T14:00, end=2025-03-17T15:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='test', start=2025-03-18T14:00, end=2025-03-18T15:00, description='', " +
        "location='', isPrivate=false]\n" +
        "- Event [subject='test', start=2025-03-19T14:00, end=2025-03-19T15:00, description='', " +
        "location='', isPrivate=false]\n" +
        "\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='newtest', start=2025-03-12T14:00, end=2025-03-12T15:00, " +
        "description='', location='', isPrivate=false]\n" +
        "- Event [subject='newtest', start=2025-03-17T14:00, end=2025-03-17T15:00, " +
        "description='', location='', isPrivate=false]\n" +
        "- Event [subject='newtest', start=2025-03-18T14:00, end=2025-03-18T15:00, " +
        "description='', location='', isPrivate=false]\n" +
        "- Event [subject='newtest', start=2025-03-19T14:00, end=2025-03-19T15:00, " +
        "description='', location='', isPrivate=false]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-12T14:00 to 2025-03-12T15:00 repeats MTW for 4 times\n"
            +
            "Print events from 2025-03-12T10:00 to 2025-04-12T10:00\n"
            + "edit events name test newtest\n"
            +
            "Print events from 2025-03-12T10:00 to 2025-04-12T10:00\n"
            + "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditChangingFromValue() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "- Event [subject='test', start=2025-03-12T14:00, end=2025-04-12T15:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='test', start=2025-03-12T14:30, end=2025-04-12T15:00, "
        + "description='', location='', isPrivate=false]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-12T14:00 to 2025-04-12T15:00\n"
            +
            "Print events on 2025-03-12\n"
            + "edit events from test 2025-03-12T14:30\n"
            +
            "Print events on 2025-03-12\n"
            + "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditChangingFromValueWithConflict() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "Event Created Successfully\n" +
        "- Event [subject='test', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='test1', start=2025-03-12T13:00, end=2025-03-12T14:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "\n" +
        "Conflict with existing event\n" +
        "- Event [subject='test', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='test1', start=2025-03-12T13:00, end=2025-03-12T14:00, "
        + "description='', location='', isPrivate=false]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-12T14:00 to 2025-03-12T15:00\n"
            + "create event test1 from 2025-03-12T13:00 to 2025-03-12T14:00\n"
            +
            "Print events on 2025-03-12\n"
            + "edit events from test 2025-03-12T13:30\n"
            +
            "Print events on 2025-03-12\n"
            + "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditRecurringEventOccurrencesValidValue1() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='newtest', start=2025-03-12T14:00, end=2025-03-12T15:00,"
        + " description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='newtest', start=2025-03-13T14:00, end=2025-03-13T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='newtest', start=2025-03-14T14:00, end=2025-03-14T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='newtest', start=2025-03-15T14:00, end=2025-03-15T15:00,"
        + " description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='newtest', start=2025-03-16T14:00, end=2025-03-16T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='newtest', start=2025-03-17T14:00, end=2025-03-17T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='newtest', start=2025-03-18T14:00, end=2025-03-18T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='newtest', start=2025-03-12T14:00, end=2025-03-12T15:00,"
        + " description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='newtest', start=2025-03-13T14:00, end=2025-03-13T15:00,"
        + " description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='newtest', start=2025-03-14T14:00, end=2025-03-14T15:00, "
        + "description='test', location='boston', isPrivate=false]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-12T14:00 to 2025-03-12T15:00 repeats "
            + "MTWRFSU for 7 times description test location boston public\n"
            +
            "edit events name test newtest\n"
            +
            "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "edit events for newtest 3\n" +
            "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditRecurringEventOccurrencesValidValue2() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "- Event [subject='test', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-13T14:00, end=2025-03-13T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='newtest', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-13T14:00, end=2025-03-13T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-14T14:00, end=2025-03-14T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-12T14:00 to 2025-03-12T15:00 repeats "
            + "MTWRFSU for 2 times description test location boston public\n"
            + "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "edit events name test newtest\n"
            +
            "edit events description newtest newdescription\n"
            +
            "edit events location newtest delhi\n"
            +
            "edit events private newtest true\n"
            +
            "edit events for newtest 3\n" +
            "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditRecurringEventOccurrencesValidValue3() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "- Event [subject='test', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-17T14:00, end=2025-03-17T15:00,"
        + " description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-18T14:00, end=2025-03-18T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-19T14:00, end=2025-03-19T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='newtest', start=2025-03-12T14:00, end=2025-03-12T15:00,"
        + " description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-14T14:00, end=2025-03-14T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-18T14:00, end=2025-03-18T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-19T14:00, end=2025-03-19T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-12T14:00 to 2025-03-12T15:00 repeats "
            + "MTW for 4 times description test location boston public\n"
            + "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "edit events name test newtest\n"
            +
            "edit events description newtest newdescription\n"
            +
            "edit events location newtest delhi\n"
            +
            "edit events private newtest true\n"
            +
            "edit events repeats newtest TWF\n" +
            "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditRecurringEventOccurrencesValidValue33() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "- Event [subject='test', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-17T14:00, end=2025-03-17T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-18T14:00, end=2025-03-18T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-19T14:00, end=2025-03-19T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='newtest', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-17T14:00, end=2025-03-17T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-18T14:00, end=2025-03-18T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-19T14:00, end=2025-03-19T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-12T14:00 to 2025-03-12T15:00 repeats "
            + "MTW for 4 times description test location boston public\n"
            + "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "edit events name test from 2025-03-12T14:00 with newtest\n"
            +
            "edit events description newtest from 2025-03-12T14:00 with newdescription\n"
            +
            "edit events location newtest  from 2025-03-12T14:00 with delhi\n"
            +
            "edit events private newtest from 2025-03-12T14:00 with true\n"
            +
            "edit events repeats newtest from 2025-03-12T14:00 with TWF\n" +
            "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditRecurringEventOccurrencesValidValue5() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "- Event [subject='test', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-17T14:00, end=2025-03-17T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-18T14:00, end=2025-03-18T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-19T14:00, end=2025-03-19T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='newtest', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-17T14:00, end=2025-03-17T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-18T14:00, end=2025-03-18T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-19T14:00, end=2025-03-19T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-24T14:00, end=2025-03-24T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-12T14:00 to 2025-03-12T15:00 repeats "
            + "MTW until 2025-03-19 description test location boston public\n"
            + "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "edit events name test newtest\n"
            +
            "edit events description newtest newdescription\n"
            +
            "edit events location newtest delhi\n"
            +
            "edit events private newtest true\n"
            +
            "edit events until newtest 2025-03-24T12:12\n" +
            "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditRecurringEventOccurrencesValidValue4() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "- Event [subject='test', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-17T14:00, end=2025-03-17T15:00,"
        + " description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-18T14:00, end=2025-03-18T15:00,"
        + " description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-19T14:00, end=2025-03-19T15:00,"
        + " description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-24T14:00, end=2025-03-24T15:00,"
        + " description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-25T14:00, end=2025-03-25T15:00,"
        + " description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-26T14:00, end=2025-03-26T15:00,"
        + " description='test', location='boston', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-31T14:00, end=2025-03-31T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        +
        "\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='newtest', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-14T14:00, end=2025-03-14T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-18T14:00, end=2025-03-18T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-19T14:00, end=2025-03-19T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-21T14:00, end=2025-03-21T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-25T14:00, end=2025-03-25T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-26T14:00, end=2025-03-26T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-28T14:00, end=2025-03-28T15:00,"
        + " description='newdescription', location='delhi', isPrivate=true]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-12T14:00 to 2025-03-12T15:00 repeats "
            + "MTW for 8 times description test location boston public\n"
            + "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "edit events name test newtest\n"
            +
            "edit events description newtest newdescription\n"
            +
            "edit events location newtest delhi\n"
            +
            "edit events private newtest true\n"
            +
            "edit events repeats newtest TWF\n" +
            "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditRecurringEventOccurrencesValidValue6() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "- Event [subject='test', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        + "- Event [subject='test', start=2025-03-17T14:00, end=2025-03-17T15:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        + "- Event [subject='test', start=2025-03-12T10:00, end=2025-03-12T11:00, "
        + "description='test', location='boston', isPrivate=false]\n"
        + "\n"
        + "Event Updated Successfully\n"
        + "Event Updated Successfully\n"
        + "Event Updated Successfully\n"
        + "Event Updated Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='test', start=2025-03-12T10:00, end=2025-03-12T11:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        + "- Event [subject='test', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        + "- Event [subject='test', start=2025-03-14T14:00, end=2025-03-14T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        + "- Event [subject='test', start=2025-03-18T14:00, end=2025-03-18T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]\n"
        + "- Event [subject='test', start=2025-03-19T14:00, end=2025-03-19T15:00, "
        + "description='newdescription', location='delhi', isPrivate=true]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-12T14:00 to 2025-03-12T15:00 repeats "
            + "MTW for 2 times description test location boston public\n" +
            "create event test from 2025-03-12T10:00 to 2025-03-12T11:00 description "
            + "test location boston public\n"
            + "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "edit events for test 4\n"
            +
            "edit events description test newdescription\n"
            +
            "edit events location test delhi\n"
            +
            "edit events private test true\n"
            +
            "edit events repeats test TWF\n" +
            "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditRecurringEventOccurrencesValidValue22() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='newtest', start=2025-03-12T14:00, end=2025-03-12T15:00, "
        + "description='test', location='boston', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-17T14:00, end=2025-03-17T15:00,"
        + " description='test', location='boston', isPrivate=true]\n"
        +
        "\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='newtest', start=2025-03-12T14:00, end=2025-03-12T15:00,"
        + " description='test', location='boston', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-17T14:00, end=2025-03-17T15:00,"
        + " description='test', location='boston', isPrivate=true]\n"
        +
        "- Event [subject='newtest', start=2025-03-18T14:00, end=2025-03-18T15:00,"
        + " description='test', location='boston', isPrivate=true]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-12T14:00 to 2025-03-12T15:00 repeats "
            + "MTW for 2 times description test location boston private\n"
            +
            "edit events name test newtest\n"
            +
            "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "edit events for newtest 3\n" +
            "print events from 2025-01-12T14:00 to 2025-08-12T15:00\n" +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditRecurringEventOccurrencesZero() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Occurrences must be greater than 0\n"
        + "Event can not be updated";
    String createAndEditRecurringEvent =
        "create event \"Weekly Meeting\" from 2025-03-17T14:00 to 2025-03-18T15:00 repeats MT "
            + "for 0 times\n"
            +
            "edit events for \"Weekly Meeting\" 10\n"
            +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent, expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditRecurringEventOccurrences22() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Duplicate weekday character: M\n" +
        "Event can not be updated";
    String createAndEditRecurringEvent =
        "create event \"Weekly Meeting\" from 2025-03-17T14:00 to 2025-03-17T15:00 repeats MM "
            + "for 2 times\n"
            +
            "edit events for \"Weekly Meeting\" 10\n"
            +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent, expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditRecurringEventOccurrencesNegative() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Occurrences must be greater than 0\n"
        + "Event can not be updated";
    String createAndEditRecurringEvent =
        "create event \"Weekly Meeting\" from 2025-03-17T14:00 to 2025-03-17T15:00 repeats MT "
            + "for -2 times\n"
            +
            "edit events for \"Weekly Meeting\" 10\n"
            +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent, expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditRecurringEventOccurrencesExact() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-17T14:00, end=2025-03-17T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-18T14:00, end=2025-03-18T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-24T14:00, end=2025-03-24T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-25T14:00, end=2025-03-25T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-03-31T14:00, end=2025-03-31T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-04-01T14:00, end=2025-04-01T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-04-07T14:00, end=2025-04-07T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-04-08T14:00, end=2025-04-08T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-04-14T14:00, end=2025-04-14T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Weekly Meeting', start=2025-04-15T14:00, end=2025-04-15T15:00, "
        + "description='', location='', isPrivate=false]";
    String createAndEditRecurringEvent =
        "create event \"Weekly Meeting\" from 2025-03-17T14:00 to 2025-03-17T15:00 repeats MT "
            + "for 2 times\n"
            +
            "edit events for \"Weekly Meeting\" 10\n"
            + "print events from 2010-01-01T12:12 to 2030-12-12T12:12\n"
            + "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        "Event Created Successfully\nEvent Updated Successfully");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditRecurringEventOccurrencesExact2() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event should be created on the same day\n" +
        "Event can not be updated";
    String createAndEditRecurringEvent =
        "create event \"Weekly Meeting\" from 2025-03-17T14:00 to 2025-03-18T15:00 repeats MT "
            + "for 2 times\n"
            +
            "edit events for \"Weekly Meeting\" 10\n"
            +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        "Event Created Successfully\nEvent Updated Successfully");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditNewFrom() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "Event Created Successfully\n" +
        "Event Created Successfully\n" +
        "Event Updated Successfully\n" +
        "- Event [subject='newtest', start=2025-03-17T14:00, end=2025-03-17T15:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='newtest', start=2025-03-18T14:00, end=2025-03-18T15:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='newtest', start=2025-03-19T14:00, end=2025-03-19T15:00,"
        + " description='', location='', isPrivate=false]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-17T14:00 to 2025-03-17T15:00\n"
            + "create event test from 2025-03-18T14:00 to 2025-03-18T15:00\n"
            +
            "create event test from 2025-03-19T14:00 to 2025-03-19T15:00\n"
            +
            "edit events name test from 2025-03-17T14:00 newtest\n"
            +
            "print events from 2025-03-01T14:00 to 2025-03-30T14:00\n" +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        "Event Created Successfully\nEvent Updated Successfully");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditNewFrom1() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "- Event [subject='test', start=2025-03-17T14:00, end=2025-03-17T15:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-24T14:00, end=2025-03-24T15:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "\n" +
        "Occurrences should be positive number\n" +
        "- Event [subject='test', start=2025-03-17T14:00, end=2025-03-17T15:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-24T14:00, end=2025-03-24T15:00, "
        + "description='', location='', isPrivate=false]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-17T14:00 to 2025-03-17T15:00 repeats M for 2 times\n"
            + "print events from 2025-03-01T14:00 to 2025-03-30T14:00\n"
            +
            "edit events for test -1\n"
            +
            "print events from 2025-03-01T14:00 to 2025-03-30T14:00\n" +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        "Event Created Successfully\nEvent Updated Successfully");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditNewFrom2() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Event Created Successfully\n" +
        "- Event [subject='test', start=2025-03-17T14:00, end=2025-03-17T15:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-24T14:00, end=2025-03-24T15:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "\n" +
        "Occurrences should be positive number\n" +
        "- Event [subject='test', start=2025-03-17T14:00, end=2025-03-17T15:00,"
        + " description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='test', start=2025-03-24T14:00, end=2025-03-24T15:00,"
        + " description='', location='', isPrivate=false]";
    String createAndEditRecurringEvent =
        "create event test from 2025-03-17T14:00 to 2025-03-17T15:00 repeats M for 2 times\n"
            + "print events from 2025-03-01T14:00 to 2025-03-30T14:00\n"
            +
            "edit events for test 0\n"
            +
            "print events from 2025-03-01T14:00 to 2025-03-30T14:00\n" +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        "Event Created Successfully\nEvent Updated Successfully");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditNewFrom21() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Missing closing quote for value";
    String createAndEditRecurringEvent =
        "edit calendar --name testCalendar --property name \"tes\n"
            +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditNewFrom212() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Missing closing quote for value";
    String createAndEditRecurringEvent =
        "edit calendar --name \"testCalendar --property name tes\n"
            +
            "exit\n";

    String output = testCommand(createAndEditRecurringEvent,
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testValidHeadless() throws FileNotFoundException {
    String expected = "Event Created Successfully";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    Reader fileReader = new FileReader("src/validCommands.txt");
    ICalendarView calendarView = new HeadlessCalendarView(controller, fileReader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertTrue(output.contains("Event Created Successfully"));
    assertTrue(output.contains(expected));
  }

  @Test
  public void testInValidHeadless() throws FileNotFoundException {
    String expected = "Event Created Successfully";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    Reader fileReader = new FileReader("src/invalidCommands.txt");
    ICalendarView calendarView = new HeadlessCalendarView(controller, fileReader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertTrue(output.contains("Invalid command type: creatudghdiue"));
    assertTrue(output.contains(expected));
  }

  @Test(expected = FileNotFoundException.class)
  public void testInValidFileHeadless() throws FileNotFoundException {
    String expected = "Event Created Successfully";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    Reader fileReader = new FileReader("abc.txt");
    ICalendarView calendarView = new HeadlessCalendarView(controller, fileReader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertTrue(output.contains(
        "Error: The file 'validComma.txt' does not exist or is not a valid file in the expected "
            + "location."));
  }

  @Test
  public void testEditEventForGetId22() {
    String output = testCommand(
        "create event Meeting from 2025-03-10T12:12 to 2025-03-10T13:12 "
            + "repeats U for 3 times\n" +
            "print events from 2025-03-10T12:12 to 2025-03-30T13:12\n" +
            "edit events until Meeting 2025-03-30\nexit",
        "Calendar created\n" +
            "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
            "- Event [subject='Meeting', start=2025-03-16T12:12, end=2025-03-16T13:12, "
            + "description='', location='', isPrivate=false]\n"
            +
            "- Event [subject='Meeting', start=2025-03-23T12:12, end=2025-03-23T13:12, "
            + "description='', location='', isPrivate=false]\n"
            +
            "- Event [subject='Meeting', start=2025-03-30T12:12, end=2025-03-30T13:12, "
            + "description='', location='', isPrivate=false]\n"
            +
            "\n" +
            "Event has no recurrence until");
    assertEquals("Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
        "- Event [subject='Meeting', start=2025-03-16T12:12, end=2025-03-16T13:12, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='Meeting', start=2025-03-23T12:12, end=2025-03-23T13:12, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='Meeting', start=2025-03-30T12:12, end=2025-03-30T13:12, "
        + "description='', location='', isPrivate=false]\n"
        +
        "\n" +
        "Event has no recurrence until", output);
  }

  @Test
  public void testEditEvt() {
    String output = testCommand(
        "create event Meeting from 2025-03-10T12:12 to 2025-03-10T13:12 repeats "
            + "MTWRFSU for 6 times\n"
            +
            "print events from 2025-03-10T12:12 to 2025-03-30T13:12\nexit",
        "Calendar created\n" +
            "Now using calendar: testCalendar\n" + "Event Created Successfully\n" +
            "- Event [subject='Meeting', start=2025-03-10T12:12, end=2025-03-10T13:12, "
            + "description='', location='', isPrivate=false]\n"
            +
            "- Event [subject='Meeting', start=2025-03-11T12:12, end=2025-03-11T13:12, "
            + "description='', location='', isPrivate=false]\n"
            +
            "- Event [subject='Meeting', start=2025-03-12T12:12, end=2025-03-12T13:12, "
            + "description='', location='', isPrivate=false]\n"
            +
            "- Event [subject='Meeting', start=2025-03-13T12:12, end=2025-03-13T13:12, "
            + "description='', location='', isPrivate=false]\n"
            +
            "- Event [subject='Meeting', start=2025-03-14T12:12, end=2025-03-14T13:12,"
            + " description='', location='', isPrivate=false]\n"
            +
            "- Event [subject='Meeting', start=2025-03-15T12:12, end=2025-03-15T13:12, "
            + "description='', location='', isPrivate=false]");
    assertEquals("Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "- Event [subject='Meeting', start=2025-03-10T12:12, end=2025-03-10T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Meeting', start=2025-03-11T12:12, end=2025-03-11T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Meeting', start=2025-03-12T12:12, end=2025-03-12T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Meeting', start=2025-03-13T12:12, end=2025-03-13T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Meeting', start=2025-03-14T12:12, end=2025-03-14T13:12, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='Meeting', start=2025-03-15T12:12, end=2025-03-15T13:12, "
        + "description='', location='', isPrivate=false]", output);
  }


  @Test
  public void testCreateInvalidMissingStartTime() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" +
        "Start Time is missing";
    String output = testCommand("create event \"Team Meeting\" from\nexit\n",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditValidFor() {
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar\n" + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "- Event [subject='test', start=2025-03-14T10:00, end=2025-03-14T11:00, description='', "
        + "location='', isPrivate=false]\n"
        + "- Event [subject='test', start=2025-03-21T10:00, end=2025-03-21T11:00, description='', "
        + "location='', isPrivate=false]\n"
        + "- Event [subject='test', start=2025-03-28T10:00, end=2025-03-28T11:00, description='', "
        + "location='', isPrivate=false]";
    String output = testCommand(
        "create event test from 2025-03-14T10:00 to 2025-03-14T11:00 repeats F for 2 "
            + "times\n" +
            "edit events for test 3\n"
            +
            "print events from 2025-03-12T10:00 to 2025-03-30T10:00\nexit",
        expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateCalendar() {
    String setupCommands = "create calendar --name testCalendar --timezone America/New_York\n"
        + "use calendar --name testCalendar\nexit";
    String expected = "Calendar created\n" +
        "Now using calendar: testCalendar";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(setupCommands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateCalendarWithoutName() {
    String setupCommands = "create calendar --name --timezone America/New_York\nexit";
    String expected = "Unexpected keyword: Not allowedamerica/new_york";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(setupCommands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateCalendarNoName() {
    String setupCommands = "create calendar --name";
    String expected = "Error: Calendar name missing";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(setupCommands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateCalendarWithoutTimezone() {
    String setupCommands = "create calendar --name testcalendar --timezone\nexit";
    String expected = "Error: Timezone is missing";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(setupCommands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateCalendarWithInvalidTimezone() {
    String setupCommands = "create calendar --name testcalendar --timezone Asa/abc\nexit";
    String expected = "Invalid or unsupported timezone: Asa/abc";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(setupCommands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateTwoCalendar() {
    String setupCommands = "create calendar --name testcalendar --timezone Asia/Kolkata\n" +
        "create calendar --name testcalendar2 --timezone America/New_York\n" +
        "use calendar --name testcalendar\nexit";
    String expected = "Calendar created\n" +
        "Calendar created\n" +
        "Now using calendar: testcalendar";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(setupCommands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateTwoDuplicateCalendar() {
    String setupCommands = "create calendar --name testcalendar --timezone Asia/Kolkata\n" +
        "create calendar --name testcalendar --timezone America/New_York\nexit";
    String expected = "Calendar created\n" +
        "A calendar with that name already exists.";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(setupCommands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateCalendarExtra() {
    String setupCommands = "create calendar --name testcalendar --timezone Asia/Kolkata EXTRA\n" +
        "exit\n";
    String expected = "Unexpected keyword: Not allowedextra";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(setupCommands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCreateCalendarNoCommand() {
    String setupCommands = "create\n" +
        "exit\n";
    String expected = "Missing keyword 'event/calendar' after create";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(setupCommands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateCalendarWrongCommand() {
    String setupCommands = "create something --name MyCal --timezone Asia/Kolkata\n" +
        "exit\n";
    String expected = "Invalid keyword after create";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(setupCommands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCreateCalendarEmptyCommand() {
    String setupCommands = "\n" +
        "exit\n";
    String expected = "Empty command";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(setupCommands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCreateCalendarInterhange() {
    String setupCommands = "create calendar --timezone America/New_York --name testcalendar\n" +
        "use calendar --name testcalendar\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: testcalendar";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(setupCommands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditCalendarValidRename() {
    String commands = "create calendar --name OldCal --timezone Asia/Kolkata\n" +
        "edit calendar --name OldCal --property name NewCal\n" +
        "use calendar --name NewCal\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Calendar updated successfully.\n" +
        "Now using calendar: NewCal";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditCalendarRenameToExistingName() {
    String commands = "create calendar --name CalA --timezone Asia/Kolkata\n" +
        "create calendar --name CalB --timezone America/New_York\n" +
        "edit calendar --name CalA --property name CalB\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Calendar created\n" +
        "Calendar name already exists: CalB";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertTrue(output.contains(expected));
    assertEquals(expected, output);
  }

  @Test
  public void testEditCalendarRenameNotFound() {
    String commands = "edit calendar --name UnknownCal --property name MyCal\n" +
        "exit\n";
    String expected = "No such calendar: UnknownCal";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditCalendarValidTimeZoneChange() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "edit calendar --name MyCal --property timezone Europe/Paris\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Calendar updated successfully.";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertTrue(output.contains(expected));
    assertEquals(expected, output);
  }

  @Test
  public void testEditCalendarTimeZoneChangeAndCheckEventTime() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "use calendar --name MyCal\n" +
        "create event test1 from 2025-03-15T10:00 to 2025-03-15T11:00\n" +
        "create event test2 from 2025-03-15T11:00 to 2025-03-15T11:30\n" +
        "print events from 2025-01-01T10:00 to 2025-04-01T11:00\n" +
        "edit calendar --name MyCal --property timezone Europe/Paris\n" +
        "print events from 2025-01-01T10:00 to 2025-04-01T11:00\nexit";
    String expected = "Calendar created\n" +
        "Now using calendar: MyCal\n" +
        "Event Created Successfully\n" +
        "Event Created Successfully\n" +
        "- Event [subject='test1', start=2025-03-15T10:00, end=2025-03-15T11:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='test2', start=2025-03-15T11:00, end=2025-03-15T11:30, "
        + "description='', location='', isPrivate=false]\n"
        +
        "\n" +
        "Calendar updated successfully.\n" +
        "- Event [subject='test1', start=2025-03-15T05:30, end=2025-03-15T06:30, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='test2', start=2025-03-15T06:30, end=2025-03-15T07:00,"
        + " description='', location='', isPrivate=false]";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));

  }

  @Test
  public void testEditCalendarInvalidTimeZone() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "edit calendar --name MyCal --property timezone NotAReal/Place\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Invalid or unsupported timezone: NotAReal/Place";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertTrue(output.contains(expected));
    assertEquals(expected, output);
  }

  @Test
  public void testEditCalendarMissingCalendarName1() {
    String commands = "edit calendar --property name NewCal\n" +
        "exit\n";
    String expected = "Missing arguments for edit calendar command";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditCalendarMissingProperty() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "edit calendar --name MyCal\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Missing arguments for edit calendar command";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testEditCalendarInvalidProperty() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "edit calendar --name MyCal --property color Red\n" +
        "exit\n";
    String expected = "Calendar created\n" + "Invalid property for calendar: color";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditCalendarMissingNewValue() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "edit calendar --name MyCal --property name\n" +
        "exit\n";
    String expected = "Calendar created\n"
        + "Error: Missing new value for edit";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditCalendarExtra() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "edit calendar --name MyCal --property timezone Asia/Kolkata EXTRA\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Unexpected keyword: Not allowedextra";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditCalendarBlankNewValue() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "edit calendar --name MyCal --property name    \n" +
        "exit\n";
    String expected = "Calendar created\n"
        + "Error: Missing new value for edit";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testEditCalendarChangeNameThenTimeZone() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "edit calendar --name MyCal --property name MyCalRenamed\n" +
        "edit calendar --name MyCalRenamed --property timezone America/Chicago\n" +
        "use calendar --name MyCalRenamed\n" +
        "exit\n";
    String expectedCreate = "Calendar created";
    String expectedEdit1 = "Calendar updated successfully";
    String expectedEdit2 = "Calendar updated successfully";
    String expectedEdit3 = "Now using calendar: MyCalRenamed";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertTrue(output.contains(expectedCreate));
    assertTrue(output.contains(expectedEdit1));
    assertTrue(output.contains(expectedEdit2));
    assertTrue(output.contains(expectedEdit3));
  }

  @Test
  public void testEditCalendarMissingCalendarName() {
    String commands = "create calendar --name CalA --timezone Asia/Kolkata\n" +
        "create calendar --name CalB --timezone America/New_York\n" +
        "edit calendar --name\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Calendar created\n" +
        "Error: Calendar name missing";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertTrue(output.contains(expected));
    assertEquals(expected, output);
  }

  @Test
  public void testEditCalendarMissingPropertyValue() {
    String commands = "create calendar --name CalA --timezone Asia/Kolkata\n" +
        "create calendar --name CalB --timezone America/New_York\n" +
        "edit calendar --name CalA --property\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Calendar created\n" +
        "Error: Missing property value after --property";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertTrue(output.contains(expected));
    assertEquals(expected, output);
  }

  @Test
  public void testEditEventNoActiveCalendar() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "export cal abc.csv\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Error: No Active Calendar found";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testUseCalendarExisting() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "use calendar --name MyCal\n" +
        "exit\n";
    String expected = "Calendar created\n" + "Now using calendar: MyCal";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testUseCalendarMissingName() {
    String commands = "use calendar\n" +
        "exit\n";
    String expected = "Error: Missing --name keyword";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testUseCalendarNoCommand() {
    String commands = "use\n" +
        "exit\n";
    String expected = "Calendar is missing in use command";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testUseCalendarMissingNameFlag() {
    String commands = "use calendar\n" +
        "exit\n";
    String expected = "Error: Missing --name keyword";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testUseCalendarMissingCalendarNameValue() {
    String commands = "use calendar --name\n" +
        "exit\n";
    String expected = "Error: Calendar name missing";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testUseCalendarNotFound() {
    String commands = "use calendar --name UnknownCal\n" +
        "exit\n";
    String expected = "No such calendar: UnknownCal";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testImport5() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "import cal src/ImportedFile.csv\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Error: No Active Calendar found";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testUseCalendarExtra() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "use calendar --name MyCal EXTRA\n" +
        "exit\n";
    String expected = "Calendar created\n"
        + "Error: Extra arguments after 'use calendar --name MyCal'";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testUseCalendarWrongSubcommand() {
    String commands = "use something --name MyCal\n" +
        "exit\n";
    String expected = "Calendar is missing in use command";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testUseCalendarValidFlow() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "use calendar --name MyCal\n" +
        "exit\n";
    String expected = "Calendar created\n" + "Now using calendar: MyCal";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testWithoutUseCalendarCreateEvent() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "create event test from 2025-03-15T10:00 to 2025-03-15T11:00\n" +
        "exit\n";
    String expected = "Calendar created\n"
        + "Error: No Active Calendar found";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testWithUseCalendarCreateEvent() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n" +
        "use calendar --name MyCal\n" +
        "create event test from 2025-03-15T10:00 to 2025-03-15T11:00\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: MyCal\n" +
        "Event Created Successfully";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testNoUseCalendarCreateEvent() {
    String commands = "create event test from 2025-03-15T10:00 to 2025-03-15T11:00\n" +
        "exit\n";
    String expected = "Error: No Active Calendar found";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testUseAndCreate() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name XYZ\n"
        + "create calendar --name XYZ --timezone America/New_York\n"
        + "use calendar --name XYZ\n"
        + "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00\n"
        + "print events on 2025-03-10\n"
        + "exit\n";
    String expected = "Calendar created\n" +
        "No such calendar: XYZ\n" +
        "Calendar created\n" +
        "Now using calendar: XYZ\n" +
        "Event Created Successfully\n" +
        "- Event [subject='MyEvent', start=2025-03-10T10:00, end=2025-03-10T12:00, " +
        "description='', " +
        "location='', isPrivate=false]";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventValid() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00\n" +
        "print events on 2025-03-10\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy event MyEvent on 2025-03-10T10:00 --target TargetCal to 2025-03-12T15:00\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-03-12\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "- Event [subject='MyEvent', start=2025-03-10T10:00, end=2025-03-10T12:00,"
        + " description='', location='', isPrivate=false]\n"
        +
        "\n" +
        "Calendar created\n" +
        "Copied event successfully\n" +
        "Now using calendar: TargetCal\n" +
        "- Event [subject='MyEvent', start=2025-03-12T15:00, end=2025-03-12T17:00, "
        + "description='', location='', isPrivate=false]";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventValid1() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00 description "
        + "test location boston private\n"
        +
        "print events on 2025-03-10\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy event MyEvent on 2025-03-10T10:00 --target TargetCal to 2025-03-12T15:00\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-03-12\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "- Event [subject='MyEvent', start=2025-03-10T10:00, end=2025-03-10T12:00, "
        + "description='test', location='boston', isPrivate=true]\n"
        +
        "\n" +
        "Calendar created\n" +
        "Copied event successfully\n" +
        "Now using calendar: TargetCal\n" +
        "- Event [subject='MyEvent', start=2025-03-12T15:00, end=2025-03-12T17:00, "
        + "description='test', location='boston', isPrivate=true]";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventValidOnSameCalendar() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00 description "
        + "test location boston private\n"
        +
        "print events on 2025-03-10\n" +
        "copy event MyEvent on 2025-03-10T10:00 --target SourceCal to 2025-03-10T12:00\n" +
        "print events on 2025-03-10\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "- Event [subject='MyEvent', start=2025-03-10T10:00, end=2025-03-10T12:00, "
        + "description='test', location='boston', isPrivate=true]\n"
        +
        "\n" +
        "Copied event successfully\n" +
        "- Event [subject='MyEvent', start=2025-03-10T10:00, end=2025-03-10T12:00, "
        + "description='test', location='boston', isPrivate=true]\n"
        +
        "- Event [subject='MyEvent', start=2025-03-10T12:00, end=2025-03-10T14:00, "
        + "description='test', location='boston', isPrivate=true]";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventInValidOnSameCalendar() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00 description "
        + "test location boston private\n"
        +
        "print events on 2025-03-10\n" +
        "copy event MyEvent on 2025-03-10T10:00 --target SourceCal to 2025-03-10T11:00\n" +
        "print events on 2025-03-10\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "- Event [subject='MyEvent', start=2025-03-10T10:00, end=2025-03-10T12:00, "
        + "description='test', location='boston', isPrivate=true]\n"
        +
        "\n" +
        "Error copying single event: Conflict with existing event\n" +
        "- Event [subject='MyEvent', start=2025-03-10T10:00, end=2025-03-10T12:00, "
        + "description='test', location='boston', isPrivate=true]";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCopyEventValid2() {
    String commands = "create calendar --name test --timezone Asia/Kolkata\n"
        + "create calendar --name second --timezone Asia/Kolkata\n"
        + "use calendar --name test\n"
        + "edit calendar --name test --property name newtest\n"
        + "use calendar --name newtest\n"
        + "use calendar --name second\n"

        + "exit\n";
    String expected = "Calendar created\n" +
        "Calendar created\n" +
        "Now using calendar: test\n" +
        "Calendar updated successfully.\n" +
        "Now using calendar: newtest\n" +
        "Now using calendar: second";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCopyEventValid23() {
    String commands = "create calendar --name test --timezone Asia/Kolkata\n"
        + "create calendar --name second --timezone Asia/Kolkata\n"
        + "edit events name test newname\n"
        + "exit\n";
    String expected = "Calendar created\n" +
        "Calendar created\n" +
        "Error: No Active Calendar found";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCopyEventValid232() {
    String commands = "create calendar --name test --timezone Asia/Kolkata\n"
        + "create calendar --name second --timezone Asia/Kolkata\n"
        + "use calendar --name \"test\n"
        + "exit\n";
    String expected = "Calendar created\n" +
        "Calendar created\n" +
        "Missing closing quote for value";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventValid242() {
    String commands = "create calendar --name \"test --timezone Asia/Kolkata\n"
        + "create calendar --timezone Asia/Kolkata --name \n"
        + "create calendar --name test --timezone \n"
        + "exit\n";
    String expected = "Missing closing quote for value\n" +
        "Error: Calendar name missing\n" +
        "Error: Timezone is missing";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCopyEventValid252() {
    String commands = "create calendar --name test --timezone Asia/Kolkata\n"
        + "use calendar --name test\n"
        + "create event test from 2025-03-25T10:00 to \n"
        + "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: test\n" +
        "Missing End Date after 'to' keyword";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventValid262() {
    String commands = "create calendar --name test --timezone Asia/Kolkata\n"
        + "use calendar --name test\n"
        + "create event test from 2025-03-25T10:00 to 2025-03-25T11:00\n"
        + "create event test from 2025-03-25T10:00 to 2025-03-25T11:00\n"
        + "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: test\n" +
        "Event Created Successfully\n" +
        "Conflict with existing event";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventValid272() {
    String commands = "create calendar --name test --timezone Asia/Kolkata\n"
        + "create event test from 2025-03-25T10:00 to 2025-03-25T11:00\n"
        + "create event test from 2025-03-25T10:00 to 2025-03-25T11:00\n"
        + "exit\n";
    String expected = "Calendar created\n" +
        "Error: No Active Calendar found\n" +
        "Error: No Active Calendar found";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCopyEventMissingEventName() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy event on 2025-03-10T10:00 --target TargetCal to 2025-03-12T15:00\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-03-12\n" +
        "exit\n";

    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Error: Missing 'on' after event name\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-03-12";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventMissingEventName32() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy event \"MyEvent on 2025-03-10T10:00 --target TargetCal to 2025-03-12T15:00\n" +
        "copy event MyEvent on 2025-03-10T10:00 --target \"TargetCal to 2025-03-12T15:00\n" +
        "copy events on 2025-03-10 --target \"TargetCal to 2025-03-12\n" +
        "copy events between 2025-03-10 and 2025-03-12 --target \"TargetCal to 2025-03-12\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-03-12\n" +
        "exit\n";

    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Missing closing quote for value\n" +
        "Missing closing quote for value\n" +
        "Missing closing quote for value\n" +
        "Missing closing quote for value\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-03-12";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCopyEventMissingOnDateTime() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy event MyEvent --target TargetCal to 2025-03-12T15:00\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-03-12\n" +
        "exit\n";

    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Error: Missing 'on' after event name\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-03-12";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));

  }

  @Test
  public void testCopyEventMissingTarget() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy event MyEvent on 2025-03-10T10:00 to 2025-03-12T15:00\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-03-12\n" +
        "exit\n";

    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Missing '--target' keyword\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-03-12";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCopyEventMissingNewDateTime() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy event MyEvent on 2025-03-10T10:00 --target TargetCal to\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-03-12\n" +
        "exit\n";

    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Missing new date/time after 'to'\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-03-12";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCopyEventEventNotFound() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event RealEvent from 2025-03-10T10:00 to 2025-03-10T12:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy event NotExistingEvent on 2025-03-10T10:00 --target TargetCal"
        + " to 2025-03-12T15:00\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-03-12\n" +
        "exit\n";

    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Error copying single event: No event found with that name and start time.\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-03-12";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCopyEventTargetCalendarNotFound() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00\n" +
        "copy event MyEvent on 2025-03-10T10:00 --target UnknownCal to 2025-03-12T15:00\n" +
        "use calendar --name UnknownCal\n" +
        "print events on 2025-03-12\n" +
        "exit\n";

    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Error copying single event: Target calendar does not exist:UnknownCal\n" +
        "No such calendar: UnknownCal\n" +
        "No events found on 2025-03-12";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCopyEventConflictInTarget() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "use calendar --name TargetCal\n" +
        "create event ConflictEvent from 2025-03-12T15:00 to 2025-03-12T16:00\n" +
        "use calendar --name SourceCal\n" +
        "copy event MyEvent on 2025-03-10T10:00 --target TargetCal to 2025-03-12T15:00\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-03-12\n" +
        "exit\n";

    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Now using calendar: TargetCal\n" +
        "Event Created Successfully\n" +
        "Now using calendar: SourceCal\n" +
        "Error copying single event: Conflict with existing event\n" +
        "Now using calendar: TargetCal\n" +
        "- Event [subject='ConflictEvent', start=2025-03-12T15:00, end=2025-03-12T16:00,"
        + " description='', location='', isPrivate=false]";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventInvalidDateTimeFormat() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy event MyEvent on 03-10-2025T10:00 --target TargetCal to 03-12-2025T15:00\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-03-12\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Format not supported for date time component\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-03-12";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventNoActiveCalendar() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "create event MyEvent from 2025-03-10T10:00 to 2025-03-10T12:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy event MyEvent on 2025-03-10T10:00 --target TargetCal to 2025-03-12T15:00\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-03-12\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Error: No Active Calendar found\n" +
        "Calendar created\n" +
        "Error copying single event: Error: No Active Calendar found\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-03-12";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsOnValid() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event EventA from 2025-03-10T09:00 to 2025-03-10T10:00\n" +
        "create event EventB from 2025-03-10T15:00 to 2025-03-10T16:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy events on 2025-03-10 --target TargetCal to 2025-04-01\n" +
        "use calendar --name TargetCal\n" +
        "print events from 2025-03-01T10:00 to 2025-05-01T10:00\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Copied event successfully\n" +
        "Now using calendar: TargetCal\n" +
        "- Event [subject='EventA', start=2025-03-31T23:30, end=2025-04-01T00:30, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='EventB', start=2025-04-01T05:30, end=2025-04-01T06:30, description='',"
        + " location='', isPrivate=false]";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsOnMissingSourceDate() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event EventA from 2025-03-10T09:00 to 2025-03-10T10:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy events on --target TargetCal to 2025-04-01\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-04-01\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Missing '--target' keyword\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-04-01";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsOnMissingTarget() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event EventA from 2025-03-10T09:00 to 2025-03-10T10:00\n" +
        "copy events on 2025-03-10 to 2025-04-01\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-04-01\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Missing '--target' keyword\n" +
        "Calendar created\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-04-01";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsOnMissingFinalDate() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event EventA from 2025-03-10T09:00 to 2025-03-10T10:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy events on 2025-03-10 --target TargetCal to\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-04-01\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Missing new date/time after 'to'\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-04-01";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsOnNoActiveCalendar() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "create event EventA from 2025-03-10T09:00 to 2025-03-10T10:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy events on 2025-03-10 --target TargetCal to 2025-04-01\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-04-01\n" +
        "exit\n";
    String expected = "Calendar created\n"
        + "Error: No Active Calendar found\n"
        + "Calendar created\n"
        + "  Error copying events on day: No active calendar in use.\n"
        + "Now using calendar: TargetCal\n"
        + "No events found on 2025-04-01";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsOnNoEventsOnThatDay() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event EventX from 2025-03-09T10:00 to 2025-03-09T11:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy events on 2025-03-10 --target TargetCal to 2025-04-01\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-04-01\n" +
        "exit\n";
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "  Error copying events on day: No events found on given interval\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-04-01";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsOnConflictInTarget() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event EventA from 2025-03-10T09:00 to 2025-03-10T10:00\n" +
        "create event EventB from 2025-03-10T09:30 to 2025-03-10T10:30\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "use calendar --name TargetCal\n" +
        "create event ConflictEvent from 2025-04-01T09:00 to 2025-04-01T09:30\n" +
        "use calendar --name SourceCal\n" +
        "copy events on 2025-03-10 --target TargetCal to 2025-04-01\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-04-01\n" +
        "exit\n";

    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Conflict with existing event\n" +
        "Calendar created\n" +
        "Now using calendar: TargetCal\n" +
        "Event Created Successfully\n" +
        "Now using calendar: SourceCal\n" +
        "Copied event successfully\n" +
        "Now using calendar: TargetCal\n" +
        "- Event [subject='ConflictEvent', start=2025-04-01T09:00, end=2025-04-01T09:30, "
        + "description='', location='', isPrivate=false]";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsOnInvalidDateFormat() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n" +
        "use calendar --name SourceCal\n" +
        "create event EventA from 2025-03-10T09:00 to 2025-03-10T10:00\n" +
        "create calendar --name TargetCal --timezone America/New_York\n" +
        "copy events on 03-10-2025 --target TargetCal to 03-15-2025\n" +
        "use calendar --name TargetCal\n" +
        "print events on 2025-03-15\n" +
        "exit\n";

    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "  Error copying events on day: Text '03-10-2025' could not be parsed at index 0\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-03-15";

    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsBetweenSuccess() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n"
        + "use calendar --name SourceCal\n"
        + "create event \"EventA\" from 2025-06-01T09:00 to 2025-06-01T10:00\n"
        + "create event \"EventB\" from 2025-06-02T10:00 to 2025-06-02T11:00\n"
        + "create event \"EventC\" from 2025-06-03T08:30 to 2025-06-03T09:00\n"
        + "create event \"EventD\" from 2025-06-05T08:30 to 2025-06-05T09:00\n"
        + "create calendar --name TargetCal --timezone Europe/London\n"
        + "copy events between 2025-06-01 and 2025-06-03 --target TargetCal to 2025-06-10\n"
        + "use calendar --name TargetCal\n"
        + "print events from 2025-06-09T10:00 to 2025-07-09T10:00\n"
        + "exit\n";

    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Event Created Successfully\n" +
        "Event Created Successfully\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Copied event successfully\n" +
        "Now using calendar: TargetCal\n" +
        "- Event [subject='EventA', start=2025-06-10T04:30, end=2025-06-10T05:30, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='EventB', start=2025-06-11T05:30, end=2025-06-11T06:30, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='EventC', start=2025-06-12T04:00, end=2025-06-12T04:30, "
        + "description='', location='', isPrivate=false]";
    String output = runCommands(commands);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsBetweenNoActiveCalendar() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n"
        + "create calendar --name TargetCal --timezone Europe/London\n"
        + "copy events between 2025-06-01 and 2025-06-03  --target TargetCal to 2025-06-10\n"
        + "exit\n";

    String output = runCommands(commands);
    assertTrue(output.contains("Calendar created"));
    assertTrue(output.contains("No active calendar in use"));
  }

  @Test
  public void testCopyEventsBetweenInvalidTargetCalendar() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n"
        + "use calendar --name SourceCal\n"
        + "create event \"EventA\" from 2025-06-01T09:00 to 2025-06-01T10:00\n"
        + "copy events between 2025-06-01 and 2025-06-03 --target NotARealCal to 2025-06-10\n"
        + "exit\n";

    String output = runCommands(commands);
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "  Error copying events on day: Target calendar does not exist: NotARealCal";
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCopyEventsBetweenNoEventsInRange() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n"
        + "use calendar --name SourceCal\n"
        + "create event \"EventA\" from 2025-06-05T09:00 to 2025-06-05T10:00\n"
        + "create calendar --name TargetCal --timezone Europe/London\n"
        + "copy events between 2025-06-01 and 2025-06-03 --target TargetCal to 2025-06-10\n"
        + "use calendar --name TargetCal\n"
        + "print events on 2025-06-10\n"
        + "exit\n";

    String output = runCommands(commands);
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "  Error copying events on day: No events found on given interval\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-06-10";
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCopyEventsBetweenConflictInTarget() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n"
        + "use calendar --name SourceCal\n"
        + "create event \"EventA\" from 2025-06-01T09:00 to 2025-06-01T10:00\n"
        + "create event \"EventB\" from 2025-06-02T09:00 to 2025-06-02T10:00\n"
        + "create calendar --name TargetCal --timezone Europe/London\n"
        + "use calendar --name TargetCal\n"
        + "create event \"Existing\" from 2025-06-03T04:30 to 2025-06-03T05:30\n"
        + "use calendar --name SourceCal\n"
        + "copy events between 2025-06-01 and 2025-06-02 --target TargetCal to 2025-06-03\n"
        + "print events on 2025-06-03\n"
        + "exit\n";

    String output = runCommands(commands);
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Now using calendar: TargetCal\n" +
        "Event Created Successfully\n" +
        "Now using calendar: SourceCal\n" +
        "  Error copying events on day: Conflict with existing event\n" +
        "No events found on 2025-06-03";
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }


  @Test
  public void testCopyEventsBetweenInvalidSourceDateFormat() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n"
        + "use calendar --name SourceCal\n"
        + "create event \"EventA\" from 2025-06-01T09:00 to 2025-06-01T10:00\n"
        + "create calendar --name TargetCal --timezone Europe/London\n"
        + "copy events between 06/01/2025 and 06/02/2025 --target TargetCal to 2025-06-10\n"
        + "use calendar --name TargetCal\n"
        + "print events on 2025-06-10\n"
        + "exit\n";

    String output = runCommands(commands);
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "  Error copying events on day: Text '06/01/2025' could not be parsed at index 0\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-06-10";
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsBetweenStartDateAfterEndDate() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n"
        + "use calendar --name SourceCal\n"
        + "create event \"EventA\" from 2025-06-02T09:00 to 2025-06-02T10:00\n"
        + "create calendar --name TargetCal --timezone Europe/London\n"
        + "copy events between 2025-06-05 and 2025-06-01 --target TargetCal to 2025-06-10\n"
        + "exit\n";

    String output = runCommands(commands);
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "  Error copying events on day: Start date should be before end date";
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsBetweenEndDateIncluded() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n"
        + "use calendar --name SourceCal\n"
        + "create event \"EventA\" from 2025-06-05T09:00 to 2025-06-05T10:00\n"
        + "create calendar --name TargetCal --timezone Europe/London\n"
        + "copy events between 2025-06-01 and 2025-06-05 --target TargetCal to 2025-07-01\n"
        + "use calendar --name TargetCal\n"
        + "print events on 2025-07-01\n"
        + "exit\n";

    String output = runCommands(commands);
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Copied event successfully\n" +
        "Now using calendar: TargetCal\n" +
        "No events found on 2025-07-01";
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsBetweenSameCalendar() {
    String commands = "create calendar --name MyCal --timezone America/New_York\n"
        + "use calendar --name MyCal\n"
        + "create event \"EventA\" from 2025-06-02T09:00 to 2025-06-02T10:00\n"
        + "copy events between 2025-06-01 and 2025-06-05 --target MyCal to 2025-07-01\n"
        + "print events from 2025-01-01T10:00 to 2025-08-01T10:00\n"
        + "exit\n";

    String output = runCommands(commands);
    String expected = "Calendar created\n" +
        "Now using calendar: MyCal\n" +
        "Event Created Successfully\n" +
        "Copied event successfully\n" +
        "- Event [subject='EventA', start=2025-06-02T09:00, end=2025-06-02T10:00, "
        + "description='', location='', isPrivate=false]\n"
        +
        "- Event [subject='EventA', start=2025-07-02T09:00, end=2025-07-02T10:00, "
        + "description='', location='', isPrivate=false]";
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsBetweenFullDayEvent() {
    String commands = "create calendar --name SourceCal --timezone Asia/Kolkata\n"
        + "use calendar --name SourceCal\n"
        + "create event \"FullDay\" on 2025-06-02\n"
        + "create calendar --name TargetCal --timezone Europe/London\n"
        + "copy events between 2025-06-01 and 2025-06-03 --target TargetCal to 2025-07-01\n"
        + "use calendar --name TargetCal\n"
        + "print events from 2025-02-01T10:00 to 2025-08-01T10:00\n"
        + "exit\n";
    String output = runCommands(commands);
    String expected = "Calendar created\n" +
        "Now using calendar: SourceCal\n" +
        "Event Created Successfully\n" +
        "Calendar created\n" +
        "Copied event successfully\n" +
        "Now using calendar: TargetCal\n" +
        "- Event [subject='FullDay', start=2025-07-01T19:30, end=2025-07-02T19:30,"
        + " description='', location='', isPrivate=false]";
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyOnlyCopy() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Error: Missing 'event' or 'events' after '";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyInvalidInsteadEvent() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy abc\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Error: Invalid copy type: ";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyMissingSingleEventName() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy event\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "No Event name giving";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyMissingSingleOnDate() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy event name on\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Error: Missing date/time after 'on'";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyMissingTargetCalendarName() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy event name on 2025-03-25T12:12 --target\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Missing target calendar name after '--target'";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyMissingToAfterCalendarName() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy event name on 2025-03-25T12:12 --target MyCal\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Missing 'to' keyword";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyInvalidInsteadOnBetween() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy events abc\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Invalid copy events type, 'ON' or 'BETWEEN' ";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsMissingDateAfterOn() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy events on\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Error: Missing date/time after 'on'";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsMissingTargetCalendarName() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy events on 2025-03-25 --target\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Missing target calendar name after '--target'";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsMissingToAfterTargetCalendarName() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy events on 2025-03-25 --target MyCal\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Missing 'to' keyword";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsBetweenMissingDate() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy events between\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Error: Missing date/time after 'between'";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsBetweenMissingAnd() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy events between 2025-03-15\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Missing 'and' after start date in 'copy events";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsBetweenMissingEndDate() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy events between 2025-03-15 and\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "End Date is missing";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsBetweenMissingTarget() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy events between 2025-03-15 and 2025-03-18\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Missing '--target' keyword";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsBetweenMissingTargetCalendarName() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy events between 2025-03-15 and 2025-03-18 --target\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Missing target calendar name after '--target'";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsBetweenMissingToAfterCalendarName() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy events between 2025-03-15 and 2025-03-18 --target MyCal\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Missing 'to' keyword";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testCopyEventsBetweenMissingTargetDateAfterTo() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "use calendar --name MyCal\n"
        + "copy events between 2025-03-15 and 2025-03-18 --target MyCal to\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Now using calendar: MyCal\n"
        + "Missing new date/time after 'to'";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testExportNoActiveCalendar() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "export cal abc.csv\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Error: No Active Calendar found";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintsOnNoActiveCalendar() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "print events on 2025-03-25\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Error: No Active Calendar found";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testPrintsFromNoActiveCalendar() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "print events from 2025-03-25T12:12 to 2025-03-28T12:20\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Error: No Active Calendar found";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testShowNoActiveCalendar() {
    String commands = "create calendar --name MyCal --timezone Asia/Kolkata\n"
        + "show status on 2025-03-25T12:12\n"
        + "exit\n";
    String expected = "Calendar created\n"
        + "Error: No Active Calendar found";
    String output = runCommands(commands);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testProcessInputEmptyString() {
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    String result = controller.processInput("");
    assertEquals(Constants.COMMAND_ABSENT, result);
  }

  private String runCommands(String commands) {
    ICalendarManager manager = new CalendarManager();
    ICalendarController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    return outputStream.toString().trim().replace("\r\n", "\n");
  }

  private String testCommand(String inputCommands, String expectedOutput) {
    String setupCommands = "create calendar --name testCalendar --timezone America/New_York\n"
        + "use calendar --name testCalendar\n";
    String finalCommands = setupCommands + inputCommands;
    ICalendarManager manager = new CalendarManager();
    ICalendarController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(finalCommands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    return outputStream.toString().trim().replace("\r\n", "\n");
  }

  @Test
  public void testAllFunctionality() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Calendar created\n"
        + "Now using calendar: abc\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "- Event [subject='def', start=2025-03-25T12:12, end=2025-03-25T12:20, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='defrecur', start=2025-03-31T12:12, end=2025-03-31T12:20, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='defrecur', start=2025-04-01T12:12, end=2025-04-01T12:20, "
        + "description='', location='', isPrivate=false]\n"
        + "\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "Event Updated Successfully\n"
        + "Event Updated Successfully\n"
        + "Event Updated Successfully\n"
        + "Event Updated Successfully\n"
        + "Event Updated Successfully\n"
        + "Event Updated Successfully\n"
        + "User is available";
    String createAndEditRecurringEvent = "create calendar --name abc --timezone America/New_York\n"
        + "use calendar --name abc\n"
        + "create event --autoDecline def from 2025-03-25T12:12 to 2025-03-25T12:20\n"
        + "create event --autoDecline defrecur from 2025-03-26T12:12 to 2025-03-26T12:20 "
        + "repeats MT for 2 times\n"
        + "print events from 2025-01-01T12:12 to 2025-12-01T12:12\n"
        + "create event --autoDecline ghirecur from 2025-03-27T12:12 to 2025-03-27T12:20 "
        + "repeats WR until 2025-04-10T12:12\n"
        + "create event --autoDecline allday on 2025-02-12T12:12\n"
        + "create event ijkrecur on 2025-04-12 repeats U for 3 times\n"
        + "create event kilrecuruntil on 2025-03-12 repeats S until 2025-04-16\n"
        + "edit event name def from 2025-03-25T12:12 to 2025-03-25T12:20 with newdef\n"
        + "edit event location newdef from 2025-03-25T12:12 to 2025-03-25T12:20 with loc\n"
        + "edit event description newdef from 2025-03-25T12:12 to 2025-03-25T12:20 with desc\n"
        + "edit event public newdef from 2025-03-25T12:12 to 2025-03-25T12:20 with true\n"
        + "edit event from newdef from 2025-03-25T12:12 to 2025-03-25T12:20 with 2025-03-25T12:13\n"
        + "edit event to newdef from 2025-03-25T12:13 to 2025-03-25T12:20 with 2025-03-25T12:18\n"
        + "show status on 2025-03-10T10:30\n"
        + "exit\n";
    String output = testCommand(createAndEditRecurringEvent, expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testAllFunctionalityWithCopyCalendarsSameTimezone() {
    String expected = "Calendar created\n"
        + "Calendar created\n"
        + "Calendar updated successfully.\n"
        + "Now using calendar: abc\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "- Event [subject='a1', start=2025-06-02T10:00, end=2025-06-02T11:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a2', start=2025-06-02T12:00, end=2025-06-02T13:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a21', start=2025-06-02T14:00, end=2025-06-02T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a3', start=2025-06-03T09:00, end=2025-06-03T10:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a31', start=2025-06-03T11:00, end=2025-06-03T12:00, "
        + "description='', location='', isPrivate=false]\n"
        + "\n"
        + "Copied event successfully\n"
        + "Copied event successfully\n"
        + "Copied event successfully\n"
        + "Now using calendar: cal2\n"
        + "- Event [subject='a1', start=2025-06-10T15:00, end=2025-06-10T16:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a1', start=2025-06-11T10:00, end=2025-06-11T11:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a2', start=2025-06-11T12:00, end=2025-06-11T13:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a21', start=2025-06-11T14:00, end=2025-06-11T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a3', start=2025-06-12T09:00, end=2025-06-12T10:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a31', start=2025-06-12T11:00, end=2025-06-12T12:00, "
        + "description='', location='', isPrivate=false]";
    String commands = "create calendar --name cal --timezone America/New_York\n"
        + "create calendar --name cal2 --timezone America/New_York\n"
        + "edit calendar --name cal --property name abc\n"
        + "use calendar --name abc\n"
        + "create event a1 from 2025-06-02T10:00 to 2025-06-02T11:00\n"
        + "create event a2 from 2025-06-02T12:00 to 2025-06-02T13:00\n"
        + "create event a21 from 2025-06-02T14:00 to 2025-06-02T15:00\n"
        + "create event a3 from 2025-06-03T09:00 to 2025-06-03T10:00\n"
        + "create event a31 from 2025-06-03T11:00 to 2025-06-03T12:00\n"
        + "print events from 2025-06-02T00:00 to 2025-06-04T00:00\n"
        + "copy event a1 on 2025-06-02T10:00 --target cal2 to 2025-06-10T15:00\n"
        + "copy events on 2025-06-02 --target cal2 to 2025-06-11\n"
        + "copy events between 2025-06-03 and 2025-06-04 --target cal2 to 2025-06-12\n"
        + "use calendar --name cal2\n"
        + "print events from 2021-01-01T12:12 to 2025-09-11T12:12\n"
        + "exit\n";
    ICalendarManager manager = new CalendarManager();
    CalendarCommandController controller = new CalendarCommandController(manager);
    InputStream inStream = new ByteArrayInputStream(commands.getBytes());
    Reader reader = new InputStreamReader(inStream);
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintWriter writer = new PrintWriter(outputStream);
    calendarView = new InteractiveCalendarView(controller, reader, writer);
    calendarView.input();
    writer.flush();
    String output = outputStream.toString().trim().replace("\r\n", "\n");
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

  @Test
  public void testAllFunctionalityWithCopyCalendarsDifferentTimezone() {
    String expected = "Calendar created\n"
        + "Now using calendar: testCalendar\n"
        + "Calendar created\n"
        + "Calendar created\n"
        + "Calendar updated successfully.\n"
        + "Now using calendar: abc\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "Event Created Successfully\n"
        + "- Event [subject='a1', start=2025-06-02T10:00, end=2025-06-02T11:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a2', start=2025-06-02T12:00, end=2025-06-02T13:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a21', start=2025-06-02T14:00, end=2025-06-02T15:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a3', start=2025-06-03T09:00, end=2025-06-03T10:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a31', start=2025-06-03T11:00, end=2025-06-03T12:00, "
        + "description='', location='', isPrivate=false]\n"
        + "\n"
        + "Copied event successfully\n"
        + "Copied event successfully\n"
        + "Copied event successfully\n"
        + "Now using calendar: cal2\n"
        + "- Event [subject='a1', start=2025-06-10T15:00, end=2025-06-10T16:00, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a1', start=2025-06-11T19:30, end=2025-06-11T20:30, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a2', start=2025-06-11T21:30, end=2025-06-11T22:30, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a21', start=2025-06-11T23:30, end=2025-06-12T00:30, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a3', start=2025-06-12T18:30, end=2025-06-12T19:30, "
        + "description='', location='', isPrivate=false]\n"
        + "- Event [subject='a31', start=2025-06-12T20:30, end=2025-06-12T21:30, "
        + "description='', location='', isPrivate=false]";
    String createAndEditRecurringEvent = "create calendar --name cal --timezone America/New_York\n"
        + "create calendar --name cal2 --timezone Asia/Kolkata\n"
        + "edit calendar --name cal --property name abc\n"
        + "use calendar --name abc\n"
        + "create event a1 from 2025-06-02T10:00 to 2025-06-02T11:00\n"
        + "create event a2 from 2025-06-02T12:00 to 2025-06-02T13:00\n"
        + "create event a21 from 2025-06-02T14:00 to 2025-06-02T15:00\n"
        + "create event a3 from 2025-06-03T09:00 to 2025-06-03T10:00\n"
        + "create event a31 from 2025-06-03T11:00 to 2025-06-03T12:00\n"
        + "print events from 2025-06-02T00:00 to 2025-06-04T00:00\n"
        + "copy event a1 on 2025-06-02T10:00 --target cal2 to 2025-06-10T15:00\n"
        + "copy events on 2025-06-02 --target cal2 to 2025-06-11\n"
        + "copy events between 2025-06-03 and 2025-06-04 --target cal2 to 2025-06-12\n"
        + "use calendar --name cal2\n"
        + "print events from 2021-01-01T12:12 to 2025-09-11T12:12\n"
        + "exit\n";
    String output = testCommand(createAndEditRecurringEvent, expected);
    assertEquals(expected, output);
    assertTrue(output.contains(expected));
  }

}