package game.blackjack;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import user.User;

/**
 * 블랙잭 게임의 화면(Swing UI)을 담당하는 클래스
 * 게임 로직은 BlackjackGame에 위임
 */
public class BlackjackUI extends JFrame implements ActionListener {

    private BlackjackGame game;

    // 카드를 보여줄 패널
    private JPanel dealerCardPanel;
    private JPanel playerCardPanel;

    // 점수, 칩, 베팅, 메시지 표시용 레이블
    private JLabel dealerScoreLabel;
    private JLabel playerScoreLabel;
    private JLabel chipsLabel;
    private JLabel messageLabel;

    // 베팅 입력 필드
    private JTextField betField;

    // 버튼
    private JButton dealButton;
    private JButton hitButton;
    private JButton standButton;

    public BlackjackUI() {
        this(null);
    }

    public BlackjackUI(User user) {
        game = new BlackjackGame(user);

        setTitle("블랙잭");
        setSize(700, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(buildDealerPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildPlayerPanel(), BorderLayout.SOUTH);

        updateUI();
        setVisible(true);
    }

    // ── 딜러 영역 ───────────────────────────────────────────

    private JPanel buildDealerPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());

        JLabel title = new JLabel("딜러", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        wrapper.add(title, BorderLayout.NORTH);

        dealerCardPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrapper.add(dealerCardPanel, BorderLayout.CENTER);

        dealerScoreLabel = new JLabel("딜러 점수: -", JLabel.CENTER);
        wrapper.add(dealerScoreLabel, BorderLayout.SOUTH);

        return wrapper;
    }

