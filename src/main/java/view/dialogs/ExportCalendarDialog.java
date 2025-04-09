package view.dialogs;


import controller.IFeatures;
import java.io.File;
import java.awt.Font;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * This class is used to create a dialog for exporting a calendar to a CSV file. It lets the user
 * pick a file name and automatically adds the ".csv" extension if needed. Then it calls the
 * exportCalendar method from the Features interface.
 */
public class ExportCalendarDialog {

  /**
   * Shows a file chooser dialog for exporting the calendar. Calls the IFeatures.exportCalendar
   * method with the chosen file path.
   *
   * @param parent    the parent frame
   * @param features the IFeatures instance (controller callback)
   */
  public static void showDialog(JFrame parent, IFeatures features) {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setFont(new Font("SansSerif", Font.PLAIN, 14));
    fileChooser.setDialogTitle("Export Calendar to CSV");
    FileNameExtensionFilter csvFilter = new
        FileNameExtensionFilter("CSV Files (*.csv)", "csv");
    fileChooser.setFileFilter(csvFilter);

    int res = fileChooser.showSaveDialog(parent);
    if (res == JFileChooser.APPROVE_OPTION) {
      File fileToSave = fileChooser.getSelectedFile();
      String filePath = fileToSave.getAbsolutePath();
      if (!filePath.toLowerCase().endsWith(".csv")) {
        filePath += ".csv";
      }
      try {
        String message = features.exportCalendar(fileToSave.getAbsolutePath());
        JOptionPane.showMessageDialog(parent, message, "Export Calendar",
            JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(parent, ex.getMessage(), "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    }
  }
}
