package view.dialogs;


import controller.IFeatures;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class ExportCalendarDialog {

  /**
   * Shows a file chooser dialog for exporting the calendar.
   * Calls the IFeatures.exportCalendar method with the chosen file path.
   *
   * @param parent  the parent frame
   * @param IFeatures  the IFeatures instance (controller callback)
   */
  public static void showDialog(JFrame parent, IFeatures IFeatures) {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Export Calendar to CSV");
    int res = fileChooser.showSaveDialog(parent);
    if (res == JFileChooser.APPROVE_OPTION) {
      File fileToSave = fileChooser.getSelectedFile();
      try {
        String message = IFeatures.exportCalendar(fileToSave.getAbsolutePath());
        JOptionPane.showMessageDialog(parent, message, "Export Calendar", JOptionPane.INFORMATION_MESSAGE);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(parent, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }
}

