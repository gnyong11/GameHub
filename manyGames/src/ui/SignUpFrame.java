package ui;

import user.LoginService;

import javax.swing.*;
import java.awt.*;

public class SignUpFrame extends JFrame {
    private final LoginService loginService = new LoginService();
    private final Font boldFont = new Font("Malgun Gothic", Font.BOLD, 14);

    public SignUpFrame(JFrame owner) {
        setTitle("회원가입");
        setSize(330, 250);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(owner);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField idField = new JTextField();
        JPasswordField pwField = new JPasswordField();
        JTextField nicknameField = new JTextField();

        panel.add(createLabel("아이디:"));
        panel.add(idField);
        panel.add(createLabel("비밀번호:"));
        panel.add(pwField);
        panel.add(createLabel("닉네임:"));
        panel.add(nicknameField);

        JButton saveBtn = new JButton("가입 완료");
        saveBtn.setFont(boldFont);
        panel.add(new JLabel(""));
        panel.add(saveBtn);

        saveBtn.addActionListener(e -> signUp(idField, pwField, nicknameField));

        add(panel);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(boldFont);
        return label;
    }

    private void signUp(JTextField idField, JPasswordField pwField, JTextField nicknameField) {
        LoginService.SignUpResult result = loginService.signUp(
                idField.getText().trim(),
                new String(pwField.getPassword()),
                nicknameField.getText().trim()
        );

        switch (result) {
            case SUCCESS -> {
                JOptionPane.showMessageDialog(this, "회원가입 완료!");
                dispose();
            }
            case EMPTY_FIELD -> JOptionPane.showMessageDialog(this, "모든 항목을 입력해주세요.", "경고", JOptionPane.WARNING_MESSAGE);
            case DUPLICATE_ID -> JOptionPane.showMessageDialog(this, "이미 존재하는 아이디입니다.", "아이디 중복", JOptionPane.ERROR_MESSAGE);
            case DUPLICATE_NICKNAME -> JOptionPane.showMessageDialog(this, "이미 존재하는 닉네임입니다.", "닉네임 중복", JOptionPane.ERROR_MESSAGE);
            case FILE_ERROR -> JOptionPane.showMessageDialog(this, "회원 정보를 저장하지 못했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
        }
    }
}
