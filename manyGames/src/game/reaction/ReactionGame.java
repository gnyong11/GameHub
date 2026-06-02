package game.reaction;

import javax.swing.*;

import user.User;
import user.UserManager;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.Random;

public class ReactionGame extends JFrame {
    private final User user;
    private JButton targetButton;
    private JLabel instructionLabel;
    private JLabel resultLabel;
    private Timer gameTimer;
    private long startTime;
    private boolean isClickable = false;
    
    
    public ReactionGame() {
        this(null);
    }
    
    public ReactionGame(User user) {
        this.user = user;

        // UI 기본 설정
        setTitle("순발력 테스트 게임");
        setSize(1000, 700);
        setLocationRelativeTo(null); // 화면 중앙에 배치
        setLayout(new BorderLayout());
        setVisible(true);

        // 안내 메시지 레이블
        instructionLabel = new JLabel("시작 버튼을 누르고 초록색이 될 때까지 기다리세요!", SwingConstants.CENTER);
        instructionLabel.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        add(instructionLabel, BorderLayout.NORTH);

        // 중앙 반응 버튼
        targetButton = new JButton("게임 시작");
        targetButton.setFont(new Font("맑은 고딕", Font.BOLD, 24));
        targetButton.setBackground(Color.LIGHT_GRAY);
        add(targetButton, BorderLayout.CENTER);

        // 결과 출력 레이블
        resultLabel = new JLabel("결과가 여기에 표시됩니다.", SwingConstants.CENTER);
        resultLabel.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        add(resultLabel, BorderLayout.SOUTH);

        // 버튼 클릭 이벤트 리스너
        targetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!isClickable && targetButton.getText().equals("게임 시작")) {
                    // 게임 시작 로직
                    startGame();
                } else if (!isClickable && targetButton.getText().equals("기다리세요...")) {
                    // 너무 빨리 눌렀을 때 (부정출발)
                    gameTimer.stop();
                    targetButton.setText("실패!");
                    targetButton.setBackground(Color.RED);
                    resultLabel.setText("너무 빨랐습니다! 다시 시작하세요.");
                    resetToStart();
                } else if (isClickable) {
                    // 올바르게 타이밍 맞춰 눌렀을 때
                    long endTime = System.currentTimeMillis();
                    long reactionTime = endTime - startTime;
                    targetButton.setText("성공!");
                    targetButton.setBackground(Color.CYAN);
                    saveReactionRecord(reactionTime);
                    resultLabel.setText("반응 속도: " + reactionTime + " ms (밀리초)");
                    resetToStart();
                }
            }
        });
    }

    // 게임 시작 대기 상태로 전환
    private void startGame() {
        targetButton.setText("기다리세요...");
        targetButton.setBackground(Color.ORANGE);
        resultLabel.setText("집중하세요!");
        isClickable = false;

        // 2초 ~ 5초 사이의 랜덤한 시간 후에 초록색으로 변경
        int randomDelay = new Random().nextInt(3000) + 2000;

        gameTimer = new Timer(randomDelay, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 초록색으로 바뀌며 클릭 가능 상태가 됨
                targetButton.setText("지금 클릭!!!") ;
                targetButton.setBackground(Color.GREEN);
                startTime = System.currentTimeMillis(); // 시간 측정 시작
                isClickable = true;
                gameTimer.stop(); // 타이머는 한 번만 실행되도록 중지
            }
        });
        gameTimer.start();
    }

    // 게임이 끝난 후 다시 시작할 수 있도록 세팅
    private void resetToStart() {
        isClickable = false;
        // 사용자가 결과를 확인할 수 있도록 2초 뒤에 버튼을 초기 상태로 되돌림
        Timer resetTimer = new Timer(2000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                targetButton.setText("게임 시작");
                targetButton.setBackground(Color.LIGHT_GRAY);
                ((Timer)e.getSource()).stop();
            }
        });
        resetTimer.setRepeats(false);
        resetTimer.start();
    }

    private void saveReactionRecord(long reactionTime) {
        if (user == null) {
            return;
        }

        user.updateReactionBest(reactionTime);
        try {
            new UserManager().saveUser(user);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "기록 저장에 실패했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Swing UI 스레드 안전하게 실행
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new ReactionGame().setVisible(true);
            }
            
        });
    }
}
