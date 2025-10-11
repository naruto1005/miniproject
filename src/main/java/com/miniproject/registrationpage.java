import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class registrationpage extends JFrame implements ActionListener {

    JTextField tfName, tfEmail;
    JPasswordField pfPassword;
    JButton btnRegister;

    final String DB_URL = "jdbc:mysql://localhost:3306/review_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    final String DB_USER = "appuser";
    final String DB_PASS = "app_password";

    public registrationpage() {
        setTitle("User Registration");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));

        panel.add(new JLabel("Name:"));
        tfName = new JTextField();
        panel.add(tfName);

        panel.add(new JLabel("Email:"));
        tfEmail = new JTextField();
        panel.add(tfEmail);

        panel.add(new JLabel("Password:"));
        pfPassword = new JPasswordField();
        panel.add(pfPassword);

        btnRegister = new JButton("Register");
        btnRegister.addActionListener(this);
        panel.add(btnRegister);

        add(panel);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnRegister) {
            String name = tfName.getText().trim();
            String email = tfEmail.getText().trim();
            String password = String.valueOf(pfPassword.getPassword()).trim();

            if(name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields");
                return;
            }

            String passwordHash = hashPassword(password);

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                PreparedStatement psCheck = conn.prepareStatement("SELECT * FROM users WHERE email=?");
                psCheck.setString(1, email);
                ResultSet rsCheck = psCheck.executeQuery();

                if(rsCheck.next()) {
                    JOptionPane.showMessageDialog(this, "Email already registered! Try logging in.");
                    rsCheck.close();
                    psCheck.close();
                    conn.close();
                    return; // stop registration
                }
                rsCheck.close();
                psCheck.close();

                String query = "INSERT INTO users (name, email, password_hash, email_verified) VALUES (?, ?, ?, 0)";
                PreparedStatement ps = conn.prepareStatement(query);
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, passwordHash);

                int row = ps.executeUpdate();
                if(row > 0) {
                    JOptionPane.showMessageDialog(this, "Registration Successful! Please verify your email.");
                    new verificationpage(email); // Open verification page automatically
                    this.dispose();
                }

                ps.close();
                conn.close();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "SQL Error: " + ex.getMessage());
            } catch (ClassNotFoundException ex) {
                JOptionPane.showMessageDialog(this, "MySQL Driver not found. Make sure the connector is added.");
            }
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for(byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void main(String[] args) {
        new registrationpage();
    }
}