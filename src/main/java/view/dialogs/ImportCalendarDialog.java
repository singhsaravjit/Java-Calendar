package view.dialogs;


import controller.Features;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class ImportCalendarDialog {

  /**
   * Shows a file chooser dialog for importing a calendar.
   * Calls the Features.importCalendar method with the chosen file path.
   *
   * @param parent  the parent frame
   * @param features  the Features instance (controller callback)
   */
  public static void showDialog(JFrame parent, Features features) {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Import Calendar from CSV");
    int res = fileChooser.showOpenDialog(parent);
    if (res == JFileChooser.APPROVE_OPTION) {
      File fileToImport = fileChooser.getSelectedFile();
      try {
        String message = features.importCalendar(fileToImport.getAbsolutePath());
        JOptionPane.showMessageDialog(parent, message, "Import Calendar", JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(parent, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }
}

