import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PersonDialog extends JDialog {
    private JComboBox<String> typeCombo;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField regIdField;

    private JTextField monthField;
    private JTextField dayField;
    private JTextField yearField;

    private JButton okButton;
    private JButton cancelButton;

    private Person resultPerson = null;
    private Person templatePerson = null;

    public PersonDialog(Frame owner) {
        super(owner, "Add Person", true);
        initComponents();
    }

    // Constructor that clones from an existing Person
    public PersonDialog(Frame owner, Person template) {
        super(owner, "Add Person From Existing", true);
        this.templatePerson = template;
        initComponents();
        prefillFromTemplate();
    }

    public Person getResultPerson() {
        return resultPerson;
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));

        typeCombo = new JComboBox<>(new String[]{"Person", "RegisteredPerson", "OCCCPerson"});
        firstNameField = new JTextField(15);
        lastNameField = new JTextField(15);
        regIdField = new JTextField(15);

        monthField = new JTextField(2);
        dayField   = new JTextField(2);
        yearField  = new JTextField(4);

        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeCombo);

        formPanel.add(new JLabel("First Name:"));
        formPanel.add(firstNameField);

        formPanel.add(new JLabel("Last Name:"));
        formPanel.add(lastNameField);

        formPanel.add(new JLabel("Registration ID (for Registered/OCCC):"));
        formPanel.add(regIdField);

        formPanel.add(new JLabel("Enrollment Month (OCCCPerson):"));
        formPanel.add(monthField);

        formPanel.add(new JLabel("Enrollment Day (OCCCPerson):"));
        formPanel.add(dayField);

        formPanel.add(new JLabel("Enrollment Year (OCCCPerson):"));
        formPanel.add(yearField);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        okButton = new JButton("OK");
        cancelButton = new JButton("Cancel");

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);

        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onOK();
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resultPerson = null;
                dispose();
            }
        });

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void prefillFromTemplate() {
        if (templatePerson == null) return;

        firstNameField.setText(templatePerson.getFirstName());
        lastNameField.setText(templatePerson.getLastName());

        if (templatePerson instanceof OCCCPerson) {
            typeCombo.setSelectedItem("OCCCPerson");
            RegisteredPerson rp = (RegisteredPerson) templatePerson;
            regIdField.setText(rp.getRegistrationId());
            OCCCDate d = ((OCCCPerson) templatePerson).getEnrollmentDate();
            if (d != null) {
                monthField.setText(String.valueOf(d.getMonth()));
                dayField.setText(String.valueOf(d.getDay()));
                yearField.setText(String.valueOf(d.getYear()));
            }
        } else if (templatePerson instanceof RegisteredPerson) {
            typeCombo.setSelectedItem("RegisteredPerson");
            RegisteredPerson rp = (RegisteredPerson) templatePerson;
            regIdField.setText(rp.getRegistrationId());
        } else {
            typeCombo.setSelectedItem("Person");
        }
    }

    private void onOK() {
        String type = (String) typeCombo.getSelectedItem();
        String first = firstNameField.getText().trim();
        String last  = lastNameField.getText().trim();
        String regId = regIdField.getText().trim();

        if (first.isEmpty() || last.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "First and last name are required.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if ("Person".equals(type)) {
                resultPerson = new Person(first, last);
            } else if ("RegisteredPerson".equals(type)) {
                resultPerson = new RegisteredPerson(first, last, regId);
            } else if ("OCCCPerson".equals(type)) {
                int m, d, y;
                try {
                    m = Integer.parseInt(monthField.getText().trim());
                    d = Integer.parseInt(dayField.getText().trim());
                    y = Integer.parseInt(yearField.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Invalid Date!",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    monthField.setText("");
                    dayField.setText("");
                    yearField.setText("");
                    return;
                }

                try {
                    OCCCDate date = new OCCCDate(m, d, y);
                    resultPerson = new OCCCPerson(first, last, regId, date);
                } catch (OCCCDateException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Invalid Date!",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    monthField.setText("");
                    dayField.setText("");
                    yearField.setText("");
                    return;
                }
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error creating person: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
