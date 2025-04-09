package model;

import exception.CalendarOperationException;
import importer.CSVImporter;
import importer.IImporter;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import util.Constants;

/**
 * This class is managing multiple calendars by storing them in a map, allowing creation of new
 * calendars, editing existing ones, and switching which calendar is active. It also copy the events
 * possible either from one calendar to another or within same calendar.
 */
public class CalendarManager implements ICalendarManager {

  private final Map<String, ICalendar> calendars;
  private String activeCalendarName;

  /**
   * This constructor is used to initialize a CalendarManager with an empty map of calendars.
   * Initially, there is no active calendar.
   */
  public CalendarManager() {
    this.calendars = new HashMap<>();
    this.activeCalendarName = null;
  }

  @Override
  public void createCalendar(String name, String timezone) {
    if (calendars.containsKey(name.toLowerCase())) {
      throw new IllegalArgumentException("A calendar with that name already exists.");
    }
    ZoneId zone;
    try {
      zone = ZoneId.of(timezone);
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid or unsupported timezone: " + timezone);
    }

    ICalendar newCalendar = new CalendarWithTimeZone(name, zone);
    calendars.put(name.toLowerCase(), newCalendar);
  }


  @Override
  public void editCalendar(String calendarName, String property, String newValue) {
    ICalendar calendar = calendars.get(calendarName.toLowerCase());
    if (calendar == null) {
      throw new IllegalArgumentException("No such calendar: " + calendarName);
    }
    CalendarWithTimeZone calendarWithTimeZone = (CalendarWithTimeZone) calendar;
    switch (property.toLowerCase()) {
      case "name":
        String oldCalendarName = calendarName.toLowerCase();
        if (calendars.containsKey(newValue.toLowerCase())) {
          throw new IllegalArgumentException("Calendar name already exists: " + newValue);
        }
        calendars.remove(oldCalendarName);
        calendarWithTimeZone.setCalendarName(newValue);
        calendars.put(newValue.toLowerCase(), calendarWithTimeZone);
        if (oldCalendarName.equals(activeCalendarName)) {
          activeCalendarName = newValue.toLowerCase();
        }
        break;
      case "timezone":
        ZoneId oldZone = calendarWithTimeZone.getTimeZone();
        ZoneId newZone;
        try {
          newZone = ZoneId.of(newValue);
        } catch (Exception e) {
          throw new IllegalArgumentException("Invalid or unsupported timezone: " + newValue);
        }
        for (IEvent event : calendarWithTimeZone.getEvents()) {
          Instant startInstant = event.getStart().atZone(oldZone).toInstant();
          Instant endInstant = event.getEnd().atZone(oldZone).toInstant();
          LocalDateTime newStartLocalDate = LocalDateTime.ofInstant(startInstant, newZone);
          LocalDateTime newEndLocalDate = LocalDateTime.ofInstant(endInstant, newZone);
          event.setStart(newStartLocalDate);
          event.setEnd(newEndLocalDate);
        }
        calendarWithTimeZone.setTimeZone(newZone);
        break;
      default:
        throw new IllegalArgumentException("Invalid property for calendar: " + property);
    }
  }

  @Override
  public void useCalendar(String calendarName) {
    if (!calendars.containsKey(calendarName.toLowerCase())) {
      throw new IllegalArgumentException("No such calendar: " + calendarName);
    }
    activeCalendarName = calendarName.toLowerCase();
  }


  @Override
  public ICalendar getActiveCalendar() {
    if (activeCalendarName == null) {
      return null;
    }
    return calendars.get(activeCalendarName);
  }


