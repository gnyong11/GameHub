package game.minesweeper;

import game.Game;

import javax.swing.JOptionPane;

public class MinesweeperGame implements Game {
    @Override
    public void start() {
        JOptionPane.showMessageDialog(null, "지뢰찾기 게임 화면은 여기서 시작됩니다.");
    }
}
