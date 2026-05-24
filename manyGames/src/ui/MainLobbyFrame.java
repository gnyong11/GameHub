package ui;

import game.blackjack.BlackjackGame;
import game.minesweeper.MinesweeperGame;
import game.omok.Omok;
import game.reaction.ReactionGame;
import user.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainLobbyFrame extends JFrame {
    private static final Color BACKGROUND = new Color(85, 116, 148);
    private static final Color PANEL = new Color(210, 225, 238);
    private static final Color CARD = new Color(232, 241, 248);
    private static final Font TITLE_FONT = new Font("Malgun Gothic", Font.BOLD, 24);
    private static final Font BOLD_FONT = new Font("Malgun Gothic", Font.BOLD, 16);

    private final User user;

    public MainLobbyFrame(User user) {
        this.user = user;

        setTitle("GameHub Launcher - " + user.getNickname());
        setSize(1024, 576);
        setMinimumSize(new Dimension(900, 520));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        add(createMainPanel(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);
        setVisible(true);
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(40, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;

        gbc.gridx = 0;
        gbc.weightx = 0.4;
        gbc.insets = new Insets(0, 0, 0, 24);
        mainPanel.add(createProfilePanel(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.6;
        gbc.insets = new Insets(0, 0, 0, 0);
        mainPanel.add(createGamePanel(), gbc);

        return mainPanel;
    }

    private JPanel createProfilePanel() {
        JPanel panel = createBoxPanel("User Profile");
        panel.setLayout(new BorderLayout(0, 16));

        JLabel welcomeLabel = new JLabel(user.getNickname() + "님 환영합니다!", SwingConstants.CENTER);
        welcomeLabel.setFont(TITLE_FONT);
        panel.add(welcomeLabel, BorderLayout.NORTH);

        JTextArea records = new JTextArea(
                "오목 : 1승 0패 (1 W, 0 L)\n\n" +
                "지뢰찾기 : 최고 기록 45초 / 성공 1회\n\n" +
                "블랙잭 : 1승 0무 0패 (1 W, 0 D, 0 L)\n\n" +
                "반응속도 : 최고 기록 235ms"
        );
        records.setEditable(false);
        records.setFont(BOLD_FONT);
        records.setBackground(Color.WHITE);
        records.setBorder(new EmptyBorder(18, 18, 18, 18));
        panel.add(records, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(createButton("마이페이지", () -> new MyPageFrame(user)));
        buttonPanel.add(createButton("로그아웃", this::logout));
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createGamePanel() {
        JPanel panel = createBoxPanel("Game Selection");
        panel.setLayout(new GridLayout(2, 2, 14, 14));

        panel.add(createGameButton("오목", "Omok (1:1/AI)", "15x15 보드, 턴제 대전", () -> new Omok().start()));
        panel.add(createGameButton("지뢰찾기", "Minesweeper", "난이도 선택, 랜덤 배치", () -> new MinesweeperGame().start()));
        panel.add(createGameButton("블랙잭", "Blackjack", "카드 덱, 딜러 대결", () -> new BlackjackGame().start()));
        panel.add(createGameButton("반응속도 테스트", "Reaction Test", "클릭 시간 측정", () -> new ReactionGame().start()));

        return panel;
    }

    private JPanel createBoxPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                new EmptyBorder(16, 16, 16, 16)
                
        ));
        return panel;
    }

    private JButton createGameButton(String title, String subtitle, String description, Runnable action) {
        JButton button = new JButton("<html><center><b>" + title + "</b><br>" + subtitle + "<br><br>" + description + "</center></html>");
        button.setFont(BOLD_FONT);
        button.setBackground(CARD);
        button.setFocusPainted(false);
        button.addActionListener(e -> action.run());
        return button;
    }

    private JButton createButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(BOLD_FONT);
        button.setFocusPainted(false);
        button.addActionListener(e -> action.run());
        return button;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(new EmptyBorder(4, 6, 4, 6));
        statusBar.add(new JLabel(user.getNickname() + " - Online"), BorderLayout.WEST);
        statusBar.add(new JLabel("GameHub v1.0"), BorderLayout.EAST);
        return statusBar;
    }

    private void logout() {
        dispose();
        new LoginFrame();
    }
}