  @Override
  public void copyEvent(String eventName, LocalDateTime eventStartDate,
      String targetCalendar, LocalDateTime targetStartDate) {
    ICalendar source = getActiveCalendar();
    if (source == null) {
      throw new IllegalArgumentException(Constants.NO_ACTIVE_CALENDAR);
    }
    ICalendar dest = calendars.get(targetCalendar.toLowerCase());
    if (dest == null) {
      throw new IllegalArgumentException(Constants.NO_TARGET_CALENDAR + targetCalendar);
    }

    IEvent toCopy = source.findEventByNameAndStart(eventName, eventStartDate);
    if (toCopy == null) {
      throw new IllegalArgumentException("No event found with that name and start time.");
    }
    long durationMinutes = java.time.Duration.between(toCopy.getStart(), toCopy.getEnd())
        .toMinutes();
    LocalDateTime newEndDate = targetStartDate.plusMinutes(durationMinutes);
    IEvent newEvent = new SingleEvent(
        toCopy.getSubject(),
        targetStartDate,
        newEndDate,
        toCopy instanceof AbstractEvent ? ((AbstractEvent) toCopy).description : "",
        toCopy instanceof AbstractEvent ? ((AbstractEvent) toCopy).location : "",
        toCopy instanceof AbstractEvent ? ((AbstractEvent) toCopy).isPrivate : false
    );

    boolean added = dest.addEvent(newEvent, false);
    if (!added) {
      throw new IllegalArgumentException("Copy failed due to conflict in target calendar.");
    }
  }

  @Override
  public void copyEventsOn(String sourceDate, String targetCalendar, String targetDate) {
    SourceDestPair pair = getSourceAndDestCalendars(targetCalendar);
    CalendarWithTimeZone sourceCal = pair.sourceCal;
    CalendarWithTimeZone destCal = pair.destCal;
    LocalDate sDate = LocalDate.parse(sourceDate);
    LocalDate tDate = LocalDate.parse(targetDate);

    ZoneId sourceZone = sourceCal.getTimeZone();
    ZoneId destZone = destCal.getTimeZone();

    var eventsOnSourceDay = sourceCal.getEventsInLocalDay(sDate);
    if (eventsOnSourceDay == null || eventsOnSourceDay.isEmpty()) {
      throw new CalendarOperationException("No events found on given interval");
    }

    for (IEvent ev : eventsOnSourceDay) {
      LocalDateTime newStartInSourceZone = LocalDateTime.of(tDate, ev.getStart().toLocalTime());
      copySingleEvent(ev, newStartInSourceZone, sourceZone, destZone, destCal);
    }
  }


  @Override
  public void copyEventsBetween(String startDate, String endDate,
      String targetCalendar, String targetStartDate) {
    SourceDestPair pair = getSourceAndDestCalendars(targetCalendar);
    CalendarWithTimeZone sourceCalendar = pair.sourceCal;
    CalendarWithTimeZone destinationCal = pair.destCal;
    LocalDate sDate = LocalDate.parse(startDate);
    LocalDate eDate = LocalDate.parse(endDate);
    if (!sDate.isBefore(eDate)) {
      throw new CalendarOperationException(Constants.START_DATE_AFTER_END_DATE);
    }
    LocalDate tDate = LocalDate.parse(targetStartDate);

    ZoneId sourceZone = sourceCalendar.getTimeZone();
    ZoneId destZone = destinationCal.getTimeZone();

    var eventsInRange = sourceCalendar.getEventsInLocalDateRange(sDate, eDate);
    if (eventsInRange == null || eventsInRange.isEmpty()) {
      throw new CalendarOperationException("No events found on given interval");
    }

    for (IEvent ev : eventsInRange) {
      LocalDate oldStartDate = ev.getStart().toLocalDate();
      long relativeDayOffset = java.time.temporal.ChronoUnit.DAYS.between(sDate, oldStartDate);

      LocalDate newStartDateInSource = tDate.plusDays(relativeDayOffset);

      LocalDateTime newStartInSourceZone = LocalDateTime.of(
          newStartDateInSource,
          ev.getStart().toLocalTime()
      );
      copySingleEvent(ev, newStartInSourceZone, sourceZone, destZone, destinationCal);
    }
  }

