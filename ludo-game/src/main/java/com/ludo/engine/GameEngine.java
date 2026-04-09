package com.ludo.engine;

import com.ludo.model.Dice;
import com.ludo.model.Piece;
import com.ludo.model.Player;
import com.ludo.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * 游戏引擎：管理回合、规则判定、棋子移动
 */
public class GameEngine {

    private static final Logger LOG = Logger.getLogger(GameEngine.class.getName());

    public interface GameListener {
        void onDiceRolled(int playerIndex, int value);
        void onPieceMoved(Piece piece, String description);
        void onPieceKicked(Piece kicked, Piece kicker);
        void onPlayerFinished(int playerIndex);
        void onGameOver(int winnerIndex);
        void onTurnChanged(int playerIndex);
        void onMessage(String msg);
        void onBoardChanged();
    }

    private final Player[] players;
    private final int playerCount;
    private Dice dice;
    private int currentPlayerIndex;
    private int diceValue;
    private boolean rolled;
    private boolean gameOver;
    private int winnerIndex = -1;
    private GameListener listener;
    private final List<String> log = new ArrayList<>();

    public GameEngine(int playerCount) {
        if (playerCount < 2 || playerCount > 4) {
            throw new IllegalArgumentException("玩家数量必须在2-4之间");
        }
        this.playerCount = playerCount;
        this.players = new Player[playerCount];
        for (int i = 0; i < playerCount; i++) {
            players[i] = new Player(i);
        }
        this.dice = new Dice();
        this.currentPlayerIndex = 0;
        this.rolled = false;
        this.gameOver = false;
        LOG.info("游戏引擎初始化完成，玩家数: " + playerCount);
    }

    /**
     * 使用玩家类型数组创建游戏引擎
     * @param playerTypes 每个玩家的类型数组
     */
    public GameEngine(Player.PlayerType[] playerTypes) {
        if (playerTypes == null || playerTypes.length < 2 || playerTypes.length > 4) {
            throw new IllegalArgumentException("玩家数量必须在2-4之间");
        }
        this.playerCount = playerTypes.length;
        this.players = new Player[playerCount];
        for (int i = 0; i < playerCount; i++) {
            players[i] = new Player(i, playerTypes[i]);
        }
        this.dice = new Dice();
        this.currentPlayerIndex = 0;
        this.rolled = false;
        this.gameOver = false;
        LOG.info("游戏引擎初始化完成，玩家数: " + playerCount);
    }

    public void setListener(GameListener listener) { this.listener = listener; }
    public Player[] getPlayers() { return players; }
    public int getPlayerCount() { return playerCount; }
    public int getCurrentPlayerIndex() { return currentPlayerIndex; }
    public int getDiceValue() { return diceValue; }
    public boolean isRolled() { return rolled; }
    public boolean isGameOver() { return gameOver; }
    public int getWinnerIndex() { return winnerIndex; }
    public List<String> getLog() { return log; }

    /**
     * 替换骰子实例。
     * 仅限同包测试类使用（package-private），生产代码应使用内部默认骰子。
     */
    void setDice(Dice dice) {
        this.dice = dice;
    }

    /**
     * 直接设置骰子值并标记已掷骰。
     * 仅限同包测试类使用（package-private），生产代码不应调用。
     */
    void setDiceValueForTest(int value) {
        this.diceValue = value;
        this.rolled = true;
    }

    /**
     * 掷骰子
     */
    public int rollDice() {
        if (rolled || gameOver) {
            LOG.warning("非法掷骰: rolled=" + rolled + ", gameOver=" + gameOver);
            return -1;
        }
        diceValue = dice.roll();
        rolled = true;
        String msg = players[currentPlayerIndex].getName() + " 掷出了 " + diceValue;
        addLog(msg);
        LOG.info(msg);
        if (listener != null) listener.onDiceRolled(currentPlayerIndex, diceValue);

        // 检查是否有可执行的操作
        if (!hasValidMove()) {
            String skipMsg = players[currentPlayerIndex].getName() + " 无法行动，跳过回合";
            addLog(skipMsg);
            LOG.info(skipMsg);
            if (listener != null) listener.onMessage(players[currentPlayerIndex].getName() + " 无可移动棋子，跳过");
            endTurn(false);
        }
        return diceValue;
    }

    /**
     * 检查当前玩家是否有合法操作
     */
    private boolean hasValidMove() {
        Player player = players[currentPlayerIndex];
        if (diceValue == 6 && player.hasPieceInBase()) return true;
        for (Piece p : player.getPieces()) {
            if (canMovePiece(p)) return true;
        }
        return false;
    }

