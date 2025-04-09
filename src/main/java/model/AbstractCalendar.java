package model;

import exception.CalendarOperationException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import util.Constants;

/**
 * This Abstract class is used for calendars that can store single and recurring events, as well as
 * perform various operations like adding, editing, and printing events. This abstract class can be
 * extended by various subclasses like one for single calendar model and other for multi-calendar
 * model.
 */
public abstract class AbstractCalendar implements ICalendar {

  final List<IEvent> events;
  final Map<String, IEvent> recurringParents;
  final DateTimeFormatter format = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm")
      .withResolverStyle(ResolverStyle.STRICT);
  final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd");


  /**
   * Constructs a new Calendar instance with empty event lists.
   */
  public AbstractCalendar() {
    events = new ArrayList<>();
    recurringParents = new HashMap<>();
  }

  /**
   * This method is used to add a single event to the calendar. If autoDecline is true, the method
   * returns false if there's a conflict with existing events. If there's no conflict or autoDecline
   * is false, the event will be created.
   *
   * @param event       the event to be added.
   * @param autoDecline if true, no event will be created if there is a conflict.
   * @return true if event created successfully else false.
   */
  @Override
  public boolean addEvent(IEvent event, boolean autoDecline) {
    if (!event.getStart().isBefore(event.getEnd())) {
      return false;
    }
    for (IEvent e : events) {
      if (e.conflictWith(event)) {
        if (autoDecline) {
          return false;
        }
        break;
      }
    }
    events.add(event);
    return true;
  }

  /**
   * This method is used to create a recurring event to the calendar by creating all its
   * occurrences, checking for conflicts, and generating individual single event instances.
   *
   * @param eventName         the name or subject of the event.
   * @param startDateTime     the start date and time given by the user.
   * @param endDateTime       the end date and time given by the user.
   * @param recurrenceDaysStr represent days on which the event recurs.
   * @param occurrences       represents number of times the event should occur.
   * @param recurrenceUntil   represent the date until which the event recurs.
   * @param description       a description of the event.
   * @param location          the location where the event takes place.
   * @param isPrivate         whether the event is private or public.
   * @return return true if the event is created else throw the exception.
   */
  @Override
  public boolean addRecurringEvent(String eventName, LocalDateTime startDateTime,
      LocalDateTime endDateTime, String recurrenceDaysStr, int occurrences,
      LocalDateTime recurrenceUntil, String description, String location, boolean isPrivate) {

    if (!startDateTime.isBefore(endDateTime)) {
      throw new CalendarOperationException("Start time should be before End time");
    }
    if (!startDateTime.toLocalDate().equals(endDateTime.toLocalDate()) && !(
        endDateTime.toLocalDate().equals(startDateTime.toLocalDate().plusDays(1))
            && endDateTime.toLocalTime().equals(LocalTime.MIDNIGHT))) {
      throw new CalendarOperationException("Event should be created on the same day");
    }
    if (validateWeekDays(recurrenceDaysStr) != null) {
      throw new CalendarOperationException(validateWeekDays(recurrenceDaysStr));
    }
    RecurringEvent re = new RecurringEvent(eventName, startDateTime, endDateTime,
        description, location, isPrivate, recurrenceDaysStr, occurrences, recurrenceUntil);

    List<SingleEvent> generated = re.generateOccurrences();
    for (IEvent g : generated) {
      for (IEvent existing : events) {
        if (existing.conflictWith(g)) {
          throw new CalendarOperationException("Conflict with existing event");
        }
      }
    }
    recurringParents.put(re.getId(), re);
    events.addAll(generated);
    return true;
  }

  /**
   * This method is to edit a single event that matches the given name, start, and end time, and we
   * can change the specified property to the new value.
   *
   * @param property  the property to be edited
   * @param eventName the name of the event to be edited
   * @param startStr  the start datetime of the event
   * @param endStr    the end datetime of the event
   * @param newValue  the new value to update the property with
   * @return return true if the event is edited else false.
   */
  @Override
  public boolean editSingleEvent(String property, String eventName, String startStr, String endStr,
      String newValue) {
    LocalDateTime startDateTime;
    LocalDateTime endDateTime;
    try {
      startDateTime = LocalDateTime.parse(startStr, format);
      endDateTime = LocalDateTime.parse(endStr, format);
    } catch (Exception e) {
      return false;
    }
    for (IEvent e : events) {
      if (e.getSubject().equalsIgnoreCase(eventName) && e.getStart().equals(startDateTime)
          && e.getEnd().equals(endDateTime)) {
        SingleEvent se = (SingleEvent) e;
        updateEvent(se, property, newValue);
        return true;
      }
    }
    return false;
  }

