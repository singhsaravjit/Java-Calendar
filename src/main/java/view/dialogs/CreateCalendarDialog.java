package view.dialogs;

import dto.CalendarDTO;
import java.awt.*;
import java.awt.event.*;
import java.time.ZoneId;
import java.util.TreeSet;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * A modal dialog to collect new calendar details.
 */
public class CreateCalendarDialog extends JDialog {

  private boolean submitted = false;
  private CalendarDTO result;

  // UI components
  private JTextField calendarNameField;
  private JComboBox<String> timezoneCombo;

  public CreateCalendarDialog(Frame parent) {
    super(parent, "Create New Calendar", true);
    initComponents();
    pack();
    setLocationRelativeTo(parent);
  }

  private void initComponents() {
    // Set the content pane with BorderLayout and add padding.
    JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
    contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
    setContentPane(contentPanel);

    // Input panel using GridLayout with horizontal and vertical gaps.
    JPanel inputPanel = new JPanel(new GridLayout(0, 2, 10, 10));
    calendarNameField = new JTextField();
    calendarNameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    timezoneCombo = new JComboBox<>(getTimeZoneIDs());
    timezoneCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
    timezoneCombo.setSelectedItem(ZoneId.systemDefault().toString());

    // Add labels and inputs.
    inputPanel.add(new JLabel("Calendar Name:", SwingConstants.RIGHT));
    inputPanel.add(calendarNameField);
    inputPanel.add(new JLabel("Timezone:", SwingConstants.RIGHT));
    inputPanel.add(timezoneCombo);
    contentPanel.add(inputPanel, BorderLayout.CENTER);

    // Buttons panel with FlowLayout.
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    JButton submitButton = new JButton("Submit");
    JButton cancelButton = new JButton("Cancel");

    // Customize button appearance.
    submitButton.setBackground(new Color(0, 153, 76));
    submitButton.setForeground(Color.WHITE);
    submitButton.setFont(new Font("SansSerif", Font.BOLD, 14));
    cancelButton.setBackground(new Color(204, 0, 0));
    cancelButton.setForeground(Color.WHITE);
    cancelButton.setFont(new Font("SansSerif", Font.BOLD, 14));

    buttonPanel.add(submitButton);
    buttonPanel.add(cancelButton);
    contentPanel.add(buttonPanel, BorderLayout.SOUTH);

    // Submit button action.
    submitButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (validateInput()) {
          result = new CalendarDTO(
              calendarNameField.getText().trim(),
              (String) timezoneCombo.getSelectedItem()
          );
          submitted = true;
          setVisible(false);
        }
      }
    });

    // Cancel button action.
    cancelButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        submitted = false;
        setVisible(false);
      }
    });
  }

  private boolean validateInput() {
    if (calendarNameField.getText().trim().isEmpty()) {
      JOptionPane.showMessageDialog(this,
          "Calendar Name is required.",
          "Validation Error", JOptionPane.ERROR_MESSAGE);
      return false;
    }
    return true;
  }

  private String[] getTimeZoneIDs() {
    TreeSet<String> zones = new TreeSet<>(ZoneId.getAvailableZoneIds());
    return zones.toArray(new String[0]);
  }

  /**
   * Displays the dialog and returns the result if submitted, or null if cancelled.
   */
  public CalendarDTO showDialog() {
    setVisible(true);
    return submitted ? result : null;
  }
}
