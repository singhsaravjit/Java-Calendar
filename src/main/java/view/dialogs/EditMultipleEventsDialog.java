package view.dialogs;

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
import javax.swing.JCheckBox;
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
 * This class is used to create a dialog lets the user edit multiple events at once. It shows fields
 * for entering the event name, choosing which property to edit, and entering the new value. It also
 * has an option for including a "from" date and time. When the user submits, the dialog returns an
 * EditMultipleEventsResult object with the details.
 */
public class EditMultipleEventsDialog extends JDialog {

  private boolean submitted = false;
  private EditMultipleEventsResult result;
  private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
  private JTextField eventNameField;
  private JComboBox<String> propertyCombo;
  private JPanel newValuePanel;
  private JTextField textField;
  private JSpinner dateSpinner;
  private JCheckBox repMon;
  private JCheckBox repTue;
  private JCheckBox repWed;
  private JCheckBox repThu;
  private JCheckBox repFri;
  private JCheckBox repSat;
  private JCheckBox repSun;
  private JCheckBox useFromCheckBox;
  private JSpinner fromSpinner;

  /**
   * This constructor is used to create a EditMultipleEventsDialog object.
   *
   * @param parent represents the parent frame of this dialog.
   */
  public EditMultipleEventsDialog(Frame parent) {
    super(parent, "Edit Multiple Events", true);
    initComponents();
    pack();
    setLocationRelativeTo(parent);
  }

  /**
   * This method is used to initializes the dialog components. It sets up the layout, adds the
   * necessary things like the input fields, panels, dropdowns, and buttons.
   */
  private void initComponents() {
    setLayout(new BorderLayout());
    JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
    contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    add(contentPanel, BorderLayout.CENTER);
    JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
    panel.setBackground(Color.WHITE);
    eventNameField = new JTextField();
    eventNameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    JLabel eventNameLabel = new JLabel("Event Name:", SwingConstants.RIGHT);
    eventNameLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(eventNameLabel);
    panel.add(eventNameField);
    String[] properties = {"name", "description", "location", "start date", "end date", "for",
        "until", "repeats"};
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
    newValuePanel.add(textField, "text");
    dateSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor dateEditor = new
        JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd'T'HH:mm");
    dateSpinner.setEditor(dateEditor);
    dateSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
    dateSpinner.setValue(new Date());
    newValuePanel.add(dateSpinner, "date");
    JPanel repeatsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
    repeatsPanel.setBackground(Color.WHITE);
    repMon = createRepeatCheckBox("M");
    repTue = createRepeatCheckBox("T");
    repWed = createRepeatCheckBox("W");
    repThu = createRepeatCheckBox("R");
    repFri = createRepeatCheckBox("F");
    repSat = createRepeatCheckBox("S");
    repSun = createRepeatCheckBox("U");
    repeatsPanel.add(repMon);
    repeatsPanel.add(repTue);
    repeatsPanel.add(repWed);
    repeatsPanel.add(repThu);
    repeatsPanel.add(repFri);
    repeatsPanel.add(repSat);
    repeatsPanel.add(repSun);
    newValuePanel.add(repeatsPanel, "repeats");
    ((CardLayout) newValuePanel.getLayout()).show(newValuePanel, "text");
    JLabel newValueLabel = new JLabel("New Value:", SwingConstants.RIGHT);
    newValueLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(newValueLabel);
    panel.add(newValuePanel);
    useFromCheckBox = new JCheckBox("Use From DateTime");
    useFromCheckBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
    useFromCheckBox.setBackground(Color.WHITE);
    fromSpinner = new JSpinner(new SpinnerDateModel());
    JSpinner.DateEditor fromEditor = new
        JSpinner.DateEditor(fromSpinner, "yyyy-MM-dd'T'HH:mm");
    fromSpinner.setEditor(fromEditor);
    fromSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
    fromSpinner.setValue(new Date());
    fromSpinner.setEnabled(false);
    JLabel includeLabel = new JLabel("Include From DateTime:", SwingConstants.RIGHT);
    includeLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(includeLabel);
    panel.add(useFromCheckBox);
    JLabel fromLabel = new JLabel("From DateTime:", SwingConstants.RIGHT);
    fromLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
    panel.add(fromLabel);
    panel.add(fromSpinner);
    contentPanel.add(panel, BorderLayout.CENTER);

    propertyCombo.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        String prop = propertyCombo.getSelectedItem().toString().toLowerCase();
        CardLayout cl = (CardLayout) newValuePanel.getLayout();
        if (prop.equals("start date") || prop.equals("end date") || prop.equals("until")) {
          cl.show(newValuePanel, "date");
        } else if (prop.equals("repeats")) {
          cl.show(newValuePanel, "repeats");
        } else {
          cl.show(newValuePanel, "text");
        }
      }
    });

    useFromCheckBox.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        fromSpinner.setEnabled(useFromCheckBox.isSelected());
      }
    });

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
          JOptionPane.showMessageDialog(EditMultipleEventsDialog.this,
              "Event Name is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
          return;
        }
        String property = propertyCombo.getSelectedItem().toString();
        String newValue;
        if (property.equalsIgnoreCase("start date")
            || property.equalsIgnoreCase("end date")
            || property.equalsIgnoreCase("until")) {
          newValue = sdf.format(dateSpinner.getValue());
        } else if (property.equalsIgnoreCase("repeats")) {
          StringBuilder sb = new StringBuilder();
          if (repMon.isSelected()) {
            sb.append("M");
          }
          if (repTue.isSelected()) {
            sb.append("T");
          }
          if (repWed.isSelected()) {
            sb.append("W");
          }
          if (repThu.isSelected()) {
            sb.append("R");
          }
          if (repFri.isSelected()) {
            sb.append("F");
          }
          if (repSat.isSelected()) {
            sb.append("S");
          }
          if (repSun.isSelected()) {
            sb.append("U");
          }
          newValue = sb.toString();
        } else {
          newValue = textField.getText().trim();
        }
        String fromValue = "";
        if (useFromCheckBox.isSelected()) {
          fromValue = sdf.format(fromSpinner.getValue());
        }
        result = new EditMultipleEventsResult(
            eventNameField.getText().trim(),
            property,
            newValue,
            fromValue
        );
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
   * This helper method is used to create a repeat day checkbox.
   *
   * @param text the label for the checkbox (for example, "M" for Monday, "T" for Tuesday).
   * @return a new JCheckBox.
   */
  private JCheckBox createRepeatCheckBox(String text) {
    JCheckBox checkBox = new JCheckBox(text);
    checkBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
    checkBox.setBackground(Color.WHITE);
    return checkBox;
  }

  /**
   * This method is used to shows the dialog and returns an EditMultipleEventsResult if the user
   * submits, or null if the dialog is cancelled.
   *
   * @return an EditMultipleEventsResult with the details of the edit, or null if cancelled.
   */
  public EditMultipleEventsResult showDialog() {
    setVisible(true);
    return submitted ? result : null;
  }

  /**
   * This inner class is used to hold the result of editing multiple events.
   */
  public static class EditMultipleEventsResult {

    public final String eventName;
    public final String property;
    public final String newValue;
    public final String fromValue;

    /**
     * This constructor is used to set all the details entered the edit multiple events dialog.
     *
     * @param eventName represents the event name.
     * @param property  represents the property edited.
     * @param newValue  represents the new value.
     * @param fromValue represents the "from" date time value.
     */
    public EditMultipleEventsResult(String eventName, String property, String newValue,
        String fromValue) {
      this.eventName = eventName;
      this.property = property;
      this.newValue = newValue;
      this.fromValue = fromValue;
    }
  }
}
