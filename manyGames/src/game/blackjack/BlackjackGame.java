package game.blackjack;

import game.Game;

import javax.swing.JOptionPane;

public class BlackjackGame implements Game {
    @Override
    public void start() {
        Deck deck = new Deck();
        Card firstCard = deck.draw();
        JOptionPane.showMessageDialog(null, "블랙잭 게임 화면은 여기서 시작됩니다.\n첫 카드: " + firstCard);
    }
}
