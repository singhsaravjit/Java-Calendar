package view.dialogs;

import controller.ICalendarController;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

/**
 * This class is used to create a dialog to import a calendar from a CSV file. It opens a file
 * chooser so the user can pick the CSV file to import. Then it calls the importCalendar method from
 * the Features interface.
 */
public class ImportCalendarDialog {

  /**
   * Shows a file chooser dialog for importing a calendar. Calls the IFeatures.importCalendar method
   * with the chosen file path.
   *
   * @param parent    the parent frame
   * @param features the IFeatures instance (controller callback)
   */
  public static void showDialog(JFrame parent, ICalendarController features) {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Import Calendar from CSV");
    int res = fileChooser.showOpenDialog(parent);
    if (res == JFileChooser.APPROVE_OPTION) {
      File fileToImport = fileChooser.getSelectedFile();
      try {
        String message = features.importCalendar(fileToImport.getAbsolutePath());
        JOptionPane.showMessageDialog(parent, message, "Import Calendar",
            JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(parent, ex.getMessage(), "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    }
  }
}

