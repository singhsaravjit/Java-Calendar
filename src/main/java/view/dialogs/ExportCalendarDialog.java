package view.dialogs;

import controller.Features;
import java.io.File;
import java.awt.Font;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * This class is used to create a dialog for exporting a calendar to a CSV file.
 * It lets the user pick a file name and automatically adds the ".csv" extension if needed.
 * Then it calls the exportCalendar method from the Features interface.
 */
public class ExportCalendarDialog {

  /**
   * This method is used to displays a file chooser dialog that allows the user to save the calendar as a CSV file.
   * It will call the exportCalendar method and shows a message if the export is successful or an error message if
   * something goes wrong.
   *
   * @param parent represents the parent frame of the file chooser dialog.
   * @param features represents the features instance that contains the exportCalendar method.
   */
  public static void showDialog(JFrame parent, Features features) {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setFont(new Font("SansSerif", Font.PLAIN, 14));
    fileChooser.setDialogTitle("Export Calendar to CSV");
    FileNameExtensionFilter csvFilter = new FileNameExtensionFilter("CSV Files (*.csv)", "csv");
    fileChooser.setFileFilter(csvFilter);

    int res = fileChooser.showSaveDialog(parent);
    if (res == JFileChooser.APPROVE_OPTION) {
      File fileToSave = fileChooser.getSelectedFile();
      String filePath = fileToSave.getAbsolutePath();
      if (!filePath.toLowerCase().endsWith(".csv")) {
        filePath += ".csv";
      }
      try {
        String message = features.exportCalendar(filePath);
        JOptionPane.showMessageDialog(parent, message, "Export Calendar",
            JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(parent, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }
}
