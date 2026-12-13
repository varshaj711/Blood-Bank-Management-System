import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainDashboard extends JFrame {

    JPanel contentPanel;

    public MainDashboard() {

        setTitle("Blood Bank Pro System");
        setSize(1400, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ================= SIDEBAR =================
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(8,1,12,12));
        sidebar.setPreferredSize(new Dimension(260,0));
        sidebar.setBackground(new Color(18,18,18));
        sidebar.setBorder(
                BorderFactory.createEmptyBorder(20,15,20,15)
        );

        JLabel logo = new JLabel("🩸 BLOOD BANK");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JButton homeBtn =
                createMenuButton("🏠 Dashboard");

        JButton donorBtn =
                createMenuButton("👤 Donors");

        JButton patientBtn =
                createMenuButton("🏥 Patients");

        JButton donationBtn =
                createMenuButton("💉 Donations");

        JButton requestBtn =
                createMenuButton("📋 Requests");

        JButton analyticsBtn =
                createMenuButton("📊 Analytics");

        JButton logoutBtn =
                createMenuButton("🚪 Logout");

        sidebar.add(logo);
        sidebar.add(homeBtn);
        sidebar.add(donorBtn);
        sidebar.add(patientBtn);
        sidebar.add(donationBtn);
        sidebar.add(requestBtn);
        sidebar.add(analyticsBtn);
        sidebar.add(logoutBtn);

        add(sidebar, BorderLayout.WEST);

        // ================= TOP HEADER =================
        JPanel topBar = new JPanel(
                new BorderLayout()
        );

        topBar.setBackground(
                new Color(255,255,255)
        );

        topBar.setBorder(
                BorderFactory.createEmptyBorder(
                        20,25,20,25
                )
        );

        JLabel heading =
                new JLabel(
                        "Hospital Blood Management Dashboard"
                );

        heading.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        26
                )
        );

        JLabel status =
                new JLabel("● System Online");

        status.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        15
                )
        );

        topBar.add(
                heading,
                BorderLayout.WEST
        );

        topBar.add(
                status,
                BorderLayout.EAST
        );

        add(topBar, BorderLayout.NORTH);

        // ================= MAIN CONTENT =================
        contentPanel =
                new JPanel(new BorderLayout());

        contentPanel.setBackground(
                new Color(245,247,250)
        );

        add(contentPanel, BorderLayout.CENTER);

        // ================= FOOTER =================
        JPanel footer =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT
                        )
                );

        footer.setBackground(
                new Color(230,230,230)
        );

        JLabel footerText =
                new JLabel(
                        "Blood Bank Management System | Admin Access"
                );

        footerText.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        13
                )
        );

        footer.add(footerText);

        add(footer, BorderLayout.SOUTH);

        // DEFAULT PAGE
        switchPanel(new HomePanel());

        // ================= ACTIONS =================
        homeBtn.addActionListener(
                e -> switchPanel(new HomePanel())
        );

        donorBtn.addActionListener(
                e -> switchPanel(new DonorPanel())
        );

        patientBtn.addActionListener(
                e -> switchPanel(new PatientPanel())
        );

        donationBtn.addActionListener(
                e -> switchPanel(new DonationPanel())
        );

        requestBtn.addActionListener(
                e -> switchPanel(new RequestPanel())
        );

        analyticsBtn.addActionListener(
                e -> switchPanel(new AnalyticsPanel())
        );

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginPage();
        });

        setVisible(true);
    }

    // ================= BUTTON STYLE =================
    private JButton createMenuButton(String text) {

        JButton btn = new JButton(text);

        btn.setFocusPainted(false);

        btn.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        17
                )
        );

        btn.setBackground(
                new Color(40,40,40)
        );

        btn.setForeground(Color.WHITE);

        btn.setBorder(
                BorderFactory.createEmptyBorder(
                        15,20,15,20
                )
        );

        btn.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        // HOVER EFFECT
        btn.addMouseListener(
                new MouseAdapter() {

                    public void mouseEntered(
                            MouseEvent e
                    ) {

                        btn.setBackground(
                                new Color(
                                        192,57,43
                                )
                        );
                    }

                    public void mouseExited(
                            MouseEvent e
                    ) {

                        btn.setBackground(
                                new Color(
                                        40,40,40
                                )
                        );
                    }
                }
        );

        return btn;
    }

    // ================= SWITCH PANEL =================
    private void switchPanel(JPanel panel) {

        contentPanel.removeAll();

        contentPanel.add(
                panel,
                BorderLayout.CENTER
        );

        contentPanel.revalidate();
        contentPanel.repaint();
    }
}