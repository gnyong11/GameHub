package game.blackjack;

import javax.swing.*;

import user.User;
import user.UserManager;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 블랙잭 통합 메인 게임 클래스 (로직 + UI)
 */
public class BlackjackGame extends JFrame {

    // 게임 상태 열거형
    public enum GameState { BETTING, PLAYER_TURN, ROUND_END }
    
    // 결과 상태 열거형
    public enum RoundResult { 
        PLAYER_BLACKJACK, DEALER_BLACKJACK, BOTH_BLACKJACK, 
        PLAYER_BUST, DEALER_BUST, PLAYER_WIN, DEALER_WIN, PUSH 
    }

    // 색상 테마 및 설정
    private static final Color BG_TABLE   = new Color(20, 100, 50);
    private static final Color BG_DARK    = new Color(12, 65, 32);
    private static final Color GOLD       = new Color(212, 175, 55);
    private static final Color TEXT_WHITE = new Color(240, 235, 220);
    private static final Color BTN_HIT    = new Color(180, 40, 40);
    private static final Color BTN_STAND  = new Color(30, 80, 160);
    private static final Color BTN_DEAL   = new Color(180, 140, 20);
    private static final int INITIAL_CHIPS = 1000;

    // 게임 로직 데이터
    private Deck deck;
    private List<Card> playerHand = new ArrayList<>();
    private List<Card> dealerHand = new ArrayList<>();
    private int chips = INITIAL_CHIPS;
    private int currentBet = 0;
    private GameState state = GameState.BETTING;
    private RoundResult lastResult = null;
    private final User user;

    // UI 컴포넌트
    private JPanel dealerCardPanel, playerCardPanel;
    private JLabel dealerScoreLabel, playerScoreLabel, chipsLabel, betLabel, messageLabel;
    private JButton hitButton, standButton, dealButton;
    private JSpinner betSpinner;

    public BlackjackGame() {
        this(null);
    }

    public BlackjackGame(User user) {
        this.user = user;
        deck = new Deck();
        deck.shuffle();
        
        initFrame();
        initComponents();
        updateUI();
        setVisible(true);
        
    }

    // 점수 계산 공통 로직 (Ace 유연 처리 내장)
    private int calculateScore(List<Card> hand) {
        int score = 0;
        int aceCount = 0;
        for (Card card : hand) {
            score += card.getValue();
            if (card.getRank() == Card.Rank.ACE) aceCount++;
        }
        while (score > 21 && aceCount > 0) {
            score -= 10;
            aceCount--;
        }
        return score;
    }

    private boolean isBlackjack(List<Card> hand) {
        return hand.size() == 2 && calculateScore(hand) == 21;
    }

    private boolean isBust(List<Card> hand) {
        return calculateScore(hand) > 21;
    }

