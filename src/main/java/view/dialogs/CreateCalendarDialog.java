package view.dialogs;

import dto.CalendarDTO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.time.ZoneId;
import java.util.TreeSet;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * This class is used to create a dialog that helps the user create a new calendar. It shows a
 * dialog with a field for the calendar name and a dropdown to select a timezone from all available
 * time-zones. When the user clicks Submit with proper input, it creates a CalendarDTO object. If
 * user enters any invalid input or does not provide any mandatory inputs, then the validation
 * message will be thrown.
 */
public class CreateCalendarDialog extends JDialog {

  private boolean submitted = false;
  private CalendarDTO result;
  private JTextField calendarNameField;
  private JComboBox<String> timezoneCombo;

  /**
   * This constructor is used to initialize the CreateCalendarDialog which also calls the super
   * constructor of JDialog.
   *
   * @param parent represent the parent frame of this dialog.
   */
  public CreateCalendarDialog(Frame parent) {
    super(parent, "Create New Calendar", true);
    initComponents();
    pack();
    setLocationRelativeTo(parent);
  }

  /**
   * This method is used to initializes the dialog components. It sets up the layout, adds the
   * necessary things like text field and dropdown in the layout, and creates submit/cancel
   * buttons.
   */
  private void initComponents() {
    JPanel contentPanel = createContentPanel();
    setContentPane(contentPanel);
    contentPanel.add(createInputPanel(), BorderLayout.CENTER);
    contentPanel.add(createButtonPanel(), BorderLayout.SOUTH);
  }

  /**
   * This helper method is used to create a control panel with the required dimensions.
   *
   * @return the created JPanel.
   */
  private JPanel createContentPanel() {
    JPanel panel = new JPanel(new BorderLayout(10, 10));
    panel.setBorder(new EmptyBorder(15, 15, 15, 15));
    return panel;
  }

  /**
   * This helper method is used to create the input panel for the create calendar dialog.
   *
   * @return the created input JPanel.
   */
  private JPanel createInputPanel() {
    JPanel inputPanel = new JPanel(new GridLayout(0, 2, 10, 10));
    calendarNameField = new JTextField();
    calendarNameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    timezoneCombo = new JComboBox<>(getTimeZoneIDs());
    timezoneCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
    timezoneCombo.setSelectedItem(ZoneId.systemDefault().toString());
    inputPanel.add(new JLabel("Calendar Name:", SwingConstants.RIGHT));
    inputPanel.add(calendarNameField);
    inputPanel.add(new JLabel("Timezone:", SwingConstants.RIGHT));
    inputPanel.add(timezoneCombo);
    return inputPanel;
  }

  /**
   * This helper method is used to create the button panel for the create calendar dialog.
   *
   * @return the created button JPanel.
   */
  private JPanel createButtonPanel() {
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    JButton submitButton = new JButton("Submit");
    JButton cancelButton = new JButton("Cancel");
    submitButton.setBackground(new Color(0, 153, 76));
    submitButton.setForeground(Color.WHITE);
    submitButton.setFont(new Font("SansSerif", Font.BOLD, 14));
    cancelButton.setBackground(new Color(204, 0, 0));
    cancelButton.setForeground(Color.WHITE);
    cancelButton.setFont(new Font("SansSerif", Font.BOLD, 14));
    buttonPanel.add(submitButton);
    buttonPanel.add(cancelButton);
    submitButton.addActionListener((ActionEvent e) -> onSubmit());
    cancelButton.addActionListener((ActionEvent e) -> onCancel());
    return buttonPanel;
  }

  /**
   * This helper method will be invoked when user clicks on submit button, this will validate if the
   * entered inputs are correct or not.
   */
  private void onSubmit() {
    if (validateInput()) {
      result = new CalendarDTO(calendarNameField.getText().trim(),
          (String) timezoneCombo.getSelectedItem());
      submitted = true;
      setVisible(false);
    }
  }

  /**
   * This helper method will be called once user clicks on 'Cancel' button.
   */
  private void onCancel() {
    submitted = false;
    setVisible(false);
  }

  /**
   * This method is used as a validation to check if the user has entered a calendar name or not.
   *
   * @return true if the calendar name is not empty, false otherwise.
   */
  private boolean validateInput() {
    if (calendarNameField.getText().trim().isEmpty()) {
      JOptionPane.showMessageDialog(this,
          "Calendar Name is required.",
          "Validation Error", JOptionPane.ERROR_MESSAGE);
      return false;
    }
    return true;
  }

  /**
   * This method is to get all the available time zone IDs as an array of strings.
   *
   * @return an array of time zone IDs.
   */
  private String[] getTimeZoneIDs() {
    TreeSet<String> zones = new TreeSet<>(ZoneId.getAvailableZoneIds());
    return zones.toArray(new String[0]);
  }

  /**
   * This method is to show the dialog. After the dialog closes, it returns a CalendarDTO if the
   * user has provided valid input.
   *
   * @return a CalendarDTO with the calendar details or null if cancelled.
   */
  public CalendarDTO showDialog() {
    setVisible(true);
    return submitted ? result : null;
  }
}
