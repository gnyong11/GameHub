package ui;

import user.User;

import javax.swing.*;
import java.awt.*;

public class MyPageFrame extends JFrame {
    public MyPageFrame(User user) {
        setTitle("마이페이지");
        setSize(320, 220);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        panel.add(new JLabel("아이디: " + user.getId()));
        panel.add(new JLabel("닉네임: " + user.getNickname()));
        panel.add(new JLabel("현재 상태: Online"));

        add(panel);
        setVisible(true);
    }
}
