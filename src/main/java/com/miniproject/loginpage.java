import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class loginpage extends JFrame implements ActionListener {

    JTextField tfEmail;
    JPasswordField pfPassword;
    JButton btnLogin;

    final String DB_URL = "jdbc:mysql://localhost:3306/review_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    final String DB_USER = "appuser";
    final String DB_PASS = "app_password";

    public loginpage() {
        setTitle("User Login");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3,2,10,10));

        panel.add(new JLabel("Email:"));
        tfEmail = new JTextField();
        panel.add(tfEmail);

        panel.add(new JLabel("Password:"));
        pfPassword = new JPasswordField();
        panel.add(pfPassword);

        btnLogin = new JButton("Login");
        btnLogin.addActionListener(this);
        panel.add(btnLogin);

        add(panel);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == btnLogin) {
            String email = tfEmail.getText().trim();
            String password = String.valueOf(pfPassword.getPassword()).trim();

            if(email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields");
                return;
            }

            String passwordHash = hashPassword(password);

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

                String query = "SELECT password_hash, email_verified FROM users WHERE email=?";
                PreparedStatement ps = conn.prepareStatement(query);
                ps.setString(1, email);
                ResultSet rs = ps.executeQuery();

                if(rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    int emailVerified = rs.getInt("email_verified");

                    if(!storedHash.equals(passwordHash)) {
                        JOptionPane.showMessageDialog(this, "Incorrect password!");
                    } else if(emailVerified == 0) {
                        JOptionPane.showMessageDialog(this, "Email not verified. Please verify your email first.");
                    } else {
                        JOptionPane.showMessageDialog(this, "Login successful! Welcome.");
                        this.dispose();
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "No account found with this email.");
                }

                rs.close();
                ps.close();
                conn.close();
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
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
        new loginpage();
    }
}