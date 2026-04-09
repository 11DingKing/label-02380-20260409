package com.ludo.ai;

import com.ludo.model.Piece;
import com.ludo.model.Player;
import com.ludo.util.Constants;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 困难AI策略：优先级策略
 * 
 * 优先级顺序：
 * 1. 先看能不能吃对方棋子（如果能吃多个选离对方终点最近的那个）
 * 2. 再看能不能起飞新棋子（掷到6时优先起飞）
 * 3. 然后优先走离终点最近的
 * 4. 如果掷到6要优先起飞而不是移动
 * 5. 如果所有棋子都在安全区就走最靠前的
 */
public class HardAIStrategy implements AIStrategy {

    @Override
    public Piece selectPiece(List<Piece> movablePieces, Player currentPlayer, Player[] allPlayers, int diceValue) {
        if (movablePieces.isEmpty()) {
            return null;
        }

        int playerColor = currentPlayer.getColorIndex();

        // 优先级1：检查是否能吃对方棋子
        List<Piece> canKickPieces = findCanKickPieces(movablePieces, currentPlayer, allPlayers, diceValue);
        if (!canKickPieces.isEmpty()) {
            // 选择能吃离对方终点最近的棋子
            return selectBestKickPiece(canKickPieces, currentPlayer, allPlayers, diceValue);
        }

        // 优先级2：掷到6时优先起飞新棋子
        if (diceValue == 6) {
            List<Piece> inBasePieces = new ArrayList<>();
            for (Piece p : movablePieces) {
                if (p.getState() == Piece.State.IN_BASE) {
                    inBasePieces.add(p);
                }
            }
            if (!inBasePieces.isEmpty()) {
                return inBasePieces.get(0);
            }
        }

        // 优先级3：优先走离终点最近的（在跑道上或终点通道中的棋子）
        List<Piece> onTrackOrHomePieces = new ArrayList<>();
        for (Piece p : movablePieces) {
            if (p.getState() == Piece.State.ON_TRACK || p.getState() == Piece.State.IN_HOME) {
                onTrackOrHomePieces.add(p);
            }
        }
        
        if (!onTrackOrHomePieces.isEmpty()) {
            // 按离终点的距离排序，选择最近的
            onTrackOrHomePieces.sort(Comparator.comparingInt(this::getDistanceToFinish).reversed());
            return onTrackOrHomePieces.get(0);
        }

        // 优先级4：所有棋子都在安全区（基地），选择任意一个（此时应该只有掷到6才会有可移动棋子）
        return movablePieces.get(0);
    }

    /**
     * 计算棋子离终点的距离（步数越大表示越近）
     */
    private int getDistanceToFinish(Piece piece) {
        if (piece.getState() == Piece.State.FINISHED) {
            return Integer.MAX_VALUE;
        }
        if (piece.getState() == Piece.State.IN_BASE) {
            return -1;
        }
        return piece.getStepsFromStart();
    }

    /**
     * 找出能吃对方棋子的棋子
     */
    private List<Piece> findCanKickPieces(List<Piece> movablePieces, Player currentPlayer, Player[] allPlayers, int diceValue) {
        List<Piece> result = new ArrayList<>();
        int playerColor = currentPlayer.getColorIndex();

        for (Piece piece : movablePieces) {
            if (canKickAfterMove(piece, allPlayers, diceValue, playerColor)) {
                result.add(piece);
            }
        }
        return result;
    }

    /**
     * 检查移动某个棋子后是否能吃到对方棋子
     */
    private boolean canKickAfterMove(Piece piece, Player[] allPlayers, int diceValue, int playerColor) {
        if (piece.getState() == Piece.State.IN_BASE) {
            // 起飞时检查起飞点是否有对方棋子
            int launchPos = Constants.LAUNCH_INDEX[playerColor];
            return hasEnemyPieceAtPosition(allPlayers, playerColor, launchPos);
        }

        if (piece.getState() == Piece.State.ON_TRACK) {
            int stepsFromStart = piece.getStepsFromStart();
            int newSteps = stepsFromStart + diceValue;

            if (newSteps >= Constants.TRACK_LENGTH) {
                // 进入终点通道，不会吃到对方
                return false;
            }

            int startOffset = Constants.START_OFFSETS[playerColor];
            int newAbsPos = (startOffset + newSteps) % Constants.TRACK_LENGTH;

            // 检查跳跃格
            boolean jumped = false;
            for (int jumpIdx : Constants.JUMP_INDICES[playerColor]) {
                if (newAbsPos == jumpIdx) {
                    int jumpSteps = newSteps + 4;
                    if (jumpSteps < Constants.TRACK_LENGTH) {
                        newAbsPos = (startOffset + jumpSteps) % Constants.TRACK_LENGTH;
                        jumped = true;
                    }
                    break;
                }
            }

            return hasEnemyPieceAtPosition(allPlayers, playerColor, newAbsPos);
        }

        // IN_HOME 状态不会吃到对方
        return false;
    }

    /**
     * 检查某个位置是否有对方棋子
     */
    private boolean hasEnemyPieceAtPosition(Player[] allPlayers, int playerColor, int trackPos) {
        for (Player player : allPlayers) {
            if (player == null || player.getColorIndex() == playerColor) continue;
            for (Piece p : player.getPieces()) {
                if (p.getState() == Piece.State.ON_TRACK && p.getTrackPosition() == trackPos) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 从能吃子的棋子中选择最优的（选择能吃离对方终点最近的棋子）
     */
    private Piece selectBestKickPiece(List<Piece> canKickPieces, Player currentPlayer, Player[] allPlayers, int diceValue) {
        int playerColor = currentPlayer.getColorIndex();
        Piece bestPiece = null;
        int bestTargetDistance = -1;

        for (Piece piece : canKickPieces) {
            Piece target = findTargetPiece(piece, allPlayers, diceValue, playerColor);
            if (target != null) {
                int targetDistance = getDistanceToFinish(target);
                if (targetDistance > bestTargetDistance) {
                    bestTargetDistance = targetDistance;
                    bestPiece = piece;
                }
            }
        }

        return bestPiece != null ? bestPiece : canKickPieces.get(0);
    }

    /**
     * 找到移动某个棋子后会吃到的对方棋子
     */
    private Piece findTargetPiece(Piece piece, Player[] allPlayers, int diceValue, int playerColor) {
        int targetPos;

        if (piece.getState() == Piece.State.IN_BASE) {
            targetPos = Constants.LAUNCH_INDEX[playerColor];
        } else if (piece.getState() == Piece.State.ON_TRACK) {
            int stepsFromStart = piece.getStepsFromStart();
            int newSteps = stepsFromStart + diceValue;
            int startOffset = Constants.START_OFFSETS[playerColor];
            targetPos = (startOffset + newSteps) % Constants.TRACK_LENGTH;

            // 检查跳跃格
            for (int jumpIdx : Constants.JUMP_INDICES[playerColor]) {
                if (targetPos == jumpIdx) {
                    int jumpSteps = newSteps + 4;
                    if (jumpSteps < Constants.TRACK_LENGTH) {
                        targetPos = (startOffset + jumpSteps) % Constants.TRACK_LENGTH;
                    }
                    break;
                }
            }
        } else {
            return null;
        }

        for (Player player : allPlayers) {
            if (player == null || player.getColorIndex() == playerColor) continue;
            for (Piece p : player.getPieces()) {
                if (p.getState() == Piece.State.ON_TRACK && p.getTrackPosition() == targetPos) {
                    return p;
                }
            }
        }
        return null;
    }
}
