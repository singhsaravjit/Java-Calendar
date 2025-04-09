package model;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import util.Constants;

/**
 * An abstract implementation of the IEvent interface representing a calendar event. This abstract
 * class provides the basic properties and methods common to all events, such as subject, start and
 * end times, description, location, and public/private status. Concrete event classes should extend
 * this class to implement additional behavior.
 */
public abstract class AbstractEvent implements IEvent {

  protected String subject;
  protected LocalDateTime start;
  protected LocalDateTime end;
  protected String description;
  protected String location;
  protected boolean isPrivate;

  /**
   * Constructs a new AbstractEvent with the specified details.
   *
   * @param subject     the subject or title of the event
   * @param start       the start date and time of the event
   * @param end         the end date and time of the event
   * @param description a description of the event
   * @param location    the location of the event
   * @param isPrivate   whether the event is private
   */
  public AbstractEvent(String subject, LocalDateTime start, LocalDateTime end, String description,
      String location, boolean isPrivate) {
    this.subject = subject;
    this.start = start;
    this.end = end;
    this.description = description;
    this.location = location;
    this.isPrivate = isPrivate;
  }

  @Override
  public String getSubject() {
    return subject;
  }

  @Override
  public void setSubject(String subject) {
    this.subject = subject;
  }

  @Override
  public LocalDateTime getStart() {
    return start;
  }

  @Override
  public void setStart(LocalDateTime start) {
    this.start = start;
  }

  @Override
  public LocalDateTime getEnd() {
    return end;
  }

  @Override
  public void setEnd(LocalDateTime end) {
    this.end = end;
  }

  @Override
  public void setDescription(String description) {
    this.description = description;
  }

  @Override
  public String getDescription() {
    return description;
  }

  @Override
  public void setLocation(String location) {
    this.location = location;
  }

  @Override
  public String getLocation() {
    return location;
  }

  @Override
  public void setPrivate(boolean isPrivate) {
    this.isPrivate = isPrivate;
  }

  @Override
  public Boolean getPrivate() {
    return isPrivate;
  }

  @Override
  public boolean conflictWith(IEvent other) {
    return this.getStart().isBefore(other.getEnd())
        && other.getStart().isBefore(this.getEnd());
  }

  @Override
  public String toString() {
    return "Event [subject='" + subject + '\'' + ", start=" + start + ", end=" + end
        + ", description='" + description + '\'' + ", location='" + location + '\'' + ", isPrivate="
        + isPrivate + "]";
  }

  @Override
  public String toCSV() {
    Date startDateObj = convertToDate(start);
    Date endDateObj = convertToDate(end);
    SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
    SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");
    String startDate = dateFormat.format(startDateObj);
    String startTime = timeFormat.format(startDateObj);
    String endDate = dateFormat.format(endDateObj);
    String endTime = timeFormat.format(endDateObj);
    String allDayEvent;
    if (startTime.equals("12:00 AM") && endTime.equals("11:59 PM")) {
      allDayEvent = Constants.TRUE;
    } else {
      allDayEvent = Constants.FALSE;
    }
    String privateFlag = isPrivate ? Constants.TRUE : Constants.FALSE;
    return String.format("\"%s\",%s,%s,%s,%s,%s,\"%s\",\"%s\",%s", subject, startDate, startTime,
        endDate, endTime, allDayEvent, description, location, privateFlag);
  }

  /**
   * This helper method is used to convert the given date in LocalDateTime format to Date based on
   * the zone.
   *
   * @param dateTime represents the provided datetime.
   * @return the datetime in Date format based on the zone.
   */
  private Date convertToDate(LocalDateTime dateTime) {
    return Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
  }
}