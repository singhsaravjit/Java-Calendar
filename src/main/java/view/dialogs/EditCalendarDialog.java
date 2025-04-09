package view.dialogs;

import dto.EditCalendarDTO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.ZoneId;
import java.util.TreeSet;
import javax.swing.JComboBox;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;


/**
 * This class is used to create a dialog lets the user edit an existing calendar.
 * It displays a frame where the user can change the calendar name or timezone.
 * When the user clicks Submit with valid input, an EditCalendarDTO is returned.
 */
public class EditCalendarDialog extends JDialog {

  private boolean submitted = false;
  private EditCalendarDTO result;
  private JTextField calendarNameField;
  private JComboBox<String> propertyCombo;
  private JPanel newValuePanel;
  private JTextField nameField;
  private JComboBox<String> timezoneCombo;

  /**
   * This constructor is used to create the edit calendar dialog.
   * @param parent the parent frame of this dialog.
   * @param currentCalendarName the current name of the calendar to edit.
   */
  public EditCalendarDialog(Frame parent, String currentCalendarName) {
    super(parent, "Edit Calendar", true);
    initComponents(currentCalendarName);
    pack();
    setLocationRelativeTo(parent);
  }

  /**
   * This method is used to initializes the dialog components. It sets up the layout, adds the
   * necessary things like the input fields, and creates the buttons.
   * @param currentCalendarName the current calendar name, which is filled into the name field.
   */
  private void initComponents(String currentCalendarName) {
    JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
    contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
    setContentPane(contentPanel);
    JPanel inputPanel = new JPanel(new GridLayout(0, 2, 10, 10));
    calendarNameField = new JTextField(currentCalendarName);
    calendarNameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Calendar Name:", SwingConstants.RIGHT));
    inputPanel.add(calendarNameField);
    String[] properties = {"Name", "Timezone"};
    propertyCombo = new JComboBox<>(properties);
    propertyCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
    inputPanel.add(new JLabel("Property to Edit:", SwingConstants.RIGHT));
    inputPanel.add(propertyCombo);
    newValuePanel = new JPanel(new CardLayout());
    nameField = new JTextField();
    nameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    timezoneCombo = new JComboBox<>(getTimeZoneIDs());
    timezoneCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
    timezoneCombo.setSelectedItem(ZoneId.systemDefault().toString());
    newValuePanel.add(nameField, "name");
    newValuePanel.add(timezoneCombo, "timezone");
    inputPanel.add(new JLabel("New Value:", SwingConstants.RIGHT));
    inputPanel.add(newValuePanel);
    propertyCombo.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        String prop = propertyCombo.getSelectedItem().toString().toLowerCase();
        CardLayout cl = (CardLayout) newValuePanel.getLayout();
        if (prop.equals("timezone")) {
          cl.show(newValuePanel, "timezone");
        } else {
          cl.show(newValuePanel, "name");
        }
      }
    });
    ((CardLayout) newValuePanel.getLayout()).show(newValuePanel, "name");
    contentPanel.add(inputPanel, BorderLayout.CENTER);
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
    contentPanel.add(buttonPanel, BorderLayout.SOUTH);
    submitButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (validateInput()) {
          String originalName = calendarNameField.getText().trim();
          String property = propertyCombo.getSelectedItem().toString().toLowerCase();
          String newValue;
          if (property.equals("timezone")) {
            newValue = (String) timezoneCombo.getSelectedItem();
          } else {
            newValue = nameField.getText().trim();
          }
          result = new EditCalendarDTO(originalName, property, newValue);
          submitted = true;
          setVisible(false);
        }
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
   * This method is used as an validation to check if the user entered correct information or not.
   * If the property to be changed is "name", it makes sure the new name is not empty.
   * @return true if the input is valid, false otherwise.
   */
  private boolean validateInput() {
    String selectedProp = propertyCombo.getSelectedItem().toString().toLowerCase();
    if (selectedProp.equals("name") && nameField.getText().trim().isEmpty()) {
      JOptionPane.showMessageDialog(this, "New value for 'Name' cannot be empty.",
          "Validation Error", JOptionPane.ERROR_MESSAGE);
      return false;
    }
    return true;
  }

  /**
   * This method is used to gets the list of time zone IDs.
   * @return a sorted array of time zone IDs.
   */
  private String[] getTimeZoneIDs() {
    TreeSet<String> zones = new TreeSet<>(ZoneId.getAvailableZoneIds());
    return zones.toArray(new String[0]);
  }

  /**
   * This method is to show the dialog. After the dialog closes, it returns a EditCalendarDTO if the
   * user has provided valid input.
   * @return a EditCalendarDTO with event details, or null if the dialog was canceled.
   */
  public EditCalendarDTO showDialog() {
    setVisible(true);
    return submitted ? result : null;
  }
}
