package view.dialogs;


import controller.Features;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

/**
 * This class is used to create a dialog to import a calendar from a CSV file.
 * It opens a file chooser so the user can pick the CSV file to import.
 * Then it calls the importCalendar method from the Features interface.
 */
public class ImportCalendarDialog {

  /**
   * This method is used to displays a file chooser dialog that lets the user select a CSV file to import.
   * When a file is chosen, it calls the importCalendar method to import the calendar.
   * If the import is successful, it shows an information message; if there is an error,
   * it shows an error message.
   * @param parent represents the parent frame of the dialog.
   * @param features represents the features instance that contains the importCalendar method.
   */
  public static void showDialog(JFrame parent, Features features) {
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
        JOptionPane.showMessageDialog(parent, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }
}

