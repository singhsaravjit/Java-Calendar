import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import exception.CalendarOperationException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import model.Calendar;
import model.IEvent;
import model.SingleEvent;
import org.junit.Before;
import org.junit.Test;

/**
 * This test class is especially design to test the calendar model without timezone. Creating event,
 * editing events, and printing events.
 */
public class CalendarTest {

  private Calendar cal;

  @Before
  public void setUp() {
    cal = new Calendar();
  }

  @Test
  public void testAddEventPass() {
    IEvent event = new SingleEvent("abc", LocalDateTime.of(2025, 3, 10, 10, 0),
        LocalDateTime.of(2025, 3, 10, 11, 0), "des", "loc", false);
    boolean result = cal.addEvent(event, false);
    assertTrue(result);
    assertEquals(1, cal.getAllEvents().size());
    assertEquals("abc", cal.getAllEvents().get(0).getSubject());
  }

  @Test
  public void testAddEventInvalidTime() {
    IEvent event = new SingleEvent(
        "abc", LocalDateTime.of(2025, 3, 10, 12, 0), LocalDateTime.of(2025, 3, 10, 12, 0),
        "desc", "loc", false);
    boolean result = cal.addEvent(event, false);
    assertFalse(result);
    assertTrue(cal.getAllEvents().isEmpty());
  }

  @Test
  public void testAddEventConflictAutoDecline() {
    IEvent e1 = new SingleEvent("abc", LocalDateTime.of(2025, 3, 10, 10, 0),
        LocalDateTime.of(2025, 3, 10, 11, 0), "", "", false);
    assertTrue(cal.addEvent(e1, false));
    IEvent e2 = new SingleEvent("def", LocalDateTime.of(2025, 3, 10, 10, 30),
        LocalDateTime.of(2025, 3, 10, 11, 30), "", "", false);
    boolean result = cal.addEvent(e2, true);
    assertFalse(result);
    assertEquals(1, cal.getAllEvents().size());
  }

  @Test
  public void testAddEventConflictWithoutAutoDecline() {
    IEvent e1 = new SingleEvent("abc", LocalDateTime.of(2025, 3, 10, 10, 0),
        LocalDateTime.of(2025, 3, 10, 11, 0),
        "", "", false);
    assertTrue(cal.addEvent(e1, false));
    IEvent e2 = new SingleEvent("def", LocalDateTime.of(2025, 3, 10, 10, 30),
        LocalDateTime.of(2025, 3, 10, 11, 30),
        "", "", false);
    boolean result = cal.addEvent(e2, false);
    assertTrue(result);
    assertEquals(2, cal.getAllEvents().size());
  }

  @Test
  public void testAddRecurringEventPass() {
    try {
      boolean result = cal.addRecurringEvent(
          "ghi", LocalDateTime.of(2025, 3, 10, 10, 0),
          LocalDateTime.of(2025, 3, 10, 11, 0), "MT", 2, null, "desc", "loc", false);
      assertTrue(result);
      assertFalse(cal.getAllEvents().isEmpty());
    } catch (CalendarOperationException ex) {
      fail(ex.getMessage());
    }
  }

  @Test(expected = CalendarOperationException.class)
  public void testAddRecurringEventConflict() {
    IEvent e1 = new SingleEvent("abc",
        LocalDateTime.of(2025, 3, 10, 10, 0), LocalDateTime.of(2025, 3, 10, 11, 0), "", "", false);
    cal.addEvent(e1, false);
    cal.addRecurringEvent(
        "def", LocalDateTime.of(2025, 3, 10, 10, 0),
        LocalDateTime.of(2025, 3, 10, 11, 0),
        "M", 2, null, "desc", "loc", false);
  }

  @Test
  public void testEditSingleEventPass() {
    IEvent event = new SingleEvent("abc",
        LocalDateTime.of(2025, 3, 10, 9, 0),
        LocalDateTime.of(2025, 3, 10, 10, 0), "desc", "loc", false);
    cal.addEvent(event, false);
    boolean edited = cal.editSingleEvent("name", "abc", "2025-03-10T09:00", "2025-03-10T10:00",
        "def");
    assertTrue(edited);
    IEvent eAfter = cal.getAllEvents().get(0);
    assertEquals("def", eAfter.getSubject());
  }

  @Test
  public void testEditSingleEventFailNotFound() {
    IEvent event = new SingleEvent("abc",
        LocalDateTime.of(2025, 3, 10, 9, 0), LocalDateTime.of(2025, 3, 10, 10, 0), "", "", false);
    cal.addEvent(event, false);
    boolean edited = cal.editSingleEvent("name",
        "abc", "2025-03-10T09:01", "2025-03-10T10:00", "def");
    assertFalse(edited);
    edited = cal.editSingleEvent("name", "xyz", "2025-03-10T09:00", "2025-03-10T10:00",
        "def");
    assertFalse(edited);
  }