    // 프레임 및 배경 구성
    private void initFrame() {
        setTitle("♠ 블랙잭 (통합본) ♠");
        setResizable(false);
        setSize(780, 620);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, BG_DARK, getWidth(), getHeight(), BG_TABLE);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(180, 140, 20, 80));
                g2.setStroke(new BasicStroke(3f));
                g2.drawOval(30, 30, getWidth() - 60, getHeight() - 60);
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));
        setContentPane(mainPanel);
    }

    private void initComponents() {
        JPanel mainPanel = (JPanel) getContentPane();
        
        // 상단: 딜러 영역
        JPanel dealerPanel = new JPanel(new BorderLayout(0, 6)); dealerPanel.setOpaque(false);
        JLabel dTitle = makeLabel("딜 러", 13, GOLD, Font.BOLD); dTitle.setHorizontalAlignment(SwingConstants.CENTER);
        dealerPanel.add(dTitle, BorderLayout.NORTH);
        dealerCardPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0)); dealerCardPanel.setOpaque(false);
        dealerCardPanel.setPreferredSize(new Dimension(780, 140));
        dealerPanel.add(dealerCardPanel, BorderLayout.CENTER);
        dealerScoreLabel = makeScoreLabel("딜러: -");
        dealerPanel.add(dealerScoreLabel, BorderLayout.SOUTH);
        mainPanel.add(dealerPanel, BorderLayout.NORTH);

        // 중앙: 메시지 및 정보
        JPanel centerPanel = new JPanel(new BorderLayout()); centerPanel.setOpaque(false);
        messageLabel = makeLabel("베팅 후 Deal을 눌러 시작하세요", 18, GOLD, Font.BOLD);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        centerPanel.add(messageLabel, BorderLayout.CENTER);
        
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 4)); infoPanel.setOpaque(false);
        chipsLabel = makeLabel("칩: " + chips, 14, TEXT_WHITE, Font.PLAIN);
        betLabel = makeLabel("베팅: 0", 14, GOLD, Font.PLAIN);
        infoPanel.add(chipsLabel); infoPanel.add(betLabel);
        centerPanel.add(infoPanel, BorderLayout.SOUTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // 하단: 플레이어 영역
        JPanel playerPanel = new JPanel(new BorderLayout(0, 8)); playerPanel.setOpaque(false);
        playerScoreLabel = makeScoreLabel("플레이어: -");
        playerPanel.add(playerScoreLabel, BorderLayout.NORTH);
        playerCardPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0)); playerCardPanel.setOpaque(false);
        playerCardPanel.setPreferredSize(new Dimension(780, 140));
        playerPanel.add(playerCardPanel, BorderLayout.CENTER);
        
        // 제어용 하단 컨트롤 바
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 8)); controlPanel.setOpaque(false);
        betSpinner = new JSpinner(new SpinnerNumberModel(100, 10, INITIAL_CHIPS, 10));
        betSpinner.setPreferredSize(new Dimension(90, 36));
        betSpinner.setFont(new Font("SansSerif", Font.BOLD, 14));
        
        dealButton = makeButton("Deal", BTN_DEAL); dealButton.addActionListener(e -> onDeal());
        hitButton = makeButton("Hit", BTN_HIT); hitButton.addActionListener(e -> onHit());
        standButton = makeButton("Stand", BTN_STAND); standButton.addActionListener(e -> onStand());
        
        controlPanel.add(makeLabel("베팅:", 13, TEXT_WHITE, Font.PLAIN));
        controlPanel.add(betSpinner); controlPanel.add(dealButton);
        controlPanel.add(hitButton); controlPanel.add(standButton);
        playerPanel.add(controlPanel, BorderLayout.SOUTH);
        
        mainPanel.add(playerPanel, BorderLayout.SOUTH);
    }

    // 액션 핸들러들
    private void onDeal() {
        if (state == GameState.ROUND_END) {
            if (chips <= 0) { showGameOver(); return; }
            playerHand.clear(); dealerHand.clear();
            state = GameState.BETTING;
        }

        if (state == GameState.BETTING) {
            int bet = (int) betSpinner.getValue();
            if (bet > chips || bet <= 0) {
                messageLabel.setText("⚠ 칩이 부족하거나 올바르지 않은 베팅입니다.");
                return;
            }
            currentBet = bet;
            chips -= bet;
            
            // 첫 2장씩 분배
            playerHand.add(deck.drawCard()); dealerHand.add(deck.drawCard());
            playerHand.add(deck.drawCard()); dealerHand.add(deck.drawCard());
            
            state = GameState.PLAYER_TURN;
            
            // 블랙잭 선제 판정 체크
            if (isBlackjack(playerHand) || isBlackjack(dealerHand)) {
                processRoundEnd();
            }
        }
        updateUI();
    }

    private void onHit() {
        if (state != GameState.PLAYER_TURN) return;
        playerHand.add(deck.drawCard());
        if (isBust(playerHand)) {
            processRoundEnd();
        }
        updateUI();
    }

    private void onStand() {
        if (state != GameState.PLAYER_TURN) return;
        
        // 딜러 인공지능 수행 (17점 이상까지 계속 드로우)
        while (calculateScore(dealerHand) < 17) {
            dealerHand.add(deck.drawCard());
        }
        processRoundEnd();
        updateUI();
    }

    // 결과 정산 처리
    private void processRoundEnd() {
        state = GameState.ROUND_END;
        int pScore = calculateScore(playerHand);
        int dScore = calculateScore(dealerHand);

        boolean pBJ = isBlackjack(playerHand);
        boolean dBJ = isBlackjack(dealerHand);

        if (pBJ && dBJ) { lastResult = RoundResult.BOTH_BLACKJACK; chips += currentBet; }
        else if (pBJ)  { lastResult = RoundResult.PLAYER_BLACKJACK; chips += currentBet + (int)(currentBet * 1.5); }
        else if (dBJ)  { lastResult = RoundResult.DEALER_BLACKJACK; }
        else if (pScore > 21) { lastResult = RoundResult.PLAYER_BUST; }
        else if (dScore > 21) { lastResult = RoundResult.DEALER_BUST; chips += currentBet * 2; }
        else if (pScore > dScore) { lastResult = RoundResult.PLAYER_WIN; chips += currentBet * 2; }
        else if (pScore < dScore) { lastResult = RoundResult.DEALER_WIN; }
        else { lastResult = RoundResult.PUSH; chips += currentBet; }

        saveBlackjackRecord();
    }

    private void saveBlackjackRecord() {
        if (user == null || lastResult == null) {
            return;
        }

        switch (lastResult) {
            case PLAYER_BLACKJACK:
            case DEALER_BUST:
            case PLAYER_WIN:
                user.addBlackjackWin();
                break;
            case DEALER_BLACKJACK:
            case PLAYER_BUST:
            case DEALER_WIN:
                user.addBlackjackLose();
                break;
            case BOTH_BLACKJACK:
            case PUSH:
                user.addBlackjackDraw();
                break;
        }

        try {
            new UserManager().saveUser(user);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "기록 저장에 실패했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 화면 새로고침
    private void updateUI() {
        dealerCardPanel.removeAll();
        playerCardPanel.removeAll();

        boolean hideSecond = (state == GameState.PLAYER_TURN);

        // 딜러 카드 그리기
        for (int i = 0; i < dealerHand.size(); i++) {
            if (i == 1 && hideSecond) {
                dealerCardPanel.add(new CardComponent(null)); // 뒷면 뒷장
            } else {
                dealerCardPanel.add(new CardComponent(dealerHand.get(i)));
            }
        }

        // 플레이어 카드 그리기
        for (Card card : playerHand) {
            playerCardPanel.add(new CardComponent(card));
        }

        // 점수 텍스트 셋팅
        if (state == GameState.BETTING) {
            dealerScoreLabel.setText("딜러: -");
            playerScoreLabel.setText("플레이어: -");
            messageLabel.setText("베팅 후 Deal을 눌러 시작하세요");
            messageLabel.setForeground(GOLD);
        } else {
            playerScoreLabel.setText("플레이어: " + calculateScore(playerHand));
            if (hideSecond && !dealerHand.isEmpty()) {
                dealerScoreLabel.setText("딜러: " + dealerHand.get(0).getValue() + " + ?");
            } else {
                dealerScoreLabel.setText("딜러: " + calculateScore(dealerHand));
            }
        }

        // 정산 메시지 표시
        if (state == GameState.ROUND_END && lastResult != null) {
            switch (lastResult) {
                case PLAYER_BLACKJACK: messageLabel.setText("🎰 블랙잭! 1.5배 획득!"); messageLabel.setForeground(GOLD); break;
                case DEALER_BLACKJACK: messageLabel.setText("딜러 블랙잭... 패배"); messageLabel.setForeground(Color.RED); break;
                case BOTH_BLACKJACK: messageLabel.setText("둘 다 블랙잭 — 무승부"); messageLabel.setForeground(Color.CYAN); break;
                case PLAYER_BUST: messageLabel.setText("💥 버스트! 패배"); messageLabel.setForeground(Color.RED); break;
                case DEALER_BUST: messageLabel.setText("딜러 버스트! 승리 🎉"); messageLabel.setForeground(Color.GREEN); break;
                case PLAYER_WIN: messageLabel.setText("승리! 🎉"); messageLabel.setForeground(Color.GREEN); break;
                case DEALER_WIN: messageLabel.setText("패배..."); messageLabel.setForeground(Color.RED); break;
                case PUSH: messageLabel.setText("무승부 (Push)"); messageLabel.setForeground(Color.CYAN); break;
            }
            Timer t = new Timer(800, e -> { if(chips <= 0) showGameOver(); else messageLabel.setText(messageLabel.getText() + "  ▶ Deal로 계속"); });
            t.setRepeats(false); t.start();
        }

        chipsLabel.setText("칩: " + chips);
        betLabel.setText("베팅: " + (state == GameState.BETTING ? 0 : currentBet));

        // 버튼 제어 활성화
        hitButton.setEnabled(state == GameState.PLAYER_TURN);
        standButton.setEnabled(state == GameState.PLAYER_TURN);
        dealButton.setEnabled(state != GameState.PLAYER_TURN);
        betSpinner.setEnabled(state == GameState.BETTING);

        dealerCardPanel.revalidate(); dealerCardPanel.repaint();
        playerCardPanel.revalidate(); playerCardPanel.repaint();
    }

    private void showGameOver() {
        int choice = JOptionPane.showConfirmDialog(this, "칩이 모두 소진되었습니다.\n다시 시작하시겠습니까?", "게임 오버", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            chips = INITIAL_CHIPS;
            playerHand.clear(); dealerHand.clear();
            state = GameState.BETTING;
            ((SpinnerNumberModel) betSpinner.getModel()).setMaximum(INITIAL_CHIPS);
            updateUI();
        } else {
            System.exit(0);
        }
    }

    // 컴포넌트 생성을 돕는 헬퍼 메소드들
    private JLabel makeLabel(String text, int size, Color color, int style) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", style, size));
        label.setForeground(color);
        return label;
    }

    private JLabel makeScoreLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont());
                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                String t = getText();
                int x = (getWidth() - fm.stringWidth(t)) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(t, x, y);
                g2.dispose();
            }
        };
        label.setFont(new Font("SansSerif", Font.BOLD, 15));
        label.setForeground(TEXT_WHITE);
        label.setOpaque(false);
        label.setBorder(BorderFactory.createEmptyBorder(3, 14, 3, 14));
        return label;
    }

    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isEnabled() ? bg : bg.darker().darker());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(255, 255, 255, 60));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 15)); btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(100, 38)); btn.setContentAreaFilled(false);
        btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // 별도의 이미지 리소스 없이 그래픽을 그려주는 내부 커스텀 카드 컴포넌트 클래스
    private static class CardComponent extends JComponent {
        private final Card card;
        public CardComponent(Card card) {
            this.card = card;
            setPreferredSize(new Dimension(90, 130));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 카드 바탕 그리기
            g2.setColor(card == null ? new Color(150, 30, 30) : Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(Color.LIGHT_GRAY);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

            if (card != null) {
                // 앞면일 때 내부 내용 그리기
                g2.setColor(card.getSuit().getColor());
                g2.setFont(new Font("SansSerif", Font.BOLD, 18));
                // 좌측 상단 기호 표시
                g2.drawString(card.getRank().getSymbol(), 8, 22);
                g2.drawString(card.getSuit().getSymbol(), 8, 42);
                
                // 중앙 대형 문양 표시
                g2.setFont(new Font("SansSerif", Font.PLAIN, 40));
                FontMetrics fm = g2.getFontMetrics();
                int cx = (getWidth() - fm.stringWidth(card.getSuit().getSymbol())) / 2;
                int cy = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(card.getSuit().getSymbol(), cx, cy + 10);
            } else {
                // 뒷면일 때 격자 융단 모양 렌더링
                g2.setColor(new Color(220, 180, 80, 150));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(6, 6, getWidth() - 13, getHeight() - 13, 8, 8);
                g2.drawLine(6, 6, getWidth()-7, getHeight()-7);
                g2.drawLine(getWidth()-7, 6, 6, getHeight()-7);
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        System.setProperty("apple.awt.application.name", "블랙잭");
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new BlackjackGame();
        });
    }
}
