package view.dialogs;

import dto.EditSingleEventDTO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;


/**
 * This class is used to create a dialog that helps the user edit one event.
 * It shows fields for the event name, start time, end time, and an option to change a property.
 * When the user clicks Submit, it returns an EditSingleEventDTO with the changes.
 */
public class EditSingleEventDialog extends JDialog {

  private boolean submitted = false;
  private EditSingleEventDTO result;
  private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
  private JTextField eventNameField;
  private JSpinner startSpinner;
  private JSpinner endSpinner;
  private JComboBox<String> propertyCombo;
  private JPanel newValuePanel;
  private JTextField textField;
  private JSpinner dateSpinner;

  /**
   * This constructor is used to creates the Edit Single Event dialog.
   * @param parent represents the parent frame of this dialog.
   * @param date represents the date for which the event is being edited.
   */
  public EditSingleEventDialog(Frame parent, java.time.LocalDate date) {
    super(parent, "Edit Single Event", true);
    initComponents(date);
    pack();
    setLocationRelativeTo(parent);
  }

  /**
   * This method is used to initializes the dialog components. It sets up the layout, adds the
   * necessary things like the text fields, spinners, and buttons, and sets up their layout.
   * @param date represents the date used to set default values for the spinners.
   */
  private void initComponents(java.time.LocalDate date) {
    JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
    contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    setContentPane(contentPanel);
    JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
    panel.setBackground(Color.WHITE);
    eventNameField = new JTextField();
    eventNameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JLabel eventNameLabel = new JLabel("Event Name:", SwingConstants.RIGHT);
    eventNameLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(eventNameLabel);
    panel.add(eventNameField);
    startSpinner = new JSpinner(new SpinnerDateModel());
    startSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startSpinner, "yyyy-MM-dd'T'HH:mm");
    startSpinner.setEditor(startEditor);
    startSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(9, 0)));
    JLabel startLabel = new JLabel("Start DateTime:", SwingConstants.RIGHT);
    startLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(startLabel);
    panel.add(startSpinner);
    endSpinner = new JSpinner(new SpinnerDateModel());
    endSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endSpinner, "yyyy-MM-dd'T'HH:mm");
    endSpinner.setEditor(endEditor);
    endSpinner.setValue(java.sql.Timestamp.valueOf(date.atTime(10, 0)));
    JLabel endLabel = new JLabel("End DateTime:", SwingConstants.RIGHT);
    endLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(endLabel);
    panel.add(endSpinner);
    String[] properties = {"name", "description", "location", "from", "to"};
    propertyCombo = new JComboBox<>(properties);
    propertyCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JLabel propertyLabel = new JLabel("Property to Edit:", SwingConstants.RIGHT);
    propertyLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(propertyLabel);
    panel.add(propertyCombo);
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
    ((CardLayout) newValuePanel.getLayout()).show(newValuePanel, "text");
    JLabel newValueLabel = new JLabel("New Value:", SwingConstants.RIGHT);
    newValueLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(newValueLabel);
    panel.add(newValuePanel);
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

    contentPanel.add(panel, BorderLayout.CENTER);

    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    buttonPanel.setBackground(Color.WHITE);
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
    contentPanel.add(buttonPanel, BorderLayout.SOUTH);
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
                "New value for 'name' cannot be empty.", "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            return;
          }
        }
        result = new EditSingleEventDTO(eventNameField.getText().trim(),
            sdf.format(startSpinner.getValue()), sdf.format(endSpinner.getValue()), prop, newValue);
        submitted = true;
        setVisible(false);
      }
    });

    cancelButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        submitted = false;
        setVisible(false);
      }
    });
  }

  /**
   * This method is used to shows the dialog and returns an EditSingleEventDTO  if the user submits,
   * or null if the dialog is cancelled.
   * @return an EditSingleEventDTO  with the details of the edit, or null if cancelled.
   */
  public EditSingleEventDTO showDialog() {
    setVisible(true);
    return submitted ? result : null;
  }
}
