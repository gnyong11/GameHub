package ui;

import user.LoginService;
import user.User;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField idField = new JTextField(15);
    private final JPasswordField pwField = new JPasswordField(15);
    private final LoginService loginService = new LoginService();
    private final Font boldFont = new Font("Malgun Gothic", Font.BOLD, 14);

    public LoginFrame() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        setTitle("로그인");
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel idLabel = new JLabel("아이디:");
        JLabel pwLabel = new JLabel("비밀번호:");
        idLabel.setFont(boldFont);
        pwLabel.setFont(boldFont);

        panel.add(idLabel);
        panel.add(idField);
        panel.add(pwLabel);
        panel.add(pwField);

        JButton loginBtn = new JButton("로그인");
        JButton signUpBtn = new JButton("회원가입");
        loginBtn.setFont(boldFont);
        signUpBtn.setFont(boldFont);

        panel.add(loginBtn);
        panel.add(signUpBtn);

        loginBtn.addActionListener(e -> login());
        signUpBtn.addActionListener(e -> new SignUpFrame(this));

        add(panel);
        setVisible(true);
    }

    private void login() {
        String id = idField.getText().trim();
        String password = new String(pwField.getPassword());
        User user = loginService.login(id, password);

        if (user == null) {
            JOptionPane.showMessageDialog(this, "아이디 또는 비밀번호가 틀립니다.", "오류", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, user.getNickname() + "님 환영합니다! 로그인 성공!");
        dispose();
        new MainLobbyFrame(user);
    }
}
