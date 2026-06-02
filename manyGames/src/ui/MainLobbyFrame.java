package ui;

import game.blackjack.BlackjackGame;
import game.omok.Omok;
import game.reaction.ReactionGame;
import user.User;
import user.UserManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainLobbyFrame extends JFrame {
    private static final Color BACKGROUND = new Color(85, 116, 148);
    private static final Color PANEL = new Color(210, 225, 238);
    private static final Color CARD = new Color(232, 241, 248);
    private static final Font TITLE_FONT = new Font("Malgun Gothic", Font.BOLD, 24);
    private static final Font BOLD_FONT = new Font("Malgun Gothic", Font.BOLD, 16);

    private User user;
    private JTextArea records;
    private final UserManager userManager = new UserManager();

    public MainLobbyFrame(User user) {
        this.user = user;

        setTitle("GameHub Launcher - " + user.getNickname());
        setSize(1024, 576);
        setMinimumSize(new Dimension(900, 520));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        add(createMainPanel(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);
        startRecordRefreshTimer();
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

        records = new JTextArea(getRecordText());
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
        panel.setLayout(new GridLayout(2, 1, 0, 16));
        JPanel omokPanel = new JPanel(new BorderLayout());
        JPanel omokMode = new JPanel();
        
        omokPanel.setBackground(Color.WHITE);
        omokMode.setBackground(Color.WHITE);
        
        
        JLabel omokTitle = new JLabel("<html><center><b>" + "오목" + "</b><br>" + "Omok" + "<br><br>" + "15x15보드, 턴제 대전" + "</center></html>", SwingConstants.CENTER);
        omokTitle.setFont(BOLD_FONT);
        omokPanel.add(omokTitle, BorderLayout.CENTER); 

        omokPanel.add(omokMode, BorderLayout.SOUTH);
        omokMode.add(createGameButton2("PVP", () -> openGame(new Omok(user))));
        omokMode.add(createGameButton2("AI", () -> JOptionPane.showMessageDialog(this, "AI 모드는 아직 준비 중입니다.")));
        
        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.add(createGameButton("블랙잭", "Blackjack", "카드 덱, 딜러 대결", () -> openGame(new BlackjackGame(user))));
        bottomPanel.add(createGameButton("반응속도 테스트", "Reaction Test", "클릭 시간 측정", () -> openGame(new ReactionGame(user))));
        
        panel.add(omokPanel);
        panel.add(bottomPanel);
        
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
    
    private JButton createGameButton2(String title ,Runnable action) {
        JButton button = new JButton("<html><center><b>" + title);
        button.setFont(BOLD_FONT);
        button.setBackground(CARD);
        button.setFocusPainted(false);
        button.addActionListener(e -> action.run());
        return button;
    }

    private String getRecordText() {
        return "오목 : " + user.getOmokWin() + "승 " + user.getOmokLose() + "패\n\n" +
                "블랙잭 : " + user.getBlackjackWin() + "승 " + user.getBlackjackDraw() + "무 " + user.getBlackjackLose() + "패\n\n" +
                "반응속도 : " + user.getReactionBestText();
    }

    private void refreshRecords() {
        reloadUserRecord();
        if (records != null) {
            records.setText(getRecordText());
        }
    }

    private void reloadUserRecord() {
        User savedUser = userManager.findByLogin(user.getId(), user.getPassword());
        if (savedUser != null) {
            user = savedUser;
        }
    }

    private void startRecordRefreshTimer() {
        Timer timer = new Timer(30000, e -> refreshRecords());
        timer.start();
    }

    private void openGame(JFrame gameFrame) {
        gameFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                refreshRecords();
            }

            @Override
            public void windowClosing(WindowEvent e) {
                refreshRecords();
            }
        });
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
        new UserFrame();
    }
}
