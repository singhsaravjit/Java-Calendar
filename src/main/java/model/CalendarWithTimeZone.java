package model;

import exception.CalendarOperationException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import util.Constants;

/**
 * This method is used to declare multiple calendars with same/different time zones. Each calendar
 * that uses a specific time zone and name. It extends AbstractCalendar class and also overrides
 * some methods to check the conflicts in different manner and make use of different time zone
 * logic.
 */
public class CalendarWithTimeZone extends AbstractCalendar {

  private String calendarName;
  private ZoneId zoneId;

  /**
   * This constructor is used to initialize a new calendar with a given name and time zone.
   *
   * @param calendarName the name of the calendar.
   * @param zoneId       the time zone that is of the calendar.
   */
  public CalendarWithTimeZone(String calendarName, ZoneId zoneId) {
    super();
    this.calendarName = calendarName;
    this.zoneId = zoneId;
  }

  public void setCalendarName(String newName) {
    this.calendarName = newName;
  }

  public ZoneId getTimeZone() {
    return zoneId;
  }

  public void setTimeZone(ZoneId newZone) {
    this.zoneId = newZone;
  }

  @Override
  public boolean addEvent(IEvent event, boolean autoDecline) {
    if (!event.getStart().isBefore(event.getEnd())) {
      throw new CalendarOperationException(Constants.START_TIME_AFTER_END_TIME);
    }
    for (IEvent e : events) {
      if (e.conflictWith(event)) {
        throw new CalendarOperationException(Constants.CONFLICT_EVENTS);
      }
    }
    events.add(event);
    return true;
  }

  @Override
  public boolean editSingleEvent(String property, String eventName, String startStr, String endStr,
                                 String newValue) {

    LocalDateTime startDateTime;
    LocalDateTime endDateTime;
    try {
      startDateTime = LocalDateTime.parse(startStr, format);
      endDateTime = LocalDateTime.parse(endStr, format);
    } catch (Exception e) {
      throw new CalendarOperationException("Invalid format for start-date");
    }
    List<IEvent> tempList = cloneEvents(this.events);
    for (IEvent e : tempList) {
      if (e.getSubject().equalsIgnoreCase(eventName)
          && e.getStart().equals(startDateTime)
          && e.getEnd().equals(endDateTime)) {
        updateEvent(e, property, newValue);
        if (propertyRequiresSimpleConflictCheck(property)) {
          if (hasConflictInList(e, tempList)) {
            throw new CalendarOperationException(Constants.CONFLICT_EVENTS);
          }
        }
        this.events.clear();
        this.events.addAll(tempList);
        return true;
      }
    }

    return false;
  }

  @Override
  public boolean editEventsFrom(String property, String eventName, String startStr,
                                String newValue) {
    LocalDateTime fromDateTime;
    try {
      fromDateTime = LocalDateTime.parse(startStr, format);
    } catch (Exception e) {
      throw new CalendarOperationException("Invalid date format for 'from' time");
    }
    List<IEvent> tempList = cloneEvents(this.events);
    boolean updated = false;
    for (IEvent e : tempList) {
      if (e.getSubject().equalsIgnoreCase(eventName)
          && !e.getStart().isBefore(fromDateTime)) {
        updateEvent(e, property, newValue);
        if (propertyRequiresSimpleConflictCheck(property)) {
          if (hasConflictInList(e, tempList)) {
            throw new CalendarOperationException(Constants.CONFLICT_EVENTS);
          }
        }
        updated = true;
      }
    }
    this.events.clear();
    this.events.addAll(tempList);
    return updated;
  }

  @Override
  public boolean editEvents(String property, String eventName, String newValue) {
    List<IEvent> tempList = cloneEvents(this.events);
    boolean updated = false;
    for (IEvent e : tempList) {
      if (e.getSubject().equalsIgnoreCase(eventName)) {
        updateEvent(e, property, newValue);
        if (propertyRequiresSimpleConflictCheck(property)) {
          if (hasConflictInList(e, tempList)) {
            throw new CalendarOperationException(Constants.CONFLICT_EVENTS);
          }
        }
        updated = true;
      }
      if (checkRecurringProperty(property)) {
        {
          SingleEvent s = (SingleEvent) e;
          if (s.getRecurringEventId() != null) {
            break;
          }
        }
      }
    }
    if (!checkRecurringProperty(property)) {
      this.events.clear();
      this.events.addAll(tempList);
    }
    return updated;
  }

  /**
   * Helper function to check conflict with existing events.
   *
   * @param updatedEvent the updated event
   * @param list         the list of existing events
   * @return true or false by checking conflicts
   */
  private boolean hasConflictInList(IEvent updatedEvent, List<IEvent> list) {
    for (IEvent other : list) {
      if (other != updatedEvent && other.conflictWith(updatedEvent)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Helper function to check recurring property value.
   *
   * @param property the property name
   * @return true if it is recurring event property
   */
  private boolean checkRecurringProperty(String property) {
    return Objects.equals(property, "repeats") || Objects.equals(property, "for") ||
        Objects.equals(
            property, "until");
  }

  /**
   * Creates a deep copy of the event list so we can safely test changes without affecting the
   * original.
   */
  private List<IEvent> cloneEvents(List<IEvent> original) {
    List<IEvent> copy = new ArrayList<>();
    for (IEvent e : original) {
      copy.add(cloneEvent((SingleEvent) e));
    }
    return copy;
  }

  /**
   * Clones a single event. How you do this depends on your IEvent/SingleEvent classes. You might
   * need a copy constructor, a manual copy, or a 'clone' method if you define one.
   */
  private IEvent cloneEvent(SingleEvent event) {
    SingleEvent copySingleEvent = new SingleEvent(event.getSubject(), event.getStart(),
        event.getEnd(), event.getDescription(), event.getLocation(), event.getPrivate());
    copySingleEvent.setRecurringEventId(event.getRecurringEventId());
    return copySingleEvent;
  }

  /**
   * Updates the occurrences of a recurring event by removing the old occurrences and adding new
   * ones.
   *
   * @param re the RecurringEvent to update
   */
  @Override
  public void updateRecurringEvent(RecurringEvent re) {
    List<IEvent> toRemove = new ArrayList<>();
    for (IEvent e : getEvents()) {
      SingleEvent se = (SingleEvent) e;
      if (se.getRecurringEventId() != null && se.getRecurringEventId().equals(re.getId())) {
        toRemove.add(e);
      }
    }
    getEvents().removeAll(toRemove);
    List<SingleEvent> newOccurrences = re.generateOccurrences();
    for (SingleEvent se : newOccurrences) {
      for (IEvent other : events) {
        if (other.conflictWith(se)) {
          getEvents().addAll(toRemove);
          throw new IllegalArgumentException(
              "Failed to update recurring event: new occurrence conflicts with another event."
          );
        }
      }
    }
    getEvents().addAll(newOccurrences);
  }

  /**
   * This private helper method is used to check the conflicts either at the initial stage or at the
   * final stage.
   *
   * @param property the property that needs to be checked.
   * @return false if any of the property found otherwise true.
   */
  private boolean propertyRequiresSimpleConflictCheck(String property) {
    switch (property.toLowerCase()) {
      case "for":
      case "until":
      case "repeats":
      case "name":
      case "description":
      case "location":
      case "private":
      case "public":
        return false;
      default:
        return true;
    }
  }
}
