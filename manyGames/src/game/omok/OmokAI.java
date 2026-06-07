package game.omok;

import java.util.ArrayList;
import java.util.List;

public class OmokAI {

    private static final int WIN_SCORE = 100_000_000;
    private final int depth;

    public OmokAI(int depth) {
        this.depth = depth;
    }

    // AI는 백돌(2). [row, col] 반환
    public int[] think(int[][] board) {
        // 바로 이기는 수가 있으면 즉시 반환
        int[] winning = searchWinningMove(board);
        if (winning != null) return winning;

        Object[] result = minimaxSearch(depth, board, true, -1.0, WIN_SCORE);
        if (result[1] == null) return null;
        return new int[]{(Integer) result[1], (Integer) result[2]};
    }

    // AI가 다음 한 수로 이길 수 있는지 먼저 탐색
    private int[] searchWinningMove(int[][] board) {
        for (int[] move : generateMoves(board)) {
            int[][] copy = copyBoard(board);
            copy[move[0]][move[1]] = 2;
            if (getScore(copy, false, false) >= WIN_SCORE) {
                return move;
            }
        }
        return null;
    }

    // Minimax + 알파베타 가지치기. 반환: [score, row, col]
    private Object[] minimaxSearch(int depth, int[][] board, boolean isMax, double alpha, double beta) {
        if (depth == 0) {
            return new Object[]{evaluateBoard(board, !isMax), null, null};
        }

        List<int[]> moves = generateMoves(board);
        if (moves.isEmpty()) {
            return new Object[]{evaluateBoard(board, !isMax), null, null};
        }

        Object[] bestMove = new Object[3];

        if (isMax) {
            // AI(백돌) 차례 - 점수 최대화
            bestMove[0] = -1.0;
            for (int[] move : moves) {
                int[][] copy = copyBoard(board);
                copy[move[0]][move[1]] = 2; // AI = 백돌(2)
                Object[] temp = minimaxSearch(depth - 1, copy, false, alpha, beta);

                if ((Double) temp[0] > alpha) alpha = (Double) temp[0];
                if ((Double) temp[0] >= beta) return temp; // 베타 컷오프
                if ((Double) temp[0] > (Double) bestMove[0]) {
                    bestMove[0] = temp[0];
                    bestMove[1] = move[0];
                    bestMove[2] = move[1];
                }
            }
        } else {
            // 플레이어(흑돌) 차례 - 점수 최소화
            bestMove[0] = (double) WIN_SCORE * 2;
            bestMove[1] = moves.get(0)[0];
            bestMove[2] = moves.get(0)[1];
            for (int[] move : moves) {
                int[][] copy = copyBoard(board);
                copy[move[0]][move[1]] = 1; // 플레이어 = 흑돌(1)
                Object[] temp = minimaxSearch(depth - 1, copy, true, alpha, beta);

                if ((Double) temp[0] < beta) beta = (Double) temp[0];
                if ((Double) temp[0] <= alpha) return temp; // 알파 컷오프
                if ((Double) temp[0] < (Double) bestMove[0]) {
                    bestMove[0] = temp[0];
                    bestMove[1] = move[0];
                    bestMove[2] = move[1];
                }
            }
        }
        return bestMove;
    }

    // 보드 평가: 백돌 점수 / 흑돌 점수 비율 (높을수록 AI에 유리)
    private double evaluateBoard(int[][] board, boolean blacksTurn) {
        double blackScore = getScore(board, true, blacksTurn);
        double whiteScore = getScore(board, false, blacksTurn);
        if (blackScore == 0) blackScore = 1.0;
        return whiteScore / blackScore;
    }

    // forBlack=true: 흑돌(1) 기준 점수, false: 백돌(2) 기준 점수
    private static int getScore(int[][] board, boolean forBlack, boolean blacksTurn) {
        return evaluateHorizontal(board, forBlack, blacksTurn)
             + evaluateVertical(board, forBlack, blacksTurn)
             + evaluateDiagonal(board, forBlack, blacksTurn);
    }