  @Override
  public boolean editEventsFrom(String property, String eventName, String startStr,
      String newValue) {
    LocalDateTime startDateTime;
    try {
      startDateTime = LocalDateTime.parse(startStr, format);
    } catch (Exception e) {
      return false;
    }
    for (IEvent e : events) {
      if (e.getSubject().equalsIgnoreCase(eventName) && e.getStart().equals(startDateTime)) {
        updateEvent(e, property, newValue);
        return true;
      }
    }
    return false;
  }

  @Override
  public boolean editEvents(String property, String eventName, String newValue) {
    boolean updated = false;
    List<IEvent> eventsCopy = new ArrayList<>(events);
    for (IEvent e : eventsCopy) {
      if (e.getSubject().equalsIgnoreCase(eventName)) {
        updateEvent(e, property, newValue);
        updated = true;
      }
    }
    return updated;
  }

  @Override
  public String printEventsOn(String dateStr) {
    LocalDate date;
    try {
      date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    } catch (Exception e) {
      return "Error: Invalid date format. Expected yyyy-MM-dd.";
    }
    List<IEvent> eventsOnDate = events.stream()
        .filter(e -> e.getStart().toLocalDate().equals(date))
        .collect(Collectors.toList());
    if (eventsOnDate.isEmpty()) {
      return "No events found on " + dateStr;
    }
    StringBuilder sb = new StringBuilder();
    for (IEvent e : eventsOnDate) {
      sb.append("- ").append(e.toString()).append("\n");
    }
    return sb.toString();
  }

  @Override
  public String printEventsFrom(String startStr, String endStr) {
    LocalDateTime startDateTime;
    LocalDateTime endDateTime;
    try {
      startDateTime = LocalDateTime.parse(startStr, format);
      endDateTime = LocalDateTime.parse(endStr, format);
    } catch (Exception e) {
      return "Error: Invalid date/time format. Expected yyyy-MM-dd'T'HH:mm.";
    }
    if (!startDateBeforeEndDate(startDateTime, endDateTime)) {
      return "End date is before start date";
    }
    List<IEvent> eventsInRange = events.stream()
        .filter(e -> !e.getStart().isBefore(startDateTime) && !e.getEnd().isAfter(endDateTime))
        .collect(Collectors.toList());
    if (eventsInRange.isEmpty()) {
      return "No events found between " + startStr + " and " + endStr;
    }
    StringBuilder sb = new StringBuilder();
    for (IEvent e : eventsInRange) {
      sb.append("- ").append(e.toString()).append("\n");
    }
    return sb.toString();
  }

  @Override
  public boolean isBusy(String dateTimeStr) {
    LocalDateTime dt;
    try {
      dt = LocalDateTime.parse(dateTimeStr, format);
    } catch (Exception e) {
      return false;
    }
    for (IEvent e : events) {
      if (!dt.isBefore(e.getStart()) && dt.isBefore(e.getEnd())) {
        return true;
      }
    }
    return false;
  }

  @Override
  public void updateEvent(IEvent event, String property, String newValue) {
    switch (property.toLowerCase()) {
      case "name":
      case "subject":
        event.setSubject(newValue);
        break;
      case "description":
        event.setDescription(newValue);
        break;
      case "location":
        event.setLocation(newValue);
        break;
      case "public":
        event.setPrivate(!newValue.equals("true"));
        break;
      case "private":
        event.setPrivate(newValue.equals("true"));
        break;
      case "from": {
        updateStartTime(event, newValue);
        break;
      }
      case "to": {
        updateEndTime(event, newValue);
        break;
      }
      case "repeats": {
        updateRecurringEventWeekDays(event, newValue);
        break;
      }
      case "for": {
        updateRecurringEventOccurrences(event, newValue);
        break;
      }
      case "until": {
        updateRecurringEventUntil(event, newValue);
        break;
      }
      default:
        break;
    }
  }

  /**
   * This method parses the new start time from the string using the specified DateTimeFormatter and
   * checks that the new start time is before the event's current end time. If the new start time is
   * not before the end time, or if the provided string cannot be parsed, an
   * IllegalArgumentException is thrown.
   *
   * @param event    the event whose start time is to be updated
   * @param newValue the new start time as a string
   * @throws IllegalArgumentException if the new start time is not before the event's end time or if
   *                                  the new start time string is invalid
   */
  private void updateStartTime(IEvent event, String newValue) {
    try {
      LocalDateTime newStart = LocalDateTime.parse(newValue, format);
      if (!newStart.isBefore(event.getEnd())) {
        throw new IllegalArgumentException("Start time must be before end time");
      }
      event.setStart(newStart);
    } catch (DateTimeParseException ex) {
      throw new IllegalArgumentException("Invalid date/time format for 'from'");
    }
  }

