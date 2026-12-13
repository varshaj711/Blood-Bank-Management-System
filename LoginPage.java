import javax.swing.*;
import java.awt.*;

public class LoginPage extends JFrame {

    JTextField usernameField;
    JPasswordField passwordField;

    public LoginPage() {

        setTitle("Blood Bank Management System");
        setSize(500,300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(3,2,10,10));
        panel.setBorder(BorderFactory.createEmptyBorder(40,40,40,40));

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        JButton loginBtn = new JButton("Login");

        panel.add(new JLabel("Username"));
        panel.add(usernameField);

        panel.add(new JLabel("Password"));
        panel.add(passwordField);

        panel.add(new JLabel(""));
        panel.add(loginBtn);

        add(panel);

        loginBtn.addActionListener(e -> login());

        setVisible(true);
    }

    private void login() {

        String user = usernameField.getText();
        String pass = String.valueOf(passwordField.getPassword());

        if(user.equals("admin") && pass.equals("admin123")) {

            dispose();
            new MainDashboard();
        } else {

            JOptionPane.showMessageDialog(this,"Invalid Login");
        }
    }

    public static void main(String[] args) {

        new LoginPage();
    }
}