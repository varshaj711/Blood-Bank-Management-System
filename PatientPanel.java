import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PatientPanel extends JPanel {

    JTextField nameField, ageField,
            diseaseField, phoneField, searchField;

    JComboBox<String> bloodBox;

    JTable patientTable;
    DefaultTableModel model;

    public PatientPanel() {

        setLayout(new BorderLayout());
        setBackground(new Color(245,247,250));

        JLabel title = new JLabel("Patient Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setBorder(
                BorderFactory.createEmptyBorder(15,20,15,20)
        );

        add(title, BorderLayout.NORTH);

        // LEFT FORM
        JPanel leftPanel =
                new JPanel(new GridLayout(8,2,10,10));

        leftPanel.setBorder(
                BorderFactory.createEmptyBorder(20,20,20,20)
        );

        nameField = new JTextField();
        ageField = new JTextField();
        diseaseField = new JTextField();
        phoneField = new JTextField();

        String bloodGroups[] = {
                "A+","A-","B+","B-",
                "O+","O-","AB+","AB-"
        };

        bloodBox = new JComboBox<>(bloodGroups);

        leftPanel.add(new JLabel("Name"));
        leftPanel.add(nameField);

        leftPanel.add(new JLabel("Age"));
        leftPanel.add(ageField);

        leftPanel.add(new JLabel("Blood Group"));
        leftPanel.add(bloodBox);

        leftPanel.add(new JLabel("Disease"));
        leftPanel.add(diseaseField);

        leftPanel.add(new JLabel("Phone"));
        leftPanel.add(phoneField);

        JButton addBtn = new JButton("Add Patient");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");

        leftPanel.add(addBtn);
        leftPanel.add(deleteBtn);

        add(leftPanel, BorderLayout.WEST);

        // CENTER
        JPanel centerPanel =
                new JPanel(new BorderLayout());

        JPanel searchPanel =
                new JPanel(new BorderLayout());

        searchField = new JTextField();

        JButton searchBtn =
                new JButton("Search");

        searchPanel.add(
                searchField,
                BorderLayout.CENTER
        );

        searchPanel.add(
                searchBtn,
                BorderLayout.EAST
        );

        centerPanel.add(
                searchPanel,
                BorderLayout.NORTH
        );

        model = new DefaultTableModel(
                new String[]{
                        "ID","Name","Age",
                        "Blood Group",
                        "Disease","Phone"
                },0
        );

        patientTable = new JTable(model);

        centerPanel.add(
                new JScrollPane(patientTable),
                BorderLayout.CENTER
        );

        centerPanel.add(
                refreshBtn,
                BorderLayout.SOUTH
        );

        add(centerPanel, BorderLayout.CENTER);

        // BUTTON ACTIONS
        addBtn.addActionListener(e -> {
            addPatient();
            loadPatients();
        });

        deleteBtn.addActionListener(e -> {
            deletePatient();
            loadPatients();
        });

        refreshBtn.addActionListener(
                e -> loadPatients()
        );

        searchBtn.addActionListener(
                e -> searchPatient()
        );

        loadPatients();
    }

    // ADD PATIENT
    private void addPatient() {

        try {

            String name =
                    nameField.getText();

            int age =
                    Integer.parseInt(
                            ageField.getText()
                    );

            String phone =
                    phoneField.getText();

            // VALIDATION
            if(!name.matches("[a-zA-Z ]+")) {

                JOptionPane.showMessageDialog(
                        this,
                        "Name should contain letters only"
                );
                return;
            }

            if(age < 1 || age > 120) {

                JOptionPane.showMessageDialog(
                        this,
                        "Enter valid patient age"
                );
                return;
            }

            if(phone.length() != 10) {

                JOptionPane.showMessageDialog(
                        this,
                        "Phone number must be 10 digits"
                );
                return;
            }

            Connection con =
                    DBConnection.getConnection();

            String sql =
                    "INSERT INTO patient(name,age,blood_group,disease,phone,request_date) VALUES(?,?,?,?,?,CURDATE())";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(
                    3,
                    bloodBox.getSelectedItem().toString()
            );
            ps.setString(
                    4,
                    diseaseField.getText()
            );
            ps.setString(5, phone);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Patient Added Successfully"
            );

            clearFields();
            con.close();
        }

        catch(SQLIntegrityConstraintViolationException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Duplicate patient phone not allowed"
            );
        }

        catch(Exception e) {

            e.printStackTrace();
        }
    }

    // DELETE
    private void deletePatient() {

        int row =
                patientTable.getSelectedRow();

        if(row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select patient first"
            );

            return;
        }

        int patientId =
                Integer.parseInt(
                        model.getValueAt(row,0).toString()
                );

        try {

            Connection con =
                    DBConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(
                            "DELETE FROM patient WHERE patient_id=?"
                    );

            ps.setInt(1, patientId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Patient Deleted"
            );

            con.close();
        }

        catch(Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Cannot delete patient with request history"
            );

            e.printStackTrace();
        }
    }

    // LOAD
    private void loadPatients() {

        try {

            model.setRowCount(0);

            Connection con =
                    DBConnection.getConnection();

            Statement st =
                    con.createStatement();

            ResultSet rs =
                    st.executeQuery(
                            "SELECT * FROM patient"
                    );

            while(rs.next()) {

                model.addRow(new Object[]{

                        rs.getInt("patient_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("blood_group"),
                        rs.getString("disease"),
                        rs.getString("phone")
                });
            }

            con.close();
        }

        catch(Exception e) {

            e.printStackTrace();
        }
    }

    // SEARCH
    private void searchPatient() {

        try {

            model.setRowCount(0);

            Connection con =
                    DBConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(
                            "SELECT * FROM patient WHERE name LIKE ?"
                    );

            ps.setString(
                    1,
                    "%" + searchField.getText() + "%"
            );

            ResultSet rs =
                    ps.executeQuery();

            while(rs.next()) {

                model.addRow(new Object[]{

                        rs.getInt("patient_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("blood_group"),
                        rs.getString("disease"),
                        rs.getString("phone")
                });
            }

            con.close();
        }

        catch(Exception e) {

            e.printStackTrace();
        }
    }

    private void clearFields() {

        nameField.setText("");
        ageField.setText("");
        diseaseField.setText("");
        phoneField.setText("");
    }
}