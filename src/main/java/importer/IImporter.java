package importer;

import model.ICalendar;

public interface IImporter {

  String importCalendar(ICalendar calendar, String fileName);

}
