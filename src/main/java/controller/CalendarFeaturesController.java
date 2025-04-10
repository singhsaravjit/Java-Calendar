package controller;

import java.time.LocalDateTime;
import model.ICalendar;
import model.ICalendarManager;
import model.IEvent;
import model.SingleEvent;
import util.Constants;


/**
 * This class implements the IFeatures interface. It provides the main functions for managing
 * calendars and events, such as creating calendars, switching calendars, and creating or editing
 * events. All date and time strings are expected in the format.
 */
public class CalendarFeaturesController extends AbstractCalendarController {

  /**
   * This constructor is used to initialize the calendarManager that is used to perform the calendar
   * related operations such as creating the event.
   *
   * @param calendarManager represent the calendarManager object
   */
  public CalendarFeaturesController(ICalendarManager calendarManager) {
    super(calendarManager);
  }

  @Override
  public String createEvent(String subject, String startDateTime, String endDateTime,
      String description, String location, boolean isPrivate, String weekDays, int occurrencesInInt,
      LocalDateTime recurrenceUntil, boolean isRecurring) {
    LocalDateTime start = LocalDateTime.parse(startDateTime, FORMAT);
    LocalDateTime end = LocalDateTime.parse(endDateTime, FORMAT);
    boolean result;
    ICalendar active = calendarManager.getActiveCalendar();
    if (isRecurring) {
      result = active.addRecurringEvent(subject, start, end, weekDays, occurrencesInInt,
          recurrenceUntil,
          description, location, isPrivate);
      return result ? Constants.EVENT_SUCCESSFUL : Constants.NO_ACTIVE_CALENDAR;
    } else {
      IEvent event = new SingleEvent(subject, start, end, description, location, isPrivate);
      result = active.addEvent(event, false);
      return result ? Constants.EVENT_SUCCESSFUL : Constants.NO_ACTIVE_CALENDAR;
    }
  }

  @Override
  public String processInput(String command) {
    return "";
  }

}

