import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AnalyticsPanel extends JPanel {

    JLabel donorLabel;
    JLabel patientLabel;
    JLabel requestLabel;
    JLabel donationLabel;
    JTextArea stockArea;

    public AnalyticsPanel() {

        setLayout(new BorderLayout());
        setBackground(new Color(245,247,250));

        JLabel title = new JLabel("Blood Bank Analytics Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setBorder(
                BorderFactory.createEmptyBorder(15,20,15,20)
        );

        add(title, BorderLayout.NORTH);

        // TOP STATS
        JPanel statsPanel =
                new JPanel(new GridLayout(2,2,20,20));

        statsPanel.setBorder(
                BorderFactory.createEmptyBorder(20,20,20,20)
        );

        donorLabel = createCard("Total Donors");
        patientLabel = createCard("Total Patients");
        requestLabel = createCard("Total Requests");
        donationLabel = createCard("Total Donations");

        statsPanel.add(donorLabel);
        statsPanel.add(patientLabel);
        statsPanel.add(requestLabel);
        statsPanel.add(donationLabel);

        add(statsPanel, BorderLayout.CENTER);

        // STOCK PANEL
        JPanel bottomPanel = new JPanel(new BorderLayout());

        JLabel stockTitle =
                new JLabel("Current Blood Stock");

        stockTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 20)
        );

        stockArea = new JTextArea();
        stockArea.setEditable(false);
        stockArea.setFont(
                new Font("Monospaced", Font.PLAIN, 16)
        );

        bottomPanel.add(stockTitle, BorderLayout.NORTH);
        bottomPanel.add(
                new JScrollPane(stockArea),
                BorderLayout.CENTER
        );

        add(bottomPanel, BorderLayout.SOUTH);

        loadAnalytics();
    }

    private JLabel createCard(String title) {

        JLabel label =
                new JLabel(title + " : 0", SwingConstants.CENTER);

        label.setFont(
                new Font("Segoe UI", Font.BOLD, 20)
        );

        label.setBorder(
                BorderFactory.createLineBorder(Color.GRAY)
        );

        return label;
    }

    private void loadAnalytics() {

        try {

            Connection con =
                    DBConnection.getConnection();

            donorLabel.setText(
                    "Total Donors : " +
                            getCount(con,"donor")
            );

            patientLabel.setText(
                    "Total Patients : " +
                            getCount(con,"patient")
            );

            requestLabel.setText(
                    "Total Requests : " +
                            getCount(con,"request")
            );

            donationLabel.setText(
                    "Total Donations : " +
                            getCount(con,"donation")
            );

            // blood stock
            Statement st =
                    con.createStatement();

            ResultSet rs =
                    st.executeQuery(
                            "SELECT * FROM blood_stock"
                    );

            StringBuilder sb =
                    new StringBuilder();

            while(rs.next()) {

                sb.append(
                        rs.getString("blood_group")
                )
                        .append("   ->   ")
                        .append(
                                rs.getInt("units_available")
                        )
                        .append(" units\n");
            }

            stockArea.setText(sb.toString());

            con.close();

        } catch(Exception e) {

            e.printStackTrace();
        }
    }

    private int getCount(
            Connection con,
            String table
    ) throws Exception {

        Statement st =
                con.createStatement();

        ResultSet rs =
                st.executeQuery(
                        "SELECT COUNT(*) FROM " + table
                );

        rs.next();

        return rs.getInt(1);
    }
}