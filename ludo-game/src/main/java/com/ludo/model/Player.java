package com.ludo.model;

import com.ludo.util.Constants;

/**
 * 玩家模型
 */
public class Player {

    public enum PlayerType {
        HUMAN,
        EASY_AI,
        HARD_AI
    }

    private final int colorIndex;
    private final String name;
    private final Piece[] pieces;
    private boolean finished;
    private PlayerType playerType;

    public Player(int colorIndex) {
        this(colorIndex, PlayerType.HUMAN);
    }

    public Player(int colorIndex, PlayerType playerType) {
        this.colorIndex = colorIndex;
        this.name = Constants.COLOR_NAMES[colorIndex];
        this.pieces = new Piece[4];
        for (int i = 0; i < 4; i++) {
            pieces[i] = new Piece(colorIndex, i);
        }
        this.finished = false;
        this.playerType = playerType;
    }

    public int getColorIndex() { return colorIndex; }
    public String getName() { return name; }
    public Piece[] getPieces() { return pieces; }
    public Piece getPiece(int index) { return pieces[index]; }
    public boolean isFinished() { return finished; }
    public PlayerType getPlayerType() { return playerType; }
    public void setPlayerType(PlayerType playerType) { this.playerType = playerType; }
    public boolean isAI() { return playerType != PlayerType.HUMAN; }
    public boolean isEasyAI() { return playerType == PlayerType.EASY_AI; }
    public boolean isHardAI() { return playerType == PlayerType.HARD_AI; }

    /**
     * 检查是否所有棋子都到达终点
     */
    public boolean checkFinished() {
        for (Piece p : pieces) {
            if (p.getState() != Piece.State.FINISHED) return false;
        }
        this.finished = true;
        return true;
    }

    /**
     * 是否有棋子在跑道上或终点通道中
     */
    public boolean hasMovablePiece() {
        for (Piece p : pieces) {
            if (p.getState() == Piece.State.ON_TRACK || p.getState() == Piece.State.IN_HOME) {
                return true;
            }
        }
        return false;
    }

    /**
     * 是否有棋子在基地中
     */
    public boolean hasPieceInBase() {
        for (Piece p : pieces) {
            if (p.getState() == Piece.State.IN_BASE) return true;
        }
        return false;
    }
}