  /**
   * This method parses the new end time from the string using the specified DateTimeFormatter and
   * checks that the event's current start time is before the new end time. If the new end time is
   * not after the start time, or if the provided string cannot be parsed, an
   * IllegalArgumentException is thrown.
   *
   * @param event    the event whose end time is to be updated
   * @param newValue the new end time as a string
   * @throws IllegalArgumentException if the new end time is not after the event's start time or if
   *                                  the new end time string is invalid
   */
  private void updateEndTime(IEvent event, String newValue) {
    try {
      LocalDateTime newEnd = LocalDateTime.parse(newValue, format);
      if (!event.getStart().isBefore(newEnd)) {
        throw new IllegalArgumentException("End time must be after start time");
      }
      event.setEnd(newEnd);
    } catch (DateTimeParseException ex) {
      throw new IllegalArgumentException("Invalid date/time format for 'to'");
    }
  }

  /**
   * This method retrieves the parent recurring event associated with the specified event. If such a
   * recurring event exists, it validates the new weekdays string using validateWeekDays. If
   * validation fails, an IllegalArgumentException is thrown with the error message. Otherwise, the
   * new weekdays string is set on the recurring event, and an update is attempted via
   * updateRecurringEvent. If the update fails, an exception is thrown.
   *
   * @param event    the event whose parent recurring event will be updated
   * @param newValue the new weekdays string to be set
   * @throws IllegalArgumentException if the weekdays string is invalid or if updating the recurring
   *                                  event fails
   */
  void updateRecurringEventWeekDays(IEvent event, String newValue) {
    IEvent re = getParentRecurringEvent(event);
    RecurringEvent r = (RecurringEvent) re;
    if (r != null) {
      String err = validateWeekDays(newValue);
      if (err != null) {
        throw new IllegalArgumentException(err);
      }
      r.setSubject(event.getSubject());
      r.setDescription(event.getDescription());
      r.setLocation(event.getLocation());
      r.setPrivate(event.getPrivate());
      r.setRecurrenceDaysStr(newValue);
      updateRecurringEvent(r);
    }
  }


  /**
   * This method retrieves the parent recurring event associated with the specified event. If a
   * recurring event is found, it first checks whether the event has occurrences. If the event has
   * no occurrences, an IllegalArgumentException is thrown. Then, it attempts to parse the new
   * recurrence number from the provided string. If parsing fails, an exception is thrown with a
   * corresponding message.
   *
   * @param event    the event whose parent recurring event is to be updated
   * @param newValue the new recurrence number as a string
   * @throws IllegalArgumentException if the event has no occurrences, if the recurrence number is
   *                                  invalid, or if updating the recurring event fails
   */
  void updateRecurringEventOccurrences(IEvent event, String newValue) {
    IEvent re = getParentRecurringEvent(event);
    RecurringEvent r = (RecurringEvent) re;
    if (r != null) {
      if (r.getOccurrences() == -1) {
        throw new IllegalArgumentException("Event has no occurrences");
      }
      int newOccurrences;
      newOccurrences = Integer.parseInt(newValue);
      if (newOccurrences < 0 || newOccurrences == 0) {
        throw new IllegalArgumentException("Occurrences should be positive number");
      }
      r.setSubject(event.getSubject());
      r.setDescription(event.getDescription());
      r.setLocation(event.getLocation());
      r.setPrivate(event.getPrivate());
      r.setOccurrences(newOccurrences);
      updateRecurringEvent(r);
    }
  }

  /**
   * This method retrieves the parent recurring event associated with the provided event. If such a
   * recurring event exists, it verifies that the event has a recurrence until date. It then
   * attempts to parse the new until date using the provided DateTimeFormatter. If parsing fails or
   * if the recurring event does not have a recurrence until date, an IllegalArgumentException is
   * thrown. Finally, the new date is set, and the recurring event is updated.
   *
   * @param event    the event whose parent recurring events recurrence end date is to be updated
   * @param newValue the new recurrence end date as a string
   * @throws IllegalArgumentException if the recurring event has no recurrence until date, the date
   *                                  string is invalid, or updating the recurring event fails
   */
  void updateRecurringEventUntil(IEvent event, String newValue) {
    IEvent re = getParentRecurringEvent(event);
    RecurringEvent r = (RecurringEvent) re;
    if (r != null) {
      if (r.getRecurrenceUntil() == null) {
        throw new IllegalArgumentException("Event has no recurrence until");
      }
      LocalDateTime newUntil;
      try {
        newUntil = LocalDate.parse(newValue, dateFormat).atStartOfDay();
      } catch (Exception ex) {
        throw new IllegalArgumentException("Invalid date/time format for 'until'");
      }
      r.setSubject(event.getSubject());
      r.setDescription(event.getDescription());
      r.setLocation(event.getLocation());
      r.setPrivate(event.getPrivate());
      r.setRecurrenceUntil(newUntil);
      updateRecurringEvent(r);
    }
  }

