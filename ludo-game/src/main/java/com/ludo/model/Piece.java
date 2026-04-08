package com.ludo.model;

/**
 * 棋子模型
 */
public class Piece {

    public enum State {
        IN_BASE,      // 在基地
        ON_TRACK,     // 在公共跑道上
        IN_HOME,      // 在终点通道中
        FINISHED      // 已到达终点
    }

    private final int colorIndex;   // 所属颜色 0-3
    private final int pieceIndex;   // 棋子编号 0-3
    private State state;
    private int trackPosition;      // 公共跑道上的绝对位置 0-51
    private int homePosition;       // 终点通道中的位置 0-5

    public Piece(int colorIndex, int pieceIndex) {
        this.colorIndex = colorIndex;
        this.pieceIndex = pieceIndex;
        this.state = State.IN_BASE;
        this.trackPosition = -1;
        this.homePosition = -1;
    }

    public int getColorIndex() { return colorIndex; }
    public int getPieceIndex() { return pieceIndex; }
    public State getState() { return state; }
    public void setState(State state) { this.state = state; }
    public int getTrackPosition() { return trackPosition; }
    public void setTrackPosition(int pos) { this.trackPosition = pos; }
    public int getHomePosition() { return homePosition; }
    public void setHomePosition(int pos) { this.homePosition = pos; }

    /**
     * 计算该棋子相对于自己颜色起点走了多少步
     */
    public int getStepsFromStart() {
        if (state == State.IN_BASE || state == State.FINISHED) return -1;
        int startOffset = com.ludo.util.Constants.START_OFFSETS[colorIndex];
        if (state == State.ON_TRACK) {
            int steps = trackPosition - startOffset;
            if (steps < 0) steps += com.ludo.util.Constants.TRACK_LENGTH;
            return steps;
        }
        // IN_HOME
        return com.ludo.util.Constants.TRACK_LENGTH + homePosition;
    }

    /**
     * 重置回基地
     */
    public void sendToBase() {
        java.util.logging.Logger.getLogger(Piece.class.getName())
                .info(this + " 被送回基地 (原位置: track=" + trackPosition + ", home=" + homePosition + ")");
        this.state = State.IN_BASE;
        this.trackPosition = -1;
        this.homePosition = -1;
    }

    @Override
    public String toString() {
        return com.ludo.util.Constants.COLOR_NAMES[colorIndex] + "棋子" + (pieceIndex + 1);
    }
}
