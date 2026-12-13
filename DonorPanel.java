import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DonorPanel extends JPanel {

    JTextField nameField, ageField, genderField,
            phoneField, addressField, searchField;

    JComboBox<String> bloodBox;

    JTable donorTable;
    DefaultTableModel model;

    public DonorPanel() {

        setLayout(new BorderLayout());
        setBackground(new Color(245,247,250));

        JLabel title = new JLabel("Donor Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setBorder(
                BorderFactory.createEmptyBorder(15,20,15,20)
        );

        add(title, BorderLayout.NORTH);

        // LEFT FORM
        JPanel leftPanel = new JPanel(
                new GridLayout(8,2,10,10)
        );

        leftPanel.setBorder(
                BorderFactory.createEmptyBorder(20,20,20,20)
        );

        nameField = new JTextField();
        ageField = new JTextField();
        genderField = new JTextField();
        phoneField = new JTextField();
        addressField = new JTextField();

        String bloodGroups[] = {
                "A+","A-","B+","B-",
                "O+","O-","AB+","AB-"
        };

        bloodBox = new JComboBox<>(bloodGroups);

        leftPanel.add(new JLabel("Name"));
        leftPanel.add(nameField);

        leftPanel.add(new JLabel("Age"));
        leftPanel.add(ageField);

        leftPanel.add(new JLabel("Gender"));
        leftPanel.add(genderField);

        leftPanel.add(new JLabel("Blood Group"));
        leftPanel.add(bloodBox);

        leftPanel.add(new JLabel("Phone"));
        leftPanel.add(phoneField);

        leftPanel.add(new JLabel("Address"));
        leftPanel.add(addressField);

        JButton addBtn = new JButton("Add Donor");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");

        leftPanel.add(addBtn);
        leftPanel.add(deleteBtn);

        add(leftPanel, BorderLayout.WEST);

        // CENTER TABLE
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
                        "Gender","Blood Group",
                        "Phone","Address"
                },0
        );

        donorTable = new JTable(model);

        centerPanel.add(
                new JScrollPane(donorTable),
                BorderLayout.CENTER
        );

        centerPanel.add(
                refreshBtn,
                BorderLayout.SOUTH
        );

        add(centerPanel, BorderLayout.CENTER);

        // BUTTONS
        addBtn.addActionListener(e -> {
            addDonor();
            loadDonors();
        });

        deleteBtn.addActionListener(e -> {
            deleteDonor();
            loadDonors();
        });

        refreshBtn.addActionListener(
                e -> loadDonors()
        );

        searchBtn.addActionListener(
                e -> searchDonor()
        );

        loadDonors();
    }

    // ADD DONOR
    private void addDonor() {

        try {

            String name =
                    nameField.getText();

            int age =
                    Integer.parseInt(
                            ageField.getText()
                    );

            String phone =
                    phoneField.getText();

            // VALIDATIONS
            if(!name.matches("[a-zA-Z ]+")) {

                JOptionPane.showMessageDialog(
                        this,
                        "Name should contain letters only"
                );
                return;
            }

            if(age < 18 || age > 65) {

                JOptionPane.showMessageDialog(
                        this,
                        "Donor age must be between 18 and 65"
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
                    "INSERT INTO donor(name,age,gender,blood_group,phone,address,last_donation) VALUES(?,?,?,?,?,?,CURDATE())";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(
                    3,
                    genderField.getText()
            );
            ps.setString(
                    4,
                    bloodBox.getSelectedItem().toString()
            );
            ps.setString(5, phone);
            ps.setString(
                    6,
                    addressField.getText()
            );

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Donor Added Successfully"
            );

            clearFields();
            con.close();

        }

        catch(SQLIntegrityConstraintViolationException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Duplicate donor phone not allowed"
            );
        }

        catch(Exception e) {

            e.printStackTrace();
        }
    }

    // DELETE DONOR
    private void deleteDonor() {

        int row =
                donorTable.getSelectedRow();

        if(row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select donor first"
            );

            return;
        }

        int donorId =
                Integer.parseInt(
                        model.getValueAt(row,0).toString()
                );

        try {

            Connection con =
                    DBConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(
                            "DELETE FROM donor WHERE donor_id=?"
                    );

            ps.setInt(1, donorId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Donor Deleted"
            );

            con.close();

        }

        catch(Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Cannot delete donor with donation history"
            );

            e.printStackTrace();
        }
    }

    // LOAD DONORS
    private void loadDonors() {

        try {

            model.setRowCount(0);

            Connection con =
                    DBConnection.getConnection();

            Statement st =
                    con.createStatement();

            ResultSet rs =
                    st.executeQuery(
                            "SELECT * FROM donor"
                    );

            while(rs.next()) {

                model.addRow(new Object[]{

                        rs.getInt("donor_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("blood_group"),
                        rs.getString("phone"),
                        rs.getString("address")
                });
            }

            con.close();

        }

        catch(Exception e) {

            e.printStackTrace();
        }
    }

    // SEARCH
    private void searchDonor() {

        try {

            model.setRowCount(0);

            Connection con =
                    DBConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(
                            "SELECT * FROM donor WHERE name LIKE ?"
                    );

            ps.setString(
                    1,
                    "%" + searchField.getText() + "%"
            );

            ResultSet rs =
                    ps.executeQuery();

            while(rs.next()) {

                model.addRow(new Object[]{

                        rs.getInt("donor_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("blood_group"),
                        rs.getString("phone"),
                        rs.getString("address")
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
        genderField.setText("");
        phoneField.setText("");
        addressField.setText("");
    }
}