  /**
   * Updates the occurrences of a recurring event by removing the old occurrences and adding new
   * ones.
   *
   * @param re the RecurringEvent to update
   */
  void updateRecurringEvent(RecurringEvent re) {
    List<IEvent> toRemove = new ArrayList<>();
    for (IEvent e : getEvents()) {
      SingleEvent se = (SingleEvent) e;
      if (se.getRecurringEventId() != null && se.getRecurringEventId().equals(re.getId())) {
        toRemove.add(e);
      }
    }
    getEvents().removeAll(toRemove);
    List<SingleEvent> newOccurrences = re.generateOccurrences();
    getEvents().addAll(newOccurrences);
  }

  /**
   * Retrieves the parent recurring event for a given event occurrence.
   *
   * @param e the event occurrence for which to find the parent recurring event
   * @return the parent RecurringEvent if found or null otherwise
   */
  private IEvent getParentRecurringEvent(IEvent e) {
    String rid = ((SingleEvent) e).getRecurringEventId();
    if (rid == null) {
      return null;
    }
    return getRecurringEventById(rid);
  }

  /**
   * Retrieves a recurring event by its unique identifier.
   *
   * @param id the unique identifier of the recurring event
   * @return the RecurringEvent corresponding to the given ID, or null if not found
   */
  private IEvent getRecurringEventById(String id) {
    return recurringParents.get(id);
  }

  /**
   * This method is used to find the event object by given properties: name and start date.
   *
   * @param eventName the name of the event to find.
   * @param start     the start time of the event to find.
   * @return the matching event if found otherwise return null.
   */
  @Override
  public IEvent findEventByNameAndStart(String eventName, LocalDateTime start) {
    for (IEvent e : events) {
      if (e.getSubject().equalsIgnoreCase(eventName) && e.getStart().equals(start)) {
        return e;
      }
    }
    return null;
  }

  /**
   * This method is to find all the events that start on specific date.
   *
   * @param localDate the date at which we need to find the events.
   * @return the events found on that particular date if present otherwise null.
   */
  @Override
  public List<IEvent> getEventsInLocalDay(LocalDate localDate) {
    return events.stream()
        .filter(e -> e.getStart().toLocalDate().equals(localDate)).collect(Collectors.toList());
  }

  @Override
  public List<IEvent> getEventsInLocalDateRange(LocalDate start, LocalDate end) {
    return events.stream()
        .filter(e -> {
          LocalDate d = e.getStart().toLocalDate();
          return (!d.isBefore(start) && !d.isAfter(end));
        }).collect(Collectors.toList());
  }

  /**
   * This method is to return the list of all events present.
   *
   * @return the list of the events.
   */
  @Override
  public List<IEvent> getAllEvents() {
    return new ArrayList<>(this.events);
  }

  /**
   * Checks if the start datetime occurs before the end datetime.
   *
   * @param startDateTime the start datetime
   * @param endDateTime   the end datetime
   * @return true if the start is before the end or false otherwise
   */
  private boolean startDateBeforeEndDate(LocalDateTime startDateTime, LocalDateTime endDateTime) {
    return startDateTime.isBefore(endDateTime);
  }

  /**
   * Returns the list of events in the calendar.
   *
   * @return a List of IEvent objects
   */
  List<IEvent> getEvents() {
    return events;
  }

  /**
   * Validates the provided weekday characters for recurring events.
   *
   * @param weekDays a String representing weekday characters
   * @return null if valid otherwise, an error message describing the invalid input
   */
  private String validateWeekDays(String weekDays) {
    Set<Character> seen = new HashSet<>();
    for (int i = 0; i < weekDays.length(); i++) {
      char c = Character.toUpperCase(weekDays.charAt(i));
      if (Constants.ALLOWED_WEEKDAYS.indexOf(c) == -1) {
        return "Invalid weekday character: " + c;
      }
      if (!seen.add(c)) {
        return "Duplicate weekday character: " + c;
      }
    }
    return null;
  }

}
