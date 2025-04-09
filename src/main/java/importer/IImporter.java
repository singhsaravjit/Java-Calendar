package importer;

import model.ICalendar;

/**
 * This interface is used to import the calendar with all of its events.
 */
public interface IImporter {

  /**
   * This method can be used to import the calendar along with its events if the calendar object and
   * required filename are passed properly.
   *
   * @param calendar represents the new calendar object which will be imported.
   * @param fileName represents the name of the file given to import the calendar.
   * @return the success message along with the number of events which are imported in success
   *         scenario and return the error message if something goes wrong.
   */
  String importCalendar(ICalendar calendar, String fileName);

}
