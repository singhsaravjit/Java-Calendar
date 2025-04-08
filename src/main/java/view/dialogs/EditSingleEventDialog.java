package view.dialogs;

import dto.EditSingleEventDTO;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;

/**
 * A modal dialog to edit a single event.
 */
public class EditSingleEventDialog extends JDialog {

  private boolean submitted = false;
  private EditSingleEventDTO result;
  private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");

  // UI Components
  private JTextField eventNameField;
  private JSpinner startSpinner;
  private JSpinner endSpinner;
  private JComboBox<String> propertyCombo;
  private JPanel newValuePanel;
  private JTextField textField; // for non-date properties
  private JSpinner dateSpinner; // for date properties ("from" or "to")

  /**
   * Creates the dialog.
   *
   * @param parent the parent frame
   * @param date the date for which the event is being edited
   */
  public EditSingleEventDialog(Frame parent, java.time.LocalDate date) {
    super(parent, "Edit Single Event", true);
    initComponents(date);
    pack();
    setLocationRelativeTo(parent);
  }

  private void initComponents(java.time.LocalDate date) {
    // Main content panel with BorderLayout and padding.
    JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
    contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    setContentPane(contentPanel);

    // Input panel with GridLayout (rows set to 0, 2 columns) and gaps.
    JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
    panel.setBackground(Color.WHITE);

    // Event Name
    eventNameField = new JTextField();
    eventNameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JLabel eventNameLabel = new JLabel("Event Name:", SwingConstants.RIGHT);
    eventNameLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(eventNameLabel);
    panel.add(eventNameField);

    // Start DateTime Spinner
    startSpinner = new JSpinner(new SpinnerDateModel());
    startSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startSpinner, "yyyy-MM-dd'T'HH:mm");
    startSpinner.setEditor(startEditor);
    startSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(9, 0)));
    JLabel startLabel = new JLabel("Start DateTime:", SwingConstants.RIGHT);
    startLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(startLabel);
    panel.add(startSpinner);

    // End DateTime Spinner
    endSpinner = new JSpinner(new SpinnerDateModel());
    endSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endSpinner, "yyyy-MM-dd'T'HH:mm");
    endSpinner.setEditor(endEditor);
    endSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(10, 0)));
    JLabel endLabel = new JLabel("End DateTime:", SwingConstants.RIGHT);
    endLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(endLabel);
    panel.add(endSpinner);

    // Property Dropdown
    String[] properties = {"name", "description", "location", "from", "to"};
    propertyCombo = new JComboBox<>(properties);
    propertyCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JLabel propertyLabel = new JLabel("Property to Edit:", SwingConstants.RIGHT);
    propertyLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(propertyLabel);
    panel.add(propertyCombo);

    // New Value Panel with CardLayout: either a text field or a date spinner.
    newValuePanel = new JPanel(new CardLayout());
    newValuePanel.setBackground(Color.WHITE);
    textField = new JTextField();
    textField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    dateSpinner = new JSpinner(new SpinnerDateModel());
    dateSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JSpinner.DateEditor dateEd = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd'T'HH:mm");
    dateSpinner.setEditor(dateEd);
    dateSpinner.setValue(new Date());
    newValuePanel.add(textField, "text");
    newValuePanel.add(dateSpinner, "date");
    // Show text field by default.
    ((CardLayout) newValuePanel.getLayout()).show(newValuePanel, "text");
    JLabel newValueLabel = new JLabel("New Value:", SwingConstants.RIGHT);
    newValueLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(newValueLabel);
    panel.add(newValuePanel);

    // Switch card based on selected property.
    propertyCombo.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        String selectedProp = propertyCombo.getSelectedItem().toString().toLowerCase();
        CardLayout cl = (CardLayout) newValuePanel.getLayout();
        if (selectedProp.equals("from") || selectedProp.equals("to")) {
          cl.show(newValuePanel, "date");
        } else {
          cl.show(newValuePanel, "text");
        }
      }
    });

    // Add the input panel to the center of the content.
    contentPanel.add(panel, BorderLayout.CENTER);

    // Buttons Panel at the bottom.
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    buttonPanel.setBackground(Color.WHITE);
    JButton submitButton = new JButton("Submit");
    JButton cancelButton = new JButton("Cancel");
    // Style buttons consistently.
    submitButton.setBackground(new Color(0, 153, 76));
    submitButton.setForeground(Color.WHITE);
    submitButton.setFont(new Font("SansSerif", Font.BOLD, 14));
    cancelButton.setBackground(new Color(204, 0, 0));
    cancelButton.setForeground(Color.WHITE);
    cancelButton.setFont(new Font("SansSerif", Font.BOLD, 14));
    buttonPanel.add(submitButton);
    buttonPanel.add(cancelButton);
    contentPanel.add(buttonPanel, BorderLayout.SOUTH);

    // Action for the Submit button.
    submitButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (eventNameField.getText().trim().isEmpty()) {
          JOptionPane.showMessageDialog(EditSingleEventDialog.this,
              "Event Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
          return;
        }
        String prop = propertyCombo.getSelectedItem().toString();
        String newValue;
        if (prop.equalsIgnoreCase("from") || prop.equalsIgnoreCase("to")) {
          newValue = sdf.format(dateSpinner.getValue());
        } else {
          newValue = textField.getText().trim();
          if (prop.equalsIgnoreCase("name") && newValue.isEmpty()) {
            JOptionPane.showMessageDialog(EditSingleEventDialog.this,
                "New value for 'name' cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
          }
        }
        result = new EditSingleEventDTO(
            eventNameField.getText().trim(),
            sdf.format(startSpinner.getValue()),
            sdf.format(endSpinner.getValue()),
            prop,
            newValue
        );
        submitted = true;
        setVisible(false);
      }
    });

    // Action for the Cancel button.
    cancelButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        submitted = false;
        setVisible(false);
      }
    });
  }

  /**
   * Displays the dialog and returns the result if submitted, or null if cancelled.
   */
  public EditSingleEventDTO showDialog() {
    setVisible(true);
    return submitted ? result : null;
  }
}