  @Test
  public void testPrintEventsOn() {
    IEvent e1 = new SingleEvent("abc",
        LocalDateTime.of(2025, 3, 12, 10, 0), LocalDateTime.of(2025, 3, 12, 11, 0), "", "", false);
    cal.addEvent(e1, false);
    IEvent e2 = new SingleEvent("def",
        LocalDateTime.of(2025, 3, 13, 10, 0), LocalDateTime.of(2025, 3, 13, 11, 0), "", "", false);
    cal.addEvent(e2, false);

    String printResult = cal.printEventsOn("2025-03-12");
    assertTrue(printResult.contains("abc"));
    assertFalse(printResult.contains("def"));
  }

  @Test
  public void testPrintEventsFrom() {
    cal.addEvent(new SingleEvent("abc", LocalDateTime.of(2025, 3, 10, 9, 35),
        LocalDateTime.of(2025, 3, 10, 10, 0), "", "", false), false);
    cal.addEvent(new SingleEvent("def", LocalDateTime.of(2025, 3, 10, 11, 0),
        LocalDateTime.of(2025, 3, 10, 12, 0), "", "", false), false);
    cal.addEvent(new SingleEvent("ghi", LocalDateTime.of(2025, 3, 11, 9, 0),
        LocalDateTime.of(2025, 3, 11, 10, 0), "", "", false), false);
    String result = cal.printEventsFrom("2025-03-10T09:30", "2025-03-10T11:30");
    assertTrue(result.contains("abc"));
    assertFalse(result.contains("def"));
    assertFalse(result.contains("ghi"));
  }

  @Test
  public void testIsBusy() {
    cal.addEvent(new SingleEvent("abc", LocalDateTime.of(2025, 3, 10, 10, 0),
        LocalDateTime.of(2025, 3, 10, 11, 0), "", "", false), false);
    boolean busy1 = cal.isBusy("2025-03-10T10:30");
    assertTrue(busy1);
    boolean busy2 = cal.isBusy("2025-03-10T11:00");
    assertFalse(busy2);
    boolean busy3 = cal.isBusy("2025-03-10T09:59");
    assertFalse(busy3);
  }

  @Test
  public void testFindEventByNameAndStart() {
    LocalDateTime start = LocalDateTime.of(2025, 3, 10, 10, 0);
    IEvent e1 = new SingleEvent("abc", start, LocalDateTime.of(2025, 3, 10, 11, 0), "", "", false);
    cal.addEvent(e1, false);
    IEvent found = cal.findEventByNameAndStart("abc", start);
    assertNotNull(found);
    assertEquals("abc", found.getSubject());
    IEvent notFound = cal.findEventByNameAndStart("def", start);
    assertNull(notFound);
  }

  @Test
  public void testGetEventsLocalDay() {
    cal.addEvent(new SingleEvent("abc", LocalDateTime.of(2025, 3, 10, 10, 0),
        LocalDateTime.of(2025, 3, 10, 11, 0), "", "", false), false);
    cal.addEvent(new SingleEvent("def", LocalDateTime.of(2025, 3, 10, 12, 0),
        LocalDateTime.of(2025, 3, 10, 13, 0), "", "", false), false);
    cal.addEvent(new SingleEvent("ghi", LocalDateTime.of(2025, 3, 11, 9, 0),
        LocalDateTime.of(2025, 3, 11, 10, 0), "", "", false), false);
    LocalDate day = LocalDate.of(2025, 3, 10);
    assertEquals(2, cal.getEventsInLocalDay(day).size());
  }

  @Test
  public void testGetEventsLocalDateRange() {
    cal.addEvent(new SingleEvent("abc", LocalDateTime.of(2025, 3, 10, 10, 0),
        LocalDateTime.of(2025, 3, 10, 11, 0), "", "", false), false);
    cal.addEvent(new SingleEvent("def", LocalDateTime.of(2025, 3, 11, 9, 0),
        LocalDateTime.of(2025, 3, 11, 10, 0), "", "", false), false);
    cal.addEvent(new SingleEvent("ghi", LocalDateTime.of(2025, 3, 12, 9, 0),
        LocalDateTime.of(2025, 3, 12, 10, 0), "", "", false), false);
    List<IEvent> inRange = cal.getEventsInLocalDateRange(LocalDate.of(2025, 3, 10),
        LocalDate.of(2025, 3, 11));
    assertEquals(2, inRange.size());
  }

