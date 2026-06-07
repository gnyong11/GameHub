package game.omok;

import javax.swing.*;

import user.User;
import user.UserManager;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.concurrent.ExecutionException;

public class Omok extends JFrame {

    public Omok() {
        this(null, false);
    }

    public Omok(User user) {
        this(user, false);
    }

    public Omok(User user, boolean aiMode) {
        setTitle("오목 게임" + (aiMode ? " (vs AI)" : ""));
        setSize(650, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        add(new BoardPanel(user, aiMode));
        setVisible(true);
    }

    public static void main(String[] args) {
        new Omok();
    }
}

class BoardPanel extends JPanel {
    private final int SIZE = 15;
    private final int CELL = 40;
    private final int MARGIN = 40;

    private int[][] board = new int[SIZE][SIZE];
    private int currentPlayer = 1; // 1=흑돌(플레이어), 2=백돌(AI 또는 2P)
    private boolean gameOver = false;

    private final boolean aiMode;
    private final OmokAI ai;
    private final User user;
    private boolean aiThinking = false;

    private JButton resetButton = new JButton("다시 시작");

    public BoardPanel(User user, boolean aiMode) {
        this.user = user;
        this.aiMode = aiMode;
        this.ai = aiMode ? new OmokAI(3) : null;

        setLayout(null);
        setBackground(new Color(222, 184, 135));

        resetButton.setBounds(260, 625, 120, 35);
        add(resetButton);
        resetButton.addActionListener(e -> resetGame());

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (gameOver || aiThinking) return;
                if (aiMode && currentPlayer == 2) return; // AI 차례엔 클릭 무시

                int col = Math.round((float)(e.getX() - MARGIN) / CELL);
                int row = Math.round((float)(e.getY() - MARGIN) / CELL);

                if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) return;
                if (board[row][col] != 0) return;

                board[row][col] = currentPlayer;
                repaint();

                if (checkWin(row, col)) {
                    gameOver = true;
                    String winner = currentPlayer == 1 ? "흑돌" : "백돌";
                    JOptionPane.showMessageDialog(BoardPanel.this, winner + " 승리!");
                    if (aiMode && user != null) {
                        // 플레이어가 AI를 이긴 경우
                        user.addOmokWin();
                        saveRecord();
                    }
                } else {
                    currentPlayer = currentPlayer == 1 ? 2 : 1;
                    if (aiMode && currentPlayer == 2 && !gameOver) {
                        triggerAIMove();
                    }
                }
            }
        });
    }

    private void triggerAIMove() {
        aiThinking = true;
        repaint();

        new SwingWorker<int[], Void>() {
            @Override
            protected int[] doInBackground() throws Exception {
                int[] move = ai.think(board);
                Thread.sleep(1000);
                return move;
            }

            @Override
            protected void done() {
                try {
                    int[] move = get();
                    if (move != null && !gameOver) {
                        board[move[0]][move[1]] = 2;
                        if (checkWin(move[0], move[1])) {
                            gameOver = true;
                            repaint();
                            JOptionPane.showMessageDialog(BoardPanel.this, "AI 승리!");
                            if (user != null) {
                                user.addOmokLose();
                                saveRecord();
                            }
                        } else {
                            currentPlayer = 1;
                        }
                    }
                } catch (InterruptedException | ExecutionException ex) {
                    ex.printStackTrace();
                } finally {
                    aiThinking = false;
                    repaint();
                }
            }
        }.execute();
    }

    private void saveRecord() {
        if (user == null) return;
        try {
            new UserManager().saveUser(user);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "기록 저장에 실패했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
        }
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
            g.drawLine(MARGIN, MARGIN + i * CELL, MARGIN + (SIZE - 1) * CELL, MARGIN + i * CELL);
            g.drawLine(MARGIN + i * CELL, MARGIN, MARGIN + i * CELL, MARGIN + (SIZE - 1) * CELL);
        }
    }

    private void drawStones(Graphics g) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] == 0) continue;
                g.setColor(board[row][col] == 1 ? Color.BLACK : Color.WHITE);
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
        String turn;
        if (gameOver) {
            turn = "게임 종료";
        } else if (aiThinking) {
            turn = "AI 생각 중...";
        } else if (aiMode) {
            turn = currentPlayer == 1 ? "현재 차례: 흑돌 (나)" : "현재 차례: 백돌 (AI)";
        } else {
            turn = currentPlayer == 1 ? "현재 차례: 흑돌" : "현재 차례: 백돌";
        }
        g.drawString(turn, 40, 610);
    }

    private boolean checkWin(int row, int col) {
        int player = board[row][col];
        return countStones(row, col, 1, 0, player) >= 5 ||
               countStones(row, col, 0, 1, player) >= 5 ||
               countStones(row, col, 1, 1, player) >= 5 ||
               countStones(row, col, 1, -1, player) >= 5;
    }

    private int countStones(int row, int col, int dx, int dy, int player) {
        return 1
             + countOneDirection(row, col, dx, dy, player)
             + countOneDirection(row, col, -dx, -dy, player);
    }

    private int countOneDirection(int row, int col, int dx, int dy, int player) {
        int count = 0;
        int r = row + dy, c = col + dx;
        while (r >= 0 && r < SIZE && c >= 0 && c < SIZE && board[r][c] == player) {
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
        aiThinking = false;
        repaint();
    }
}
