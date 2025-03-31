package model;

import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a recurring calendar event. This class extends AbstractEvent to provide functionality
 * for recurring events. A recurring event is defined by the days on which it recurs, a number of
 * occurrences or an end date, and the event details. It can generate individual event occurrences
 * based on its recurrence rules.
 */
public class RecurringEvent extends AbstractEvent {

  private String recurrenceDaysStr;
  private int occurrences;
  private LocalDateTime recurrenceUntil;
  private final String id;


  /**
   * Constructs a new RecurringEvent with the specified details.
   *
   * @param subject           the subject or title of the event
   * @param start             the start date and time of the first occurrence
   * @param end               the end date and time of the first occurrence
   * @param description       a description of the event
   * @param location          the location where the event takes place
   * @param isPrivate         whether the event is private
   * @param recurrenceDaysStr a string representing the days on which the event recurs
   * @param occurrences       the number of times the event should occur (if greater than 0)
   * @param recurrenceUntil   the date until which the event recurs (inclusive)
   */
  public RecurringEvent(String subject, LocalDateTime start, LocalDateTime end, String description,
      String location, boolean isPrivate, String recurrenceDaysStr, int occurrences,
      LocalDateTime recurrenceUntil) {
    super(subject, start, end, description, location, isPrivate);
    this.recurrenceDaysStr = recurrenceDaysStr;
    this.occurrences = occurrences;
    this.recurrenceUntil = recurrenceUntil;
    this.id = UUID.randomUUID().toString();
  }

  /**
   * Retrieves the unique identifier for this recurring event series.
   *
   * @return a String representing the event series ID
   */
  public String getId() {
    return id;
  }

  /**
   * Sets the string representing the recurrence days.
   *
   * @param recurrenceDaysStr a String with characters denoting the days on which the event recurs
   */
  public void setRecurrenceDaysStr(String recurrenceDaysStr) {
    this.recurrenceDaysStr = recurrenceDaysStr;
  }

  /**
   * Retrieves the number of occurrences for this recurring event.
   *
   * @return an int representing the number of times the event should occur
   */
  public int getOccurrences() {
    return occurrences;
  }

  /**
   * Sets the number of occurrences for this recurring event.
   *
   * @param occurrences an int specifying the number of times the event should occur
   */
  public void setOccurrences(int occurrences) {
    this.occurrences = occurrences;
  }

  /**
   * Retrieves the date until which the event recurs.
   *
   * @return a LocalDate representing the recurrence end date
   */
  public LocalDateTime getRecurrenceUntil() {
    return recurrenceUntil;
  }

  /**
   * Sets the date until which the event recurs.
   *
   * @param recurrenceUntil a LocalDate specifying the recurrence end date
   */
  public void setRecurrenceUntil(LocalDateTime recurrenceUntil) {
    this.recurrenceUntil = recurrenceUntil;
  }


  /**
   * Generates a list of single event occurrences based on the recurring event rules. This method
   * iterates through each day starting from the event start date and creates an occurrence if the
   * day matches the recurrence pattern. It stops when the specified number of occurrences is
   * reached or when the current date exceeds the recurrenceUntil date if provided.
   *
   * @return a List of SingleEvent objects representing individual occurrences of the recurring
   *         event
   */
  public List<SingleEvent> generateOccurrences() {
    List<SingleEvent> occurrencesList = new ArrayList<>();
    LocalDateTime current = this.start;
    int count = 0;
    long durationMinutes = Duration.between(start, end).toMinutes();
    while (true) {
      if (recurrenceUntil != null) {
        LocalDateTime untilEnd = recurrenceUntil.plusDays(1);
        if (current.isAfter(untilEnd)) {
          break;
        }
      } else if (count >= occurrences) {
        break;
      }

      if (matchesDay(current.getDayOfWeek(), recurrenceDaysStr)) {
        LocalDateTime occurrenceEnd = current.plusMinutes(durationMinutes);
        SingleEvent se = new SingleEvent(subject, current, occurrenceEnd, description, location,
            isPrivate);
        se.setRecurringEventId(id);
        occurrencesList.add(se);
        count++;
      }
      current = current.plusDays(1);
    }
    return occurrencesList;
  }

  /**
   * Checks if the given day of the week matches the recurrence days string.
   *
   * @param day    the DayOfWeek to check
   * @param dayStr a String representing the recurrence days
   * @return true if the day is included in the recurrence pattern or false otherwise
   */
  private boolean matchesDay(DayOfWeek day, String dayStr) {
    char dayChar = getDayChar(day);
    return dayStr.indexOf(dayChar) != -1;
  }

  /**
   * Converts a DayOfWeek to its corresponding character representation.
   *
   * @param day the DayOfWeek to convert
   * @return a char representing the day
   */
  private char getDayChar(DayOfWeek day) {
    if (day == DayOfWeek.MONDAY) {
      return 'M';
    } else if (day == DayOfWeek.TUESDAY) {
      return 'T';
    } else if (day == DayOfWeek.WEDNESDAY) {
      return 'W';
    } else if (day == DayOfWeek.THURSDAY) {
      return 'R';
    } else if (day == DayOfWeek.FRIDAY) {
      return 'F';
    } else if (day == DayOfWeek.SATURDAY) {
      return 'S';
    } else {
      return 'U';
    }
  }
}