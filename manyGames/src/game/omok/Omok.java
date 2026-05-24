package game.omok;

import game.Game;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Omok implements Game {
	
	JFrame jf = new JFrame();
	
	@Override
    public void start() {
        JOptionPane.showMessageDialog(null,"오목 게임 화면은 여기서 시작됩니다.");
    }
	
    public Omok() {
        jf.setTitle("오목 게임");
        jf.setSize(650, 720);
        jf.setLocationRelativeTo(null);

        jf.add(new BoardPanel());

        jf.setVisible(true);
    }

    public static void main(String[] args) {
        new Omok();
    }
}

class BoardPanel extends JPanel {
    private final int SIZE = 15;        // 오목판 줄 개수
    private final int CELL = 40;        // 칸 간격
    private final int MARGIN = 40;      // 바깥 여백

    private int[][] board = new int[SIZE][SIZE];
    private int currentPlayer = 1;      // 1 = 흑돌, 2 = 백돌
    private boolean gameOver = false;

    private JButton resetButton = new JButton("다시 시작");

    public BoardPanel() {
        setLayout(null);
        setBackground(new Color(222, 184, 135));

        resetButton.setBounds(260, 625, 120, 35);
        add(resetButton);

        resetButton.addActionListener(e -> resetGame());

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (gameOver) return;

                int x = e.getX();
                int y = e.getY();

                int col = Math.round((float)(x - MARGIN) / CELL);
                int row = Math.round((float)(y - MARGIN) / CELL);

                if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
                    return;
                }

                if (board[row][col] != 0) {
                    return;
                }

                board[row][col] = currentPlayer;

                if (checkWin(row, col)) {
                    gameOver = true;
                    String winner = currentPlayer == 1 ? "흑돌" : "백돌";
                    JOptionPane.showMessageDialog(
                            BoardPanel.this,
                            winner + " 승리!"
                    );
                } else {
                    currentPlayer = currentPlayer == 1 ? 2 : 1;
                }

                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        drawBoard(g);
        drawStones(g);
        drawTurnText(g);
    }

    private void drawBoard(Graphics g) {
        g.setColor(Color.BLACK);

        for (int i = 0; i < SIZE; i++) {
            // 가로줄
            g.drawLine(
                    MARGIN,
                    MARGIN + i * CELL,
                    MARGIN + (SIZE - 1) * CELL,
                    MARGIN + i * CELL
            );

            // 세로줄
            g.drawLine(
                    MARGIN + i * CELL,
                    MARGIN,
                    MARGIN + i * CELL,
                    MARGIN + (SIZE - 1) * CELL
            );
        }
    }

    private void drawStones(Graphics g) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] == 0) continue;

                if (board[row][col] == 1) {
                    g.setColor(Color.BLACK);
                } else {
                    g.setColor(Color.WHITE);
                }

                int x = MARGIN + col * CELL - 15;
                int y = MARGIN + row * CELL - 15;

                g.fillOval(x, y, 30, 30);

                g.setColor(Color.BLACK);
                g.drawOval(x, y, 30, 30);
            }
        }
    }

    private void drawTurnText(Graphics g) {
        g.setColor(Color.BLACK);
        g.setFont(new Font("Malgun Gothic", Font.BOLD, 18));

        String turn = currentPlayer == 1 ? "현재 차례: 흑돌" : "현재 차례: 백돌";
        if (gameOver) {
            turn = "게임 종료";
        }

        g.drawString(turn, 40, 610);
    }

    private boolean checkWin(int row, int col) {
        int player = board[row][col];

        return countStones(row, col, 1, 0, player) >= 5 ||   // 가로
               countStones(row, col, 0, 1, player) >= 5 ||   // 세로
               countStones(row, col, 1, 1, player) >= 5 ||   // 대각선
               countStones(row, col, 1, -1, player) >= 5;    // 반대 대각선
    }

    private int countStones(int row, int col, int dx, int dy, int player) {
        int count = 1;

        count += countOneDirection(row, col, dx, dy, player);
        count += countOneDirection(row, col, -dx, -dy, player);

        return count;
    }

    private int countOneDirection(int row, int col, int dx, int dy, int player) {
        int count = 0;

        int r = row + dy;
        int c = col + dx;

        while (r >= 0 && r < SIZE && c >= 0 && c < SIZE) {
            if (board[r][c] != player) {
                break;
            }

            count++;
            r += dy;
            c += dx;
        }

        return count;
    }

    private void resetGame() {
        board = new int[SIZE][SIZE];
        currentPlayer = 1;
        gameOver = false;
        repaint();
    }
}