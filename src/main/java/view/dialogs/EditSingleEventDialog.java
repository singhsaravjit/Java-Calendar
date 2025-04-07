package view.dialogs;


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
  private EditSingleEventResult result;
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
    setLayout(new BorderLayout(10, 10));
    JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));

    // Event Name
    eventNameField = new JTextField();
    panel.add(new JLabel("Event Name:"));
    panel.add(eventNameField);

    // Start DateTime Spinner
    startSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startSpinner, "yyyy-MM-dd'T'HH:mm");
    startSpinner.setEditor(startEditor);
    startSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(9, 0)));
    panel.add(new JLabel("Start DateTime:"));
    panel.add(startSpinner);

    // End DateTime Spinner
    endSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endSpinner, "yyyy-MM-dd'T'HH:mm");
    endSpinner.setEditor(endEditor);
    endSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(10, 0)));
    panel.add(new JLabel("End DateTime:"));
    panel.add(endSpinner);

    // Property to Edit
    String[] properties = {"name", "description", "location", "from", "to"};
    propertyCombo = new JComboBox<>(properties);
    panel.add(new JLabel("Property to Edit:"));
    panel.add(propertyCombo);

    // New Value panel with CardLayout (text field or date spinner)
    newValuePanel = new JPanel(new CardLayout());
    textField = new JTextField();
    dateSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd'T'HH:mm");
    dateSpinner.setEditor(dateEditor);
    dateSpinner.setValue(new Date());
    newValuePanel.add(textField, "text");
    newValuePanel.add(dateSpinner, "date");
    ((CardLayout) newValuePanel.getLayout()).show(newValuePanel, "text");
    panel.add(new JLabel("New Value:"));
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

    add(panel, BorderLayout.CENTER);

    // Buttons Panel.
    JPanel buttonPanel = new JPanel(new FlowLayout());
    JButton submitButton = new JButton("Submit");
    JButton cancelButton = new JButton("Cancel");
    buttonPanel.add(submitButton);
    buttonPanel.add(cancelButton);
    add(buttonPanel, BorderLayout.SOUTH);

    // Submit button action.
    submitButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        // Validate that the event name is not empty.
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
        result = new EditSingleEventResult(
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

    // Cancel button action.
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
  public EditSingleEventResult showDialog() {
    setVisible(true);
    return submitted ? result : null;
  }

  /**
   * Result container for the edit single event dialog.
   */
  public static class EditSingleEventResult {
    public final String eventName;
    public final String startValue;
    public final String endValue;
    public final String property;
    public final String newValue;

    public EditSingleEventResult(String eventName, String startValue, String endValue, String property, String newValue) {
      this.eventName = eventName;
      this.startValue = startValue;
      this.endValue = endValue;
      this.property = property;
      this.newValue = newValue;
    }
  }
}
