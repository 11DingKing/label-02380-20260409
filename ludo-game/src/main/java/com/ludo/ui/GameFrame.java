package com.ludo.ui;

import com.ludo.engine.GameEngine;
import com.ludo.model.Piece;
import com.ludo.util.Constants;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;
import java.util.List;

/**
 * 游戏主窗口：组装棋盘和控制面板，协调游戏流程
 */
public class GameFrame extends JFrame implements GameEngine.GameListener {

    private GameEngine engine;
    private BoardPanel boardPanel;
    private ControlPanel controlPanel;

    public GameFrame() {
        setTitle("飞行棋 - Ludo Game");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setBackground(Constants.BG_COLOR);

        initUI();
        pack();
        setLocationRelativeTo(null);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Constants.BG_COLOR);

        boardPanel = new BoardPanel();
        boardPanel.setPieceClickListener(this::onPieceSelected);
        root.add(boardPanel, BorderLayout.CENTER);

        controlPanel = new ControlPanel();
        controlPanel.getDicePanel().addRollListener(e -> onRollClicked());
        root.add(controlPanel, BorderLayout.EAST);

        setContentPane(root);
    }

    /**
     * 启动新游戏
     */
    public void startNewGame() {
        int playerCount = StartDialog.showDialog(this);
        if (playerCount < 2) {
            int choice = JOptionPane.showOptionDialog(this,
                    "未选择玩家数量，是否重新选择？",
                    "提示",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    new String[]{"重新选择", "退出游戏"},
                    "重新选择");
            if (choice == 0) {
                startNewGame();
            } else {
                System.exit(0);
            }
            return;
        }

        engine = new GameEngine(playerCount);
        engine.setListener(this);
        boardPanel.setEngine(engine);
        boardPanel.setMovablePieces(Collections.emptyList());
        controlPanel.initPlayers(playerCount);
        controlPanel.clearLog();
        controlPanel.appendLog("游戏开始！" + playerCount + "人对战");

        updateTurnDisplay();
        controlPanel.getDicePanel().setRollEnabled(true);
        controlPanel.getDicePanel().setDiceValue(0);
        boardPanel.repaint();
    }

    private void onRollClicked() {
        if (engine == null || engine.isRolled() || engine.isGameOver()) return;

        controlPanel.getDicePanel().setRollEnabled(false);
        int value = engine.rollDice();
        if (value > 0) {
            controlPanel.getDicePanel().playRollAnimation(value, () -> {
                // 动画结束后检查是否需要选择棋子
                List<Piece> movable = engine.getMovablePieces();
                if (movable.isEmpty()) {
                    // 无可移动棋子，已在engine中处理了跳过
                    updateAfterTurn();
                } else if (movable.size() == 1) {
                    // 只有一个可移动棋子，自动移动
                    engine.movePiece(movable.get(0));
                    updateAfterTurn();
                } else {
                    // 多个可选，等待玩家点击
                    boardPanel.setMovablePieces(movable);
                    controlPanel.appendLog("请选择要移动的棋子");
                }
            });
        }
    }

    private void onPieceSelected(Piece piece) {
        if (engine == null || !engine.isRolled()) return;
        boolean moved = engine.movePiece(piece);
        if (moved) {
            updateAfterTurn();
        }
    }

    private void updateAfterTurn() {
        boardPanel.setMovablePieces(Collections.emptyList());
        boardPanel.repaint();
        controlPanel.updatePlayerInfo(engine.getPlayers(), engine.getCurrentPlayerIndex());

        if (engine.isGameOver()) {
            controlPanel.getDicePanel().setRollEnabled(false);
            String winner = Constants.COLOR_NAMES[engine.getWinnerIndex()];
            controlPanel.setTurnText("🏆 " + winner + " 获胜！", Constants.PLAYER_COLORS[engine.getWinnerIndex()]);

            int choice = JOptionPane.showOptionDialog(this,
                    winner + " 赢得了比赛！\n是否开始新游戏？",
                    "游戏结束",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    new String[]{"再来一局", "退出"},
                    "再来一局");
            if (choice == 0) {
                startNewGame();
            } else {
                System.exit(0);
            }
        } else {
            updateTurnDisplay();
            controlPanel.getDicePanel().setRollEnabled(true);
        }
    }

    private void updateTurnDisplay() {
        int idx = engine.getCurrentPlayerIndex();
        Color color = Constants.PLAYER_COLORS[idx];
        controlPanel.setTurnText("🎯 " + Constants.COLOR_NAMES[idx] + " 的回合", color);
        controlPanel.getDicePanel().setCurrentPlayerColor(idx);
        controlPanel.updatePlayerInfo(engine.getPlayers(), idx);
    }

    // === GameListener 回调 ===

    @Override
    public void onDiceRolled(int playerIndex, int value) {
        controlPanel.appendLog(Constants.COLOR_NAMES[playerIndex] + " 掷出 " + value);
    }

    @Override
    public void onPieceMoved(Piece piece, String description) {
        controlPanel.appendLog(description);
    }

    @Override
    public void onPieceKicked(Piece kicked, Piece kicker) {
        controlPanel.appendLog("💥 " + kicker + " 击退了 " + kicked + "！");
    }

    @Override
    public void onPlayerFinished(int playerIndex) {
        controlPanel.appendLog("🎉 " + Constants.COLOR_NAMES[playerIndex] + " 全部到达终点！");
    }

    @Override
    public void onGameOver(int winnerIndex) {
        controlPanel.appendLog("🏆 游戏结束！" + Constants.COLOR_NAMES[winnerIndex] + " 获胜！");
    }

    @Override
    public void onTurnChanged(int playerIndex) {
        // 由 updateAfterTurn 处理
    }

    @Override
    public void onMessage(String msg) {
        controlPanel.appendLog(msg);
    }

    @Override
    public void onBoardChanged() {
        boardPanel.repaint();
    }
}