    private static int evaluateHorizontal(int[][] board, boolean forBlack, boolean blacksTurn) {
        int size = board.length;
        int stoneVal = forBlack ? 1 : 2;
        int score = 0, consecutive = 0, blocks = 2;

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] == stoneVal) {
                    consecutive++;
                } else if (board[i][j] == 0) {
                    if (consecutive > 0) {
                        blocks--;
                        score += getConsecutiveSetScore(consecutive, blocks, forBlack == blacksTurn);
                        consecutive = 0;
                        blocks = 1;
                    } else {
                        blocks = 1;
                    }
                } else if (consecutive > 0) {
                    score += getConsecutiveSetScore(consecutive, blocks, forBlack == blacksTurn);
                    consecutive = 0;
                    blocks = 2;
                } else {
                    blocks = 2;
                }
            }
            if (consecutive > 0)
                score += getConsecutiveSetScore(consecutive, blocks, forBlack == blacksTurn);
            consecutive = 0;
            blocks = 2;
        }
        return score;
    }

    private static int evaluateVertical(int[][] board, boolean forBlack, boolean blacksTurn) {
        int size = board.length;
        int stoneVal = forBlack ? 1 : 2;
        int score = 0, consecutive = 0, blocks = 2;

        for (int j = 0; j < size; j++) {
            for (int i = 0; i < size; i++) {
                if (board[i][j] == stoneVal) {
                    consecutive++;
                } else if (board[i][j] == 0) {
                    if (consecutive > 0) {
                        blocks--;
                        score += getConsecutiveSetScore(consecutive, blocks, forBlack == blacksTurn);
                        consecutive = 0;
                        blocks = 1;
                    } else {
                        blocks = 1;
                    }
                } else if (consecutive > 0) {
                    score += getConsecutiveSetScore(consecutive, blocks, forBlack == blacksTurn);
                    consecutive = 0;
                    blocks = 2;
                } else {
                    blocks = 2;
                }
            }
            if (consecutive > 0)
                score += getConsecutiveSetScore(consecutive, blocks, forBlack == blacksTurn);
            consecutive = 0;
            blocks = 2;
        }
        return score;
    }

    private static int evaluateDiagonal(int[][] board, boolean forBlack, boolean blacksTurn) {
        int size = board.length;
        int stoneVal = forBlack ? 1 : 2;
        int score = 0, consecutive = 0, blocks = 2;

        // 좌하→우상 대각선
        for (int k = 0; k <= 2 * (size - 1); k++) {
            int iStart = Math.max(0, k - size + 1);
            int iEnd = Math.min(size - 1, k);
            for (int i = iStart; i <= iEnd; i++) {
                int j = k - i;
                if (board[i][j] == stoneVal) {
                    consecutive++;
                } else if (board[i][j] == 0) {
                    if (consecutive > 0) {
                        blocks--;
                        score += getConsecutiveSetScore(consecutive, blocks, forBlack == blacksTurn);
                        consecutive = 0;
                        blocks = 1;
                    } else {
                        blocks = 1;
                    }
                } else if (consecutive > 0) {
                    score += getConsecutiveSetScore(consecutive, blocks, forBlack == blacksTurn);
                    consecutive = 0;
                    blocks = 2;
                } else {
                    blocks = 2;
                }
            }
            if (consecutive > 0)
                score += getConsecutiveSetScore(consecutive, blocks, forBlack == blacksTurn);
            consecutive = 0;
            blocks = 2;
        }

        // 좌상→우하 대각선
        for (int k = 1 - size; k < size; k++) {
            int iStart = Math.max(0, k);
            int iEnd = Math.min(size + k - 1, size - 1);
            for (int i = iStart; i <= iEnd; i++) {
                int j = i - k;
                if (board[i][j] == stoneVal) {
                    consecutive++;
                } else if (board[i][j] == 0) {
                    if (consecutive > 0) {
                        blocks--;
                        score += getConsecutiveSetScore(consecutive, blocks, forBlack == blacksTurn);
                        consecutive = 0;
                        blocks = 1;
                    } else {
                        blocks = 1;
                    }
                } else if (consecutive > 0) {
                    score += getConsecutiveSetScore(consecutive, blocks, forBlack == blacksTurn);
                    consecutive = 0;
                    blocks = 2;
                } else {
                    blocks = 2;
                }
            }
            if (consecutive > 0)
                score += getConsecutiveSetScore(consecutive, blocks, forBlack == blacksTurn);
            consecutive = 0;
            blocks = 2;
        }
        return score;
    }

    // 연속된 돌 패턴에 점수 부여
    private static int getConsecutiveSetScore(int count, int blocks, boolean currentTurn) {
        final int winGuarantee = 1_000_000;
        if (blocks == 2 && count < 5) return 0;
        switch (count) {
            case 5: return WIN_SCORE;
            case 4:
                if (currentTurn) return winGuarantee;
                return blocks == 0 ? winGuarantee / 4 : 200;
            case 3:
                if (blocks == 0) return currentTurn ? 50_000 : 200;
                return currentTurn ? 10 : 5;
            case 2:
                if (blocks == 0) return currentTurn ? 7 : 5;
                return 3;
            case 1: return 1;
        }
        return WIN_SCORE * 2;
    }

    // 기존 돌 주변 8방향 인접 칸만 후보로 생성 (탐색 공간 축소)
    private List<int[]> generateMoves(int[][] board) {
        int size = board.length;
        List<int[]> moves = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] != 0) continue;
                if (hasAdjacentStone(board, i, j, size))
                    moves.add(new int[]{i, j});
            }
        }
        if (moves.isEmpty()) moves.add(new int[]{size / 2, size / 2});
        return moves;
    }

    private boolean hasAdjacentStone(int[][] board, int row, int col, int size) {
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int r = row + dr, c = col + dc;
                if (r >= 0 && r < size && c >= 0 && c < size && board[r][c] != 0)
                    return true;
            }
        }
        return false;
    }

    private int[][] copyBoard(int[][] board) {
        int[][] copy = new int[board.length][board.length];
        for (int i = 0; i < board.length; i++) copy[i] = board[i].clone();
        return copy;
    }
}