    // ── 중앙 영역 (메시지, 칩, 베팅, 버튼) ────────────────

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout());

        messageLabel = new JLabel("베팅 금액을 입력하고 Deal을 누르세요.", JLabel.CENTER);
        messageLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        center.add(messageLabel, BorderLayout.CENTER);

        JPanel infoPanel = new JPanel(new FlowLayout());

        chipsLabel = new JLabel("보유 칩: " + game.getChips());
        infoPanel.add(chipsLabel);

        infoPanel.add(new JLabel("베팅 금액:"));
        betField = new JTextField("100", 5);
        infoPanel.add(betField);

        center.add(infoPanel, BorderLayout.SOUTH);

        return center;
    }

    // ── 플레이어 영역 ─────────────────────────────────────

    private JPanel buildPlayerPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());

        playerScoreLabel = new JLabel("플레이어 점수: -", JLabel.CENTER);
        wrapper.add(playerScoreLabel, BorderLayout.NORTH);

        playerCardPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrapper.add(playerCardPanel, BorderLayout.CENTER);

        wrapper.add(buildButtonPanel(), BorderLayout.SOUTH);

        return wrapper;
    }

    private JPanel buildButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout());

        dealButton  = new JButton("Deal");
        hitButton   = new JButton("Hit");
        standButton = new JButton("Stand");

        dealButton.addActionListener(this);
        hitButton.addActionListener(this);
        standButton.addActionListener(this);

        buttonPanel.add(dealButton);
        buttonPanel.add(hitButton);
        buttonPanel.add(standButton);

        return buttonPanel;
    }

    // ── 버튼 이벤트 처리 ───────────────────────────────────

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == dealButton)  handleDeal();
        if (e.getSource() == hitButton)   handleHit();
        if (e.getSource() == standButton) handleStand();
    }

    /**
     * Deal 버튼 처리: 새 라운드 시작
     */
    private void handleDeal() {
        if (game.getState() == BlackjackGame.GameState.ROUND_END) {
            if (game.isGameOver()) {
                JOptionPane.showMessageDialog(this, "칩을 모두 잃었습니다. 게임을 종료합니다.");
                System.exit(0);
            }
            game.nextRound();
        }

        if (game.getState() == BlackjackGame.GameState.BETTING) {
            int bet;
            try {
                bet = Integer.parseInt(betField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "숫자를 정확히 입력하세요.");
                return;
            }

            boolean ok = game.placeBet(bet);
            if (!ok) {
                JOptionPane.showMessageDialog(this, "베팅 금액이 올바르지 않거나 칩이 부족합니다.");
                return;
            }

            game.dealInitialCards();
        }

        updateUI();

        if (game.getState() == BlackjackGame.GameState.ROUND_END) {
            showResult();
        }
    }

    /**
     * Hit 버튼 처리: 카드 한 장 추가
     */
    private void handleHit() {
        if (game.getState() != BlackjackGame.GameState.PLAYER_TURN) return;

        game.hit();
        updateUI();

        if (game.getState() == BlackjackGame.GameState.ROUND_END) {
            showResult();
        }
    }

    /**
     * Stand 버튼 처리: 딜러 턴 진행 후 결과 판정
     */
    private void handleStand() {
        if (game.getState() != BlackjackGame.GameState.PLAYER_TURN) return;

        game.stand();
        updateUI();
        showResult();
    }

    // ── 화면 갱신 ──────────────────────────────────────────

    /**
     * 현재 게임 상태에 맞추어 화면을 다시 그린다.
     */
    private void updateUI() {
        BlackjackGame.GameState state = game.getState();

        showDealerCards(state);
        showPlayerCards(game.getPlayerHand());

        if (state == BlackjackGame.GameState.BETTING) {
            dealerScoreLabel.setText("딜러 점수: -");
            playerScoreLabel.setText("플레이어 점수: -");
            messageLabel.setText("베팅 금액을 입력하고 Deal을 누르세요.");
        } else {
            playerScoreLabel.setText("플레이어 점수: " + game.calculateScore(game.getPlayerHand()));
        }

        chipsLabel.setText("보유 칩: " + game.getChips());

        boolean playerTurn = (state == BlackjackGame.GameState.PLAYER_TURN);
        boolean canBet     = (state == BlackjackGame.GameState.BETTING
                           || state == BlackjackGame.GameState.ROUND_END);

        hitButton.setEnabled(playerTurn);
        standButton.setEnabled(playerTurn);
        dealButton.setEnabled(canBet);
        betField.setEnabled(canBet);
    }

    /**
     * 딜러 카드를 화면에 표시한다.
     * 플레이어 턴 동안에는 두 번째 카드를 가린다.
     */
    private void showDealerCards(BlackjackGame.GameState state) {
        dealerCardPanel.removeAll();

        List<Card> hand = game.getDealerHand();
        boolean hideSecond = (state == BlackjackGame.GameState.PLAYER_TURN);

        for (int i = 0; i < hand.size(); i++) {
            if (i == 1 && hideSecond) {
                dealerCardPanel.add(new CardComponent(null));
            } else {
                dealerCardPanel.add(new CardComponent(hand.get(i)));
            }
        }

        if (!hand.isEmpty()) {
            if (hideSecond) {
                dealerScoreLabel.setText("딜러 점수: " + hand.get(0).getValue() + " + ?");
            } else {
                dealerScoreLabel.setText("딜러 점수: " + game.calculateScore(hand));
            }
        }

        dealerCardPanel.revalidate();
        dealerCardPanel.repaint();
    }

    /**
     * 플레이어 카드를 화면에 표시한다.
     */
    private void showPlayerCards(List<Card> hand) {
        playerCardPanel.removeAll();

        for (Card card : hand) {
            playerCardPanel.add(new CardComponent(card));
        }

        playerCardPanel.revalidate();
        playerCardPanel.repaint();
    }

    /**
     * 라운드 결과를 대화 상자로 표시한다.
     */
    private void showResult() {
        BlackjackGame.RoundResult result = game.getLastResult();
        if (result == null) return;

        String message;
        switch (result) {
            case PLAYER_BLACKJACK: message = "블랙잭! 1.5배를 획득했습니다."; break;
            case DEALER_BLACKJACK: message = "딜러가 블랙잭입니다. 패배했습니다."; break;
            case BOTH_BLACKJACK:   message = "둘 다 블랙잭입니다. 무승부입니다."; break;
            case PLAYER_BUST:      message = "버스트! 패배했습니다."; break;
            case DEALER_BUST:      message = "딜러가 버스트되었습니다. 승리했습니다!"; break;
            case PLAYER_WIN:       message = "승리했습니다!"; break;
            case DEALER_WIN:       message = "패배했습니다."; break;
            case PUSH:             message = "무승부입니다."; break;
            default:               message = "";
        }

        JOptionPane.showMessageDialog(this, message);
        updateUI();
    }

    // ── 카드 컴포넌트 ──────────────────────────────────────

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

            g2.setColor(card == null ? new Color(150, 30, 30) : Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(Color.LIGHT_GRAY);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

            if (card != null) {
                g2.setColor(card.getSuit().getColor());
                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                g2.drawString(card.getRank().getSymbol(), 6, 20);
                g2.drawString(card.getSuit().getSymbol(), 6, 38);

                g2.setFont(new Font("SansSerif", Font.PLAIN, 40));
                FontMetrics fm = g2.getFontMetrics();
                int cx = (getWidth() - fm.stringWidth(card.getSuit().getSymbol())) / 2;
                int cy = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(card.getSuit().getSymbol(), cx, cy);
            } else {
                g2.setColor(new Color(220, 180, 80, 150));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(6, 6, getWidth() - 13, getHeight() - 13, 8, 8);
                g2.drawLine(6, 6, getWidth() - 7, getHeight() - 7);
                g2.drawLine(getWidth() - 7, 6, 6, getHeight() - 7);
            }
            g2.dispose();
        }
    }

    // ── 진입점 ─────────────────────────────────────────────

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BlackjackUI());
    }
}
