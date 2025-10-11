import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

public class verificationpage extends JFrame implements ActionListener {

    JTextField tfEmail, tfToken;
    JButton btnSendToken, btnVerifyToken;

    final String DB_URL = "jdbc:mysql://localhost:3306/review_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    final String DB_USER = "appuser";
    final String DB_PASS = "app_password";

    public verificationpage(String email) {
        setTitle("Email Verification");
        setSize(500, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));

        panel.add(new JLabel("Your Email:"));
        tfEmail = new JTextField(email);
        panel.add(tfEmail);

        btnSendToken = new JButton("Send Verification Token");
        btnSendToken.addActionListener(this);
        panel.add(btnSendToken);

        panel.add(new JLabel("Enter Token Received:"));
        tfToken = new JTextField();
        panel.add(tfToken);

        btnVerifyToken = new JButton("Verify Email");
        btnVerifyToken.addActionListener(this);
        panel.add(btnVerifyToken);

        add(panel);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSendToken) sendEmailToken();
        else if (e.getSource() == btnVerifyToken) verifyEmailToken();
    }

    private void sendEmailToken() {
        String email = tfEmail.getText().trim();
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter your email");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

            PreparedStatement ps = conn.prepareStatement("SELECT user_id FROM users WHERE email=?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                long userId = rs.getLong("user_id");
                String token = UUID.randomUUID().toString();
                String tokenHash = hashPassword(token);
                LocalDateTime expiry = LocalDateTime.now().plusMinutes(30);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                // Save token in database
                PreparedStatement psInsert = conn.prepareStatement(
                        "INSERT INTO email_verification_tokens (user_id, token_hash, expires_at) VALUES (?, ?, ?)");
                psInsert.setLong(1, userId);
                psInsert.setString(2, tokenHash);
                psInsert.setString(3, expiry.format(formatter));
                psInsert.executeUpdate();

                // Email sending
                String fromEmail = "veri10fication@gmail.com";        // <-- replace with your Gmail
                String fromPassword = "swmi lvfh wwqu edyc";        // <-- replace with App Password

                Properties props = new Properties();
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.host", "smtp.gmail.com");
                props.put("mail.smtp.port", "587");

                Session session = Session.getInstance(props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(fromEmail, fromPassword);
                    }
                });

                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(fromEmail));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(email));
                message.setSubject("Your Verification Token");
                message.setText("Hello,\n\nYour verification token is:\n" + token +
                        "\n\nThis token expires in 30 minutes.\n\nThank you.");

                Transport.send(message);

                JOptionPane.showMessageDialog(this, "Verification token sent to your email!");
            } else {
                JOptionPane.showMessageDialog(this, "Email not registered");
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void verifyEmailToken() {
        String email = tfEmail.getText().trim();
        String tokenInput = tfToken.getText().trim();
        if (email.isEmpty() || tokenInput.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill email and token");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

            PreparedStatement ps = conn.prepareStatement("SELECT user_id FROM users WHERE email=?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                long userId = rs.getLong("user_id");

                PreparedStatement psToken = conn.prepareStatement(
                        "SELECT token_hash, expires_at FROM email_verification_tokens WHERE user_id=? ORDER BY id DESC LIMIT 1");
                psToken.setLong(1, userId);
                ResultSet rsToken = psToken.executeQuery();

                if (rsToken.next()) {
                    String tokenHash = rsToken.getString("token_hash");
                    Timestamp expiry = rsToken.getTimestamp("expires_at");

                    if (expiry.before(new Timestamp(System.currentTimeMillis()))) {
                        JOptionPane.showMessageDialog(this, "Token expired!");
                    } else if (hashPassword(tokenInput).equals(tokenHash)) {
                        PreparedStatement psUpdate = conn.prepareStatement(
                                "UPDATE users SET email_verified=1 WHERE user_id=?");
                        psUpdate.setLong(1, userId);
                        psUpdate.executeUpdate();
                        JOptionPane.showMessageDialog(this, "Email verified successfully!");
                    } else {
                        JOptionPane.showMessageDialog(this, "Invalid token!");
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "No token found, request one first.");
                }

                rsToken.close();
                psToken.close();
            } else {
                JOptionPane.showMessageDialog(this, "Email not found!");
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private String hashPassword(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void main(String[] args) {
        new verificationpage(""); // You can pass pre-filled email here
    }
}
