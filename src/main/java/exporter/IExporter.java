package exporter;

import model.ICalendar;

/**
 * This interface is used to export the calendar with all of its events.
 */
public interface IExporter {

  /**
   * This method can be used to export the calendar along with its events if the calendar name and
   * filename in which the calendar needs to be exported are passed properly.
   *
   * @param calendar the calendar that needs to be exported.
   * @param fileName the name of the exported file.
   * @return the path of the export file of the calendar.
   */
  String exportCalendar(ICalendar calendar, String fileName);
}
