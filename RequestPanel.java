import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RequestPanel extends JPanel {

    JTextField patientIdField, unitsField;
    JComboBox<String> priorityBox;

    JTable table;
    DefaultTableModel model;

    public RequestPanel() {

        setLayout(new BorderLayout());

        JLabel title = new JLabel("Blood Request Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setBorder(
                BorderFactory.createEmptyBorder(15,20,15,20)
        );

        add(title, BorderLayout.NORTH);

        // LEFT
        JPanel left =
                new JPanel(new GridLayout(5,2,10,10));

        left.setBorder(
                BorderFactory.createEmptyBorder(20,20,20,20)
        );

        patientIdField = new JTextField();
        unitsField = new JTextField();

        String priorities[] = {
                "Normal",
                "Urgent",
                "Critical"
        };

        priorityBox =
                new JComboBox<>(priorities);

        left.add(new JLabel("Patient ID"));
        left.add(patientIdField);

        left.add(new JLabel("Units Required"));
        left.add(unitsField);

        left.add(new JLabel("Priority"));
        left.add(priorityBox);

        JButton requestBtn =
                new JButton("Create Request");

        JButton deleteBtn =
                new JButton("Delete");

        JButton refreshBtn =
                new JButton("Refresh");

        left.add(requestBtn);
        left.add(deleteBtn);

        add(left, BorderLayout.WEST);

        // TABLE
        model = new DefaultTableModel(
                new String[]{
                        "Request ID",
                        "Patient ID",
                        "Blood Group",
                        "Units",
                        "Status",
                        "Priority"
                },0
        );

        table = new JTable(model);

        JPanel center =
                new JPanel(new BorderLayout());

        center.add(
                new JScrollPane(table),
                BorderLayout.CENTER
        );

        center.add(
                refreshBtn,
                BorderLayout.SOUTH
        );

        add(center, BorderLayout.CENTER);

        requestBtn.addActionListener(e -> {
            createRequest();
            loadRequests();
        });

        deleteBtn.addActionListener(e -> {
            deleteRequest();
            loadRequests();
        });

        refreshBtn.addActionListener(
                e -> loadRequests()
        );

        loadRequests();
    }

    // CREATE REQUEST
    private void createRequest() {

        try {

            Connection con =
                    DBConnection.getConnection();

            int patientId =
                    Integer.parseInt(
                            patientIdField.getText()
                    );

            int unitsRequired =
                    Integer.parseInt(
                            unitsField.getText()
                    );

            if(unitsRequired <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Units must be greater than 0"
                );

                return;
            }

            // CHECK PENDING REQUEST
            PreparedStatement check =
                    con.prepareStatement(
                            "SELECT * FROM request WHERE patient_id=? AND status='Pending'"
                    );

            check.setInt(1, patientId);

            ResultSet rsCheck =
                    check.executeQuery();

            if(rsCheck.next()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Patient already has pending request"
                );

                con.close();
                return;
            }

            // GET PATIENT BLOOD GROUP
            PreparedStatement getPatient =
                    con.prepareStatement(
                            "SELECT blood_group FROM patient WHERE patient_id=?"
                    );

            getPatient.setInt(1, patientId);

            ResultSet rs =
                    getPatient.executeQuery();

            if(!rs.next()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Patient not found"
                );

                con.close();
                return;
            }

            String bloodGroup =
                    rs.getString("blood_group");

            // CHECK STOCK
            PreparedStatement stockCheck =
                    con.prepareStatement(
                            "SELECT units_available FROM blood_stock WHERE blood_group=?"
                    );

            stockCheck.setString(
                    1,
                    bloodGroup
            );

            ResultSet stockRs =
                    stockCheck.executeQuery();

            int available = 0;

            if(stockRs.next()) {

                available =
                        stockRs.getInt(
                                "units_available"
                        );
            }

            String status;

            if(available >= unitsRequired) {

                status = "Approved";

                // UPDATE STOCK
                PreparedStatement updateStock =
                        con.prepareStatement(
                                "UPDATE blood_stock SET units_available = units_available - ? WHERE blood_group=?"
                        );

                updateStock.setInt(
                        1,
                        unitsRequired
                );

                updateStock.setString(
                        2,
                        bloodGroup
                );

                updateStock.executeUpdate();

            }

            else {

                status = "Pending";
            }

            // INSERT REQUEST
            PreparedStatement ps =
                    con.prepareStatement(
                            "INSERT INTO request(patient_id,blood_group,units_required,request_date,status,priority) VALUES(?,?,?,CURDATE(),?,?)"
                    );

            ps.setInt(1, patientId);
            ps.setString(2, bloodGroup);
            ps.setInt(3, unitsRequired);
            ps.setString(4, status);

            ps.setString(
                    5,
                    priorityBox.getSelectedItem().toString()
            );

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Request Created : " + status
            );

            con.close();

            clearFields();
        }

        catch(Exception e) {

            e.printStackTrace();
        }
    }

    // DELETE REQUEST
    private void deleteRequest() {

        int row =
                table.getSelectedRow();

        if(row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select request first"
            );

            return;
        }

        int requestId =
                Integer.parseInt(
                        model.getValueAt(row,0).toString()
                );

        try {

            Connection con =
                    DBConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(
                            "DELETE FROM request WHERE request_id=?"
                    );

            ps.setInt(1, requestId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Request Deleted"
            );

            con.close();
        }

        catch(Exception e) {

            e.printStackTrace();
        }
    }

    // LOAD
    private void loadRequests() {

        try {

            model.setRowCount(0);

            Connection con =
                    DBConnection.getConnection();

            Statement st =
                    con.createStatement();

            ResultSet rs =
                    st.executeQuery(
                            "SELECT * FROM request"
                    );

            while(rs.next()) {

                model.addRow(new Object[]{

                        rs.getInt("request_id"),
                        rs.getInt("patient_id"),
                        rs.getString("blood_group"),
                        rs.getInt("units_required"),
                        rs.getString("status"),
                        rs.getString("priority")
                });
            }

            con.close();
        }

        catch(Exception e) {

            e.printStackTrace();
        }
    }

    private void clearFields() {

        patientIdField.setText("");
        unitsField.setText("");
    }
}