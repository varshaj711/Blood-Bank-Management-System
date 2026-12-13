import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class HomePanel extends JPanel {

    JLabel donorLabel;
    JLabel patientLabel;
    JLabel stockLabel;

    DefaultTableModel donorModel;
    DefaultTableModel requestModel;

    JTextArea lowStockArea;

    public HomePanel() {

        setLayout(new BorderLayout(15,15));
        setBackground(new Color(240,242,245));

        // ================= TOP CARDS =================
        JPanel topPanel =
                new JPanel(new GridLayout(1,3,20,20));

        topPanel.setBorder(
                BorderFactory.createEmptyBorder(20,20,20,20)
        );

        donorLabel = createValueLabel();
        patientLabel = createValueLabel();
        stockLabel = createValueLabel();

        topPanel.add(
                createStatCard(
                        "👤 Total Donors",
                        donorLabel,
                        new Color(52,152,219)
                )
        );

        topPanel.add(
                createStatCard(
                        "🏥 Total Patients",
                        patientLabel,
                        new Color(39,174,96)
                )
        );

        topPanel.add(
                createStatCard(
                        "🩸 Blood Units",
                        stockLabel,
                        new Color(192,57,43)
                )
        );

        add(topPanel, BorderLayout.NORTH);

        // ================= CENTER =================
        JPanel center =
                new JPanel(new GridLayout(1,2,20,20));

        center.setBorder(
                BorderFactory.createEmptyBorder(0,20,20,20)
        );

        // Donor Table
        donorModel =
                new DefaultTableModel(
                        new String[]{
                                "ID",
                                "Name",
                                "Blood Group"
                        },0
                );

        JTable donorTable =
                new JTable(donorModel);

        styleTable(donorTable);

        JPanel donorPanel =
                createTablePanel(
                        "🧑 Recent Donors",
                        donorTable
                );

        // Request Table
        requestModel =
                new DefaultTableModel(
                        new String[]{
                                "Req ID",
                                "Patient ID",
                                "Status"
                        },0
                );

        JTable requestTable =
                new JTable(requestModel);

        styleTable(requestTable);

        JPanel requestPanel =
                createTablePanel(
                        "📋 Recent Requests",
                        requestTable
                );

        center.add(donorPanel);
        center.add(requestPanel);

        add(center, BorderLayout.CENTER);

        // ================= RIGHT ALERT PANEL =================
        lowStockArea = new JTextArea();

        lowStockArea.setEditable(false);

        lowStockArea.setFont(
                new Font("Segoe UI", Font.BOLD, 16)
        );

        lowStockArea.setBackground(
                new Color(255,250,250)
        );

        JPanel right =
                new JPanel(new BorderLayout());

        right.setPreferredSize(
                new Dimension(300,0)
        );

        right.setBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(
                                Color.RED,2
                        ),
                        "⚠ Critical Stock Alerts"
                )
        );

        right.add(
                new JScrollPane(lowStockArea)
        );

        add(right, BorderLayout.EAST);

        loadDashboard();
    }

    // ================= CREATE VALUE LABEL =================
    private JLabel createValueLabel() {

        JLabel label =
                new JLabel("0");

        label.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        34
                )
        );

        label.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        label.setForeground(Color.WHITE);

        return label;
    }

    // ================= CARD =================
    private JPanel createStatCard(
            String title,
            JLabel value,
            Color color
    ) {

        JPanel card =
                new JPanel(
                        new GridLayout(2,1)
                );

        card.setBackground(color);

        card.setBorder(
                BorderFactory.createEmptyBorder(
                        15,15,15,15
                )
        );

        JLabel titleLabel =
                new JLabel(title);

        titleLabel.setForeground(Color.WHITE);

        titleLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        18
                )
        );

        titleLabel.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        card.add(titleLabel);
        card.add(value);

        return card;
    }

    // ================= TABLE PANEL =================
    private JPanel createTablePanel(
            String title,
            JTable table
    ) {

        JPanel panel =
                new JPanel(
                        new BorderLayout()
                );

        panel.setBorder(
                BorderFactory.createTitledBorder(title)
        );

        panel.add(
                new JScrollPane(table),
                BorderLayout.CENTER
        );

        return panel;
    }

    // ================= TABLE STYLE =================
    private void styleTable(JTable table) {

        table.setRowHeight(28);

        table.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        14
                )
        );

        JTableHeader header =
                table.getTableHeader();

        header.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        14
                )
        );
    }

    // ================= LOAD DATA =================
    private void loadDashboard() {

        try {

            Connection con =
                    DBConnection.getConnection();

            // DONOR COUNT
            PreparedStatement ps1 =
                    con.prepareStatement(
                            "SELECT COUNT(*) FROM donor"
                    );

            ResultSet rs1 =
                    ps1.executeQuery();

            if(rs1.next()) {

                donorLabel.setText(
                        String.valueOf(
                                rs1.getInt(1)
                        )
                );
            }

            // PATIENT COUNT
            PreparedStatement ps2 =
                    con.prepareStatement(
                            "SELECT COUNT(*) FROM patient"
                    );

            ResultSet rs2 =
                    ps2.executeQuery();

            if(rs2.next()) {

                patientLabel.setText(
                        String.valueOf(
                                rs2.getInt(1)
                        )
                );
            }

            // STOCK
            PreparedStatement ps3 =
                    con.prepareStatement(
                            "SELECT SUM(units_available) FROM blood_stock"
                    );

            ResultSet rs3 =
                    ps3.executeQuery();

            if(rs3.next()) {

                stockLabel.setText(
                        String.valueOf(
                                rs3.getInt(1)
                        )
                );
            }

            // RECENT DONORS
            donorModel.setRowCount(0);

            PreparedStatement ps4 =
                    con.prepareStatement(
                            "SELECT donor_id,name,blood_group FROM donor ORDER BY donor_id DESC LIMIT 5"
                    );

            ResultSet rs4 =
                    ps4.executeQuery();

            while(rs4.next()) {

                donorModel.addRow(
                        new Object[]{

                                rs4.getInt(1),
                                rs4.getString(2),
                                rs4.getString(3)
                        }
                );
            }

            // RECENT REQUESTS
            requestModel.setRowCount(0);

            PreparedStatement ps5 =
                    con.prepareStatement(
                            "SELECT request_id,patient_id,status FROM request ORDER BY request_id DESC LIMIT 5"
                    );

            ResultSet rs5 =
                    ps5.executeQuery();

            while(rs5.next()) {

                requestModel.addRow(
                        new Object[]{

                                rs5.getInt(1),
                                rs5.getInt(2),
                                rs5.getString(3)
                        }
                );
            }

            // LOW STOCK
            lowStockArea.setText("");

            PreparedStatement ps6 =
                    con.prepareStatement(
                            "SELECT blood_group,units_available FROM blood_stock WHERE units_available < 5"
                    );

            ResultSet rs6 =
                    ps6.executeQuery();

            boolean found = false;

            while(rs6.next()) {

                found = true;

                lowStockArea.append(
                        rs6.getString(1)
                                + "  →  "
                                + rs6.getInt(2)
                                + " units\n\n"
                );
            }

            if(!found) {

                lowStockArea.setText(
                        "✅ All blood groups sufficiently stocked"
                );
            }

            con.close();
        }

        catch(Exception e) {

            e.printStackTrace();
        }
    }
}
