package game.reaction;

import game.Game;

import javax.swing.JOptionPane;

public class ReactionGame implements Game {
    @Override
    public void start() {
        JOptionPane.showMessageDialog(null, "반응속도 테스트 화면은 여기서 시작됩니다.");
    }
}
