import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class welcomepage extends JFrame implements ActionListener {

    JButton btnRegister, btnLogin;

    public welcomepage() {
        setTitle("Welcome");
        setSize(300, 150);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(2, 1, 10, 10));

        btnRegister = new JButton("Register");
        btnRegister.addActionListener(this);
        panel.add(btnRegister);

        btnLogin = new JButton("Login");
        btnLogin.addActionListener(this);
        panel.add(btnLogin);

        add(panel);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == btnRegister) {
            new registrationpage(); // opens registration window
        } else if(e.getSource() == btnLogin) {
            new loginpage(); // opens login window
        }
    }

    public static void main(String[] args) {
        new welcomepage();
    }
}