    /**
     * 判断某个棋子是否可以移动
     */
    public boolean canMovePiece(Piece piece) {
        if (piece.getState() == Piece.State.FINISHED) return false;
        if (piece.getState() == Piece.State.IN_BASE) {
            return diceValue == 6;
        }
        if (piece.getState() == Piece.State.ON_TRACK) {
            int stepsFromStart = piece.getStepsFromStart();
            int newSteps = stepsFromStart + diceValue;
            // 最多走到终点通道最后一格 (homePos=5)，即 52+5=57
            return newSteps < Constants.TRACK_LENGTH + Constants.HOME_STRETCH;
        }
        if (piece.getState() == Piece.State.IN_HOME) {
            int newHomePos = piece.getHomePosition() + diceValue;
            // 必须精确到达终点（homePos=5）或停在通道内
            return newHomePos < Constants.HOME_STRETCH;
        }
        return false;
    }

    /**
     * 获取当前玩家可移动的棋子列表
     */
    public List<Piece> getMovablePieces() {
        List<Piece> movable = new ArrayList<>();
        if (!rolled || gameOver) return movable;
        Player player = players[currentPlayerIndex];
        if (diceValue == 6) {
            for (Piece p : player.getPieces()) {
                if (p.getState() == Piece.State.IN_BASE) {
                    movable.add(p);
                }
            }
        }
        for (Piece p : player.getPieces()) {
            if ((p.getState() == Piece.State.ON_TRACK || p.getState() == Piece.State.IN_HOME)
                    && canMovePiece(p)) {
                movable.add(p);
            }
        }
        return movable;
    }

    /**
     * 移动棋子
     */
    public boolean movePiece(Piece piece) {
        if (!rolled || gameOver) {
            LOG.warning("非法移动: rolled=" + rolled + ", gameOver=" + gameOver);
            return false;
        }
        if (piece.getColorIndex() != currentPlayerIndex) {
            LOG.warning("非法移动: 棋子颜色 " + piece.getColorIndex() + " != 当前玩家 " + currentPlayerIndex);
            return false;
        }
        if (!canMovePiece(piece)) {
            LOG.warning("非法移动: " + piece + " 无法移动 (dice=" + diceValue + ")");
            return false;
        }

        boolean extraTurn = (diceValue == 6);
        LOG.info("移动 " + piece + " (dice=" + diceValue + ", state=" + piece.getState() + ")");

        if (piece.getState() == Piece.State.IN_BASE) {
            launchPiece(piece);
        } else if (piece.getState() == Piece.State.ON_TRACK) {
            moveOnTrack(piece);
        } else if (piece.getState() == Piece.State.IN_HOME) {
            moveInHome(piece);
        }

        // 检查是否获胜
        if (players[currentPlayerIndex].checkFinished()) {
            winnerIndex = currentPlayerIndex;
            gameOver = true;
            String winMsg = players[currentPlayerIndex].getName() + " 获胜！";
            addLog(winMsg);
            LOG.info(winMsg);
            if (listener != null) {
                listener.onPlayerFinished(currentPlayerIndex);
                listener.onGameOver(currentPlayerIndex);
            }
            return true;
        }

        if (listener != null) listener.onBoardChanged();
        endTurn(extraTurn);
        return true;
    }

    /**
     * 起飞棋子
     */
    private void launchPiece(Piece piece) {
        int launchPos = Constants.LAUNCH_INDEX[piece.getColorIndex()];
        piece.setState(Piece.State.ON_TRACK);
        piece.setTrackPosition(launchPos);
        String msg = piece + " 起飞到位置 " + launchPos;
        addLog(msg);
        LOG.info(msg);
        if (listener != null) listener.onPieceMoved(piece, piece + " 起飞！");

        checkKick(piece, launchPos);
    }