  /**
   * This method is used to copy a single event from one calendar to another calendar.
   *
   * @param original             the event that needs to be copied.
   * @param newStartInSourceZone the new start date time at which the copied event will be started
   *                             in target calendar.
   * @param sourceZone           the zone id of the source calendar.
   * @param destZone             the zone id of the destination calendar.
   * @param destination          represents the destination calendar.
   */
  private void copySingleEvent(IEvent original,
      LocalDateTime newStartInSourceZone, ZoneId sourceZone, ZoneId destZone,
      ICalendar destination) {

    Instant startInstant = newStartInSourceZone.atZone(sourceZone).toInstant();
    LocalDateTime finalStart = LocalDateTime.ofInstant(startInstant, destZone);
    Instant oldStartInstant = original.getStart().atZone(sourceZone).toInstant();
    Instant oldEndInstant = original.getEnd().atZone(sourceZone).toInstant();
    long durationMin = java.time.Duration.between(oldStartInstant, oldEndInstant).toMinutes();
    LocalDateTime finalEnd = finalStart.plusMinutes(durationMin);
    IEvent copy = new SingleEvent(original.getSubject(), finalStart, finalEnd,
        ((AbstractEvent) original).description, ((AbstractEvent) original).location,
        ((AbstractEvent) original).isPrivate
    );
    boolean added = destination.addEvent(copy, false);
    if (!added) {
      throw new IllegalArgumentException(
          "Could not copy event '" + original.getSubject() + "' due to conflict in target calendar."
      );
    }
  }

  /**
   * This represents a static inner wrapper class that holds the source and destination calendars
   * that can be used while copying events.
   */
  private static class SourceDestPair {

    final CalendarWithTimeZone sourceCal;
    final CalendarWithTimeZone destCal;

    /**
     * This constructor is used to initialize the source calendar and destination calendar in which
     * we need to perform the copy operation.
     *
     * @param sourceCal the source calendar from which events need to be copied.
     * @param destCal   the destination calendar to which events need to be copied.
     */
    private SourceDestPair(CalendarWithTimeZone sourceCal, CalendarWithTimeZone destCal) {
      this.sourceCal = sourceCal;
      this.destCal = destCal;
    }
  }

  /**
   * This method is used to retrieves the active calendar and the target calendar from the map. This
   * method will throw errors if there's no active calendar or if the target doesn't exist.
   *
   * @param targetCal represents the name of the target calendar.
   * @return object of SourceDestPair that holds both source and destination calendars.
   */
  private SourceDestPair getSourceAndDestCalendars(String targetCal) {
    ICalendar source = getActiveCalendar();
    if (source == null) {
      throw new IllegalArgumentException("No active calendar in use.");
    }
    ICalendar dest = calendars.get(targetCal.toLowerCase());
    if (dest == null) {
      throw new IllegalArgumentException("Target calendar does not exist: " + targetCal);
    }
    CalendarWithTimeZone sourceCal = (CalendarWithTimeZone) source;
    CalendarWithTimeZone destCal = (CalendarWithTimeZone) dest;
    return new SourceDestPair(sourceCal, destCal);
  }

  /**
   * This method is used to import the calendar with the file provided to it.
   *
   * @param fileName represents the name of the file from which the new calendar needs to be
   *                 imported.
   * @return the success method along with number of events if everything works properly otherwise
   *         will return the error message if something goes wrong.
   */
  public String importCalendar(String fileName) {
    ICalendar activeCal = getActiveCalendar();
    if (activeCal == null) {
      return "Error: No active calendar available.";
    }
    IImporter importer = new CSVImporter();
    return importer.importCalendar(activeCal, fileName);
  }

  @Override
  public ZoneId getActiveCalendarTimezone() {
    CalendarWithTimeZone c = (CalendarWithTimeZone) getActiveCalendar();
    return c.getTimeZone();
  }
}
