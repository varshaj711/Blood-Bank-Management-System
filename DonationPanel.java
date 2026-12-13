import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DonationPanel extends JPanel {

    JTextField donorIdField, unitsField;
    JTable table;
    DefaultTableModel model;

    public DonationPanel() {

        setLayout(new BorderLayout());
        setBackground(new Color(245,247,250));

        JLabel title = new JLabel("Donation Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setBorder(
                BorderFactory.createEmptyBorder(15,20,15,20)
        );

        add(title, BorderLayout.NORTH);

        JPanel left = new JPanel(new GridLayout(3,2,10,10));
        left.setBorder(
                BorderFactory.createEmptyBorder(20,20,20,20)
        );

        donorIdField = new JTextField();
        unitsField = new JTextField();

        left.add(new JLabel("Donor ID"));
        left.add(donorIdField);

        left.add(new JLabel("Units Donated"));
        left.add(unitsField);

        JButton donateBtn = new JButton("Add Donation");
        JButton refreshBtn = new JButton("Refresh");

        left.add(donateBtn);
        left.add(refreshBtn);

        add(left, BorderLayout.WEST);

        model = new DefaultTableModel(
                new String[]{
                        "Donation ID",
                        "Donor ID",
                        "Blood Group",
                        "Units",
                        "Date"
                },0
        );

        table = new JTable(model);

        add(new JScrollPane(table), BorderLayout.CENTER);

        donateBtn.addActionListener(e -> {

            addDonation();
            loadDonations();

        });

        refreshBtn.addActionListener(e -> loadDonations());

        loadDonations();
    }

    // ==========================
    // ADD DONATION
    // ==========================
    private void addDonation() {

        try {

            Connection con = DBConnection.getConnection();

            int donorId =
                    Integer.parseInt(
                            donorIdField.getText()
                    );

            int units =
                    Integer.parseInt(
                            unitsField.getText()
                    );

            // Check donor
            PreparedStatement donor =
                    con.prepareStatement(
                            "SELECT blood_group FROM donor WHERE donor_id=?"
                    );

            donor.setInt(1, donorId);

            ResultSet donorRs =
                    donor.executeQuery();

            if(!donorRs.next()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Donor not found"
                );

                con.close();
                return;
            }

            String bloodGroup =
                    donorRs.getString("blood_group");

            // Add donation
            PreparedStatement add =
                    con.prepareStatement(
                            "INSERT INTO donation(donor_id,blood_group,units_donated,donation_date) VALUES(?,?,?,CURDATE())"
                    );

            add.setInt(1, donorId);
            add.setString(2, bloodGroup);
            add.setInt(3, units);

            add.executeUpdate();

            // Increase stock
            PreparedStatement increase =
                    con.prepareStatement(
                            "UPDATE blood_stock SET units_available = units_available + ? WHERE blood_group=?"
                    );

            increase.setInt(1, units);
            increase.setString(2, bloodGroup);

            increase.executeUpdate();

            // Check pending requests
            PreparedStatement pending =
                    con.prepareStatement(
                            "SELECT request_id, units_required " +
                            "FROM request " +
                            "WHERE status='Pending' AND blood_group=? " +
                            "ORDER BY request_id"
                    );

            pending.setString(1, bloodGroup);

            ResultSet pendingRs =
                    pending.executeQuery();

            while(pendingRs.next()) {

                int requestId =
                        pendingRs.getInt("request_id");

                int required =
                        pendingRs.getInt("units_required");

                PreparedStatement stock =
                        con.prepareStatement(
                                "SELECT units_available FROM blood_stock WHERE blood_group=?"
                        );

                stock.setString(1, bloodGroup);

                ResultSet stockRs =
                        stock.executeQuery();

                if(stockRs.next()) {

                    int available =
                            stockRs.getInt("units_available");

                    if(available >= required) {

                        PreparedStatement approve =
                                con.prepareStatement(
                                        "UPDATE request SET status='Approved' WHERE request_id=?"
                                );

                        approve.setInt(1, requestId);
                        approve.executeUpdate();

                        PreparedStatement reduce =
                                con.prepareStatement(
                                        "UPDATE blood_stock SET units_available = units_available - ? WHERE blood_group=?"
                                );

                        reduce.setInt(1, required);
                        reduce.setString(2, bloodGroup);

                        reduce.executeUpdate();
                    }
                }
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Donation Added Successfully"
            );

            clearFields();

            con.close();

        }

        catch(Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );
        }
    }
        // ==========================
    // LOAD DONATIONS
    // ==========================
    private void loadDonations() {

        try {

            model.setRowCount(0);

            Connection con = DBConnection.getConnection();

            Statement st = con.createStatement();

            ResultSet rs =
                    st.executeQuery(
                            "SELECT * FROM donation ORDER BY donation_id DESC"
                    );

            while(rs.next()) {

                model.addRow(new Object[]{

                        rs.getInt("donation_id"),
                        rs.getInt("donor_id"),
                        rs.getString("blood_group"),
                        rs.getInt("units_donated"),
                        rs.getDate("donation_date")
                });
            }

            con.close();

        }

        catch(Exception e) {

            e.printStackTrace();
        }
    }

    // ==========================
    // CLEAR FIELDS
    // ==========================
    private void clearFields() {

        donorIdField.setText("");
        unitsField.setText("");
    }

}