    /**
     * 在公共跑道上移动
     */
    private void moveOnTrack(Piece piece) {
        int stepsFromStart = piece.getStepsFromStart();
        int newSteps = stepsFromStart + diceValue;

        if (newSteps >= Constants.TRACK_LENGTH) {
            // 进入终点通道
            int homePos = newSteps - Constants.TRACK_LENGTH;
            if (homePos >= Constants.HOME_STRETCH - 1) {
                piece.setState(Piece.State.FINISHED);
                piece.setTrackPosition(-1);
                String msg = piece + " 到达终点！";
                addLog(msg);
                LOG.info(msg);
                if (listener != null) listener.onPieceMoved(piece, piece + " 到达终点！🎉");
            } else {
                piece.setState(Piece.State.IN_HOME);
                piece.setHomePosition(homePos);
                piece.setTrackPosition(-1);
                String msg = piece + " 进入终点通道第" + (homePos + 1) + "格";
                addLog(msg);
                LOG.info(msg);
                if (listener != null) listener.onPieceMoved(piece, piece + " 进入终点通道");
            }
        } else {
            int startOffset = Constants.START_OFFSETS[piece.getColorIndex()];
            int newAbsPos = (startOffset + newSteps) % Constants.TRACK_LENGTH;
            piece.setTrackPosition(newAbsPos);
            String msg = piece + " 移动到跑道位置 " + newAbsPos;
            addLog(msg);
            LOG.fine(msg);
            if (listener != null) listener.onPieceMoved(piece, piece + " 前进" + diceValue + "步");

            // 检查跳跃格（跳跃后也要检查击退）
            boolean jumped = checkJump(piece, newAbsPos);
            // 击退检查用跳跃后的最终位置
            checkKick(piece, piece.getTrackPosition());
            if (jumped) {
                LOG.info(piece + " 跳跃后最终位置: " + piece.getTrackPosition());
            }
        }
    }

    /**
     * 在终点通道中移动
     */
    private void moveInHome(Piece piece) {
        int newPos = piece.getHomePosition() + diceValue;
        if (newPos >= Constants.HOME_STRETCH - 1) {
            piece.setState(Piece.State.FINISHED);
            String msg = piece + " 到达终点！";
            addLog(msg);
            LOG.info(msg);
            if (listener != null) listener.onPieceMoved(piece, piece + " 到达终点！🎉");
        } else {
            piece.setHomePosition(newPos);
            String msg = piece + " 在终点通道前进到第" + (newPos + 1) + "格";
            addLog(msg);
            LOG.fine(msg);
            if (listener != null) listener.onPieceMoved(piece, piece + " 终点通道前进" + diceValue + "步");
        }
    }

    /**
     * 检查跳跃格，返回是否发生了跳跃
     */
    private boolean checkJump(Piece piece, int trackPos) {
        int color = piece.getColorIndex();
        for (int jumpIdx : Constants.JUMP_INDICES[color]) {
            if (trackPos == jumpIdx) {
                int stepsFromStart = piece.getStepsFromStart();
                int newSteps = stepsFromStart + 4;
                if (newSteps < Constants.TRACK_LENGTH) {
                    int startOffset = Constants.START_OFFSETS[color];
                    int newAbsPos = (startOffset + newSteps) % Constants.TRACK_LENGTH;
                    piece.setTrackPosition(newAbsPos);
                    String msg = piece + " 踩到跳跃格，额外前进4步到位置 " + newAbsPos;
                    addLog(msg);
                    LOG.info(msg);
                    if (listener != null) listener.onPieceMoved(piece, piece + " 跳跃前进4步！");
                    return true;
                }
                break;
            }
        }
        return false;
    }

    /**
     * 检查是否击退对方棋子
     */
    private void checkKick(Piece mover, int trackPos) {
        for (int i = 0; i < playerCount; i++) {
            if (i == mover.getColorIndex()) continue;
            for (Piece p : players[i].getPieces()) {
                if (p.getState() == Piece.State.ON_TRACK && p.getTrackPosition() == trackPos) {
                    p.sendToBase();
                    String msg = mover + " 击退了 " + p + "！";
                    addLog(msg);
                    LOG.info(msg);
                    if (listener != null) listener.onPieceKicked(p, mover);
                }
            }
        }
    }

    /**
     * 结束当前回合
     */
    private void endTurn(boolean extraTurn) {
        rolled = false;
        if (extraTurn && !gameOver) {
            String msg = players[currentPlayerIndex].getName() + " 掷出6，获得额外一次机会！";
            addLog(msg);
            LOG.info(msg);
            if (listener != null) listener.onMessage(players[currentPlayerIndex].getName() + " 掷出6，再来一次！");
        } else if (!gameOver) {
            nextPlayer();
        }
    }

    /**
     * 切换到下一个玩家
     */
    private void nextPlayer() {
        int startIdx = currentPlayerIndex;
        do {
            currentPlayerIndex = (currentPlayerIndex + 1) % playerCount;
            // 防御性检查：避免所有玩家都 finished 时死循环
            if (currentPlayerIndex == startIdx) {
                LOG.warning("所有玩家均已完成，无法切换");
                break;
            }
        } while (players[currentPlayerIndex].isFinished());
        LOG.fine("回合切换到: " + players[currentPlayerIndex].getName());
        if (listener != null) listener.onTurnChanged(currentPlayerIndex);
    }

    private void addLog(String msg) {
        log.add(msg);
    }
}
