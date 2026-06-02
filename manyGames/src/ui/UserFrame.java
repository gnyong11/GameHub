package ui;

import user.User;
import user.UserManager;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class UserFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private JPanel p = new JPanel();
    private JLabel label1 = new JLabel("아이디 : ");
    private JLabel label2 = new JLabel("비밀번호 : ");
    private JTextField id = new JTextField(15);
    private JPasswordField pw = new JPasswordField(15);
    private JButton loginBt = new JButton("로그인");
    private JButton signUpBt = new JButton("회원가입");
    private UserManager userManager = new UserManager();

    static final Font boldFont = new Font("Malgun Gothic", Font.BOLD, 16);

    public UserFrame() {
        setSize(400, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        p.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        p.setLayout(new GridLayout(3, 2, 10, 15));
        setTitle("5팀 Login");

        label1.setFont(boldFont);
        label2.setFont(boldFont);
        loginBt.setFont(boldFont);
        loginBt.setBackground(Color.WHITE);
        loginBt.setForeground(Color.BLACK);
        signUpBt.setFont(boldFont);
        signUpBt.setBackground(Color.WHITE);
        signUpBt.setForeground(Color.BLACK);

        loginBt.addActionListener(new MyListener());
        signUpBt.addActionListener(new MyListener());

        p.add(label1);
        p.add(id);
        p.add(label2);
        p.add(pw);
        p.add(loginBt);
        p.add(signUpBt);
        add(p);

        setVisible(true);
    }

    class MyListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            JButton clickBt = (JButton) e.getSource();

            if (clickBt == loginBt) {
                String inputId = id.getText();
                String inputPw = new String(pw.getPassword());
                User user = userManager.findByLogin(inputId, inputPw);

                if (user != null) {
                    JOptionPane.showMessageDialog(UserFrame.this, "로그인 성공!");
                    dispose();
                    new MainLobbyFrame(user);
                    return;
                }

                JOptionPane.showMessageDialog(UserFrame.this, "아이디 또는 비밀번호가 틀렸습니다.");
            } else if (clickBt == signUpBt) {
                new SignUpDialog(UserFrame.this);
            }
        }
    }

    public static void main(String[] args) {
        new UserFrame();
    }
}

class SignUpDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private JPanel p = new JPanel();
    private JLabel idLabel = new JLabel("새 아이디 : ");
    private JLabel pwLabel = new JLabel("새 비밀번호 : ");
    private JTextField newId = new JTextField(15);
    private JPasswordField newPw = new JPasswordField(15);
    private JButton completeBt = new JButton("가입 완료");
    private UserManager userManager = new UserManager();

    public SignUpDialog(JFrame owner) {
        super(owner, "회원가입", true);
        setSize(400, 220);
        setLocationRelativeTo(owner);

        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        p.setLayout(new GridLayout(3, 2, 10, 15));

        idLabel.setFont(UserFrame.boldFont);
        pwLabel.setFont(UserFrame.boldFont);
        completeBt.setFont(UserFrame.boldFont);
        completeBt.setBackground(Color.WHITE);
        completeBt.setForeground(Color.BLACK);

        p.add(idLabel);
        p.add(newId);
        p.add(pwLabel);
        p.add(newPw);
        p.add(new JLabel(""));
        p.add(completeBt);
        add(p);

        completeBt.addActionListener(e -> {
            String id = newId.getText();
            String pw = new String(newPw.getPassword());

            if (id.isEmpty() || pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "빈칸을 채워주세요.", "경고", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (userManager.existsById(id)) {
                JOptionPane.showMessageDialog(this, "이미 존재하는 아이디입니다.", "중복 오류", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                userManager.addUser(new User(id, pw, id));
                JOptionPane.showMessageDialog(this, "회원가입 완료!");
                dispose();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "파일 저장 실패", "오류", JOptionPane.ERROR_MESSAGE);
            }
        });
        setVisible(true);
    }
}