  @Test
  public void testEditEventsFromPass() {
    LocalDateTime start = LocalDateTime.of(2025, 3, 15, 9, 0);
    LocalDateTime end = LocalDateTime.of(2025, 3, 15, 10, 0);
    IEvent event = new SingleEvent("Meeting", start, end, "", "", false);
    cal.addEvent(event, false);
    boolean result = cal.editEventsFrom("description", "Meeting", "2025-03-15T09:00", "NewDesc");
    assertTrue(result);
    IEvent updated = cal.getAllEvents().get(0);
    assertEquals("NewDesc", updated.getDescription());
  }

  @Test
  public void testEditEventsFromNoEvent() {
    LocalDateTime start = LocalDateTime.of(2025, 3, 15, 9, 0);
    LocalDateTime end = LocalDateTime.of(2025, 3, 15, 10, 0);
    IEvent event = new SingleEvent("Meeting", start, end, "", "", false);
    cal.addEvent(event, false);
    boolean result = cal.editEventsFrom("description", "WrongName", "2025-03-15T09:00", "NewDesc");
    assertFalse(result);
    assertEquals("", cal.getAllEvents().get(0).getDescription());
  }

  @Test
  public void testEditEventsFromInvalidDate() {
    IEvent event = new SingleEvent("Meeting", LocalDateTime.of(2025, 3, 15, 9, 0),
        LocalDateTime.of(2025, 3, 15, 10, 0), "", "", false);
    cal.addEvent(event, false);
    boolean result = cal.editEventsFrom("name", "Meeting", "2025/03/15T09:00", "NewName");
    assertFalse(result);
    assertEquals("Meeting", cal.getAllEvents().get(0).getSubject());
  }

  @Test
  public void testEditEventsPassOneEvent() {
    IEvent event = new SingleEvent("Team Sync", LocalDateTime.of(2025, 5, 1, 10, 0),
        LocalDateTime.of(2025, 5, 1, 11, 0), "", "", false);
    cal.addEvent(event, false);
    boolean updated = cal.editEvents("location", "Team Sync", "NewRoom");
    assertTrue(updated);
    assertEquals("NewRoom", cal.getAllEvents().get(0).getLocation());
  }

  @Test
  public void testEditEventsPassMoreEvents() {
    IEvent e1 = new SingleEvent("Team Sync", LocalDateTime.of(2025, 5, 1, 10, 0),
        LocalDateTime.of(2025, 5, 1, 11, 0), "", "", false);
    IEvent e2 = new SingleEvent("Team Sync", LocalDateTime.of(2025, 5, 2, 14, 0),
        LocalDateTime.of(2025, 5, 2, 15, 0), "", "", false);
    cal.addEvent(e1, false);
    cal.addEvent(e2, false);
    boolean updated = cal.editEvents("description", "Team Sync", "CommonDesc");
    assertTrue(updated);
    for (IEvent ev : cal.getAllEvents()) {
      assertEquals("CommonDesc", ev.getDescription());
    }
  }

  @Test
  public void testEditEventsNotFound() {
    IEvent e1 = new SingleEvent("MeetingA", LocalDateTime.of(2025, 5, 1, 10, 0),
        LocalDateTime.of(2025, 5, 1, 11, 0), "", "", false);
    cal.addEvent(e1, false);
    boolean updated = cal.editEvents("location", "UnknownName", "AnotherRoom");
    assertFalse(updated);
    assertEquals("", cal.getAllEvents().get(0).getLocation());
  }

  @Test
  public void testUpdateRecurringWeekDaysPass() {
    boolean created = cal.addRecurringEvent("RecEvent", LocalDateTime.of(2025, 3, 10, 9, 0),
        LocalDateTime.of(2025, 3, 10, 10, 0), "M", 2, null, "desc", "loc", false);
    assertTrue(created);
    assertFalse(cal.getAllEvents().isEmpty());
    IEvent occurrence = cal.getAllEvents().get(0);
    assertEquals("RecEvent", occurrence.getSubject());
    boolean edited = cal.editSingleEvent("repeats", "RecEvent", "2025-03-10T09:00",
        "2025-03-10T10:00", "MT");
    assertTrue(edited);
  }

  @Test
  public void testUpdateRecurringWeekDaysInvalid() {
    cal.addRecurringEvent("RecEvent", LocalDateTime.of(2025, 3, 10, 9, 0),
        LocalDateTime.of(2025, 3, 10, 10, 0), "M", 2, null, "desc", "loc", false
    );
    IEvent occurrence = cal.getAllEvents().get(0);
    try {
      cal.editSingleEvent("repeats", "RecEvent", "2025-03-10T09:00", "2025-03-10T10:00", "MM"
      );
      fail("Expected IllegalArgumentException for duplicate weekday 'M' but none thrown");
    } catch (IllegalArgumentException ex) {
      assertTrue(ex.getMessage().contains("Duplicate weekday character"));
    }
  }
}
