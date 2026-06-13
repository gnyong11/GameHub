package game.blackjack;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import user.User;
import user.UserManager;

/**
 * 블랙잭 게임 로직만 담당하는 클래스 (UI 없음)
 */
public class BlackjackGame {

    public enum GameState { BETTING, PLAYER_TURN, ROUND_END }

    public enum RoundResult {
        PLAYER_BLACKJACK, DEALER_BLACKJACK, BOTH_BLACKJACK,
        PLAYER_BUST, DEALER_BUST, PLAYER_WIN, DEALER_WIN, PUSH
    }

    private static final int INITIAL_CHIPS = 1000;

    private Deck deck;
    private List<Card> playerHand = new ArrayList<>();
    private List<Card> dealerHand = new ArrayList<>();
    private int chips = INITIAL_CHIPS;
    private int currentBet = 0;
    private GameState state = GameState.BETTING;
    private RoundResult lastResult = null;
    private final User user;

    public BlackjackGame() {
        this(null);
    }

    public BlackjackGame(User user) {
        this.user = user;
        deck = new Deck();
        deck.shuffle();
    }

    // ── 상태 조회 ───────────────────────────────────────────

    public GameState getState() { return state; }
    public RoundResult getLastResult() { return lastResult; }
    public List<Card> getPlayerHand() { return playerHand; }
    public List<Card> getDealerHand() { return dealerHand; }
    public int getChips() { return chips; }
    public int getCurrentBet() { return currentBet; }
    public boolean isGameOver() { return chips <= 0; }

    // ── 라운드 진행 ─────────────────────────────────────────

    public void nextRound() {
        playerHand.clear();
        dealerHand.clear();
        lastResult = null;
        state = GameState.BETTING;
    }

    public boolean placeBet(int bet) {
        if (bet <= 0 || bet > chips) return false;
        currentBet = bet;
        chips -= bet;
        return true;
    }

    public void dealInitialCards() {
        playerHand.add(deck.drawCard()); dealerHand.add(deck.drawCard());
        playerHand.add(deck.drawCard()); dealerHand.add(deck.drawCard());

        state = GameState.PLAYER_TURN;

        if (isBlackjack(playerHand) || isBlackjack(dealerHand)) {
            processRoundEnd();
        }
    }

    public void hit() {
        playerHand.add(deck.drawCard());
        if (isBust(playerHand)) {
            processRoundEnd();
        }
    }

    public void stand() {
        while (calculateScore(dealerHand) < 17) {
            dealerHand.add(deck.drawCard());
        }
        processRoundEnd();
    }

    // ── 점수 계산 ────────────────────────────────────────────

    public int calculateScore(List<Card> hand) {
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

    public boolean isBlackjack(List<Card> hand) {
        return hand.size() == 2 && calculateScore(hand) == 21;
    }

    public boolean isBust(List<Card> hand) {
        return calculateScore(hand) > 21;
    }

    // ── 결과 정산 ────────────────────────────────────────────

    private void processRoundEnd() {
        state = GameState.ROUND_END;
        int pScore = calculateScore(playerHand);
        int dScore = calculateScore(dealerHand);
        boolean pBJ = isBlackjack(playerHand);
        boolean dBJ = isBlackjack(dealerHand);

        if (pBJ && dBJ)          { lastResult = RoundResult.BOTH_BLACKJACK;   chips += currentBet; }
        else if (pBJ)            { lastResult = RoundResult.PLAYER_BLACKJACK;  chips += currentBet + (int)(currentBet * 1.5); }
        else if (dBJ)            { lastResult = RoundResult.DEALER_BLACKJACK; }
        else if (pScore > 21)    { lastResult = RoundResult.PLAYER_BUST; }
        else if (dScore > 21)    { lastResult = RoundResult.DEALER_BUST;       chips += currentBet * 2; }
        else if (pScore > dScore){ lastResult = RoundResult.PLAYER_WIN;        chips += currentBet * 2; }
        else if (pScore < dScore){ lastResult = RoundResult.DEALER_WIN; }
        else                     { lastResult = RoundResult.PUSH;              chips += currentBet; }

        saveBlackjackRecord();
    }

    private void saveBlackjackRecord() {
        if (user == null || lastResult == null) return;

        switch (lastResult) {
            case PLAYER_BLACKJACK: case DEALER_BUST: case PLAYER_WIN:
                user.addBlackjackWin(); break;
            case DEALER_BLACKJACK: case PLAYER_BUST: case DEALER_WIN:
                user.addBlackjackLose(); break;
            case BOTH_BLACKJACK: case PUSH:
                user.addBlackjackDraw(); break;
        }

        try {
            new UserManager().saveUser(user);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
