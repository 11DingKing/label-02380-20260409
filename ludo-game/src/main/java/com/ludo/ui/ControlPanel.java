package com.ludo.ui;

import com.ludo.model.Player;
import com.ludo.util.Constants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * 右侧控制面板：骰子、玩家信息、日志
 */
public class ControlPanel extends JPanel {

    private final DicePanel dicePanel;
    private final JPanel playerInfoPanel;
    private final JTextArea logArea;
    private final JLabel turnLabel;
    private final JLabel[] playerLabels;
    private int playerCount;

    public ControlPanel() {
        setPreferredSize(new Dimension(Constants.CONTROL_WIDTH, Constants.WINDOW_HEIGHT));
        setBackground(Constants.BG_COLOR);
        setLayout(new BorderLayout(0, 0));
        setBorder(new EmptyBorder(16, 12, 16, 12));

        // 顶部：当前回合提示
        turnLabel = new JLabel("飞行棋", SwingConstants.CENTER);
        turnLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        turnLabel.setForeground(new Color(0x2C3E50));
        turnLabel.setBorder(new EmptyBorder(0, 0, 12, 0));
        add(turnLabel, BorderLayout.NORTH);

        // 中部面板
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        // 骰子区域
        dicePanel = new DicePanel();
        dicePanel.setMaximumSize(new Dimension(260, 200));
        dicePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(dicePanel);
        centerPanel.add(Box.createVerticalStrut(16));

        // 玩家信息区域
        playerInfoPanel = new JPanel();
        playerInfoPanel.setLayout(new GridLayout(4, 1, 0, 8));
        playerInfoPanel.setOpaque(false);
        playerInfoPanel.setMaximumSize(new Dimension(260, 180));
        playerInfoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        playerLabels = new JLabel[4];
        for (int i = 0; i < 4; i++) {
            playerLabels[i] = new JLabel();
            playerLabels[i].setFont(new Font("SansSerif", Font.PLAIN, 14));
            playerLabels[i].setOpaque(true);
            playerLabels[i].setBackground(Color.WHITE);
            playerLabels[i].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xDDDDDD), 1),
                    new EmptyBorder(8, 12, 8, 12)
            ));
            playerLabels[i].setVisible(false);
            playerInfoPanel.add(playerLabels[i]);
        }
        centerPanel.add(playerInfoPanel);

        add(centerPanel, BorderLayout.CENTER);

        // 底部：日志区域
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setBackground(new Color(0xF8F9FA));
        logArea.setForeground(new Color(0x555555));
        logArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setPreferredSize(new Dimension(260, 180));
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xDDDDDD)),
                "游戏日志",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12),
                new Color(0x666666)
        ));
        add(scrollPane, BorderLayout.SOUTH);
    }

    public DicePanel getDicePanel() { return dicePanel; }

    public void initPlayers(int count) {
        this.playerCount = count;
        for (int i = 0; i < 4; i++) {
            playerLabels[i].setVisible(i < count);
        }
        updatePlayerInfo(null, 0);
    }

    public void updatePlayerInfo(Player[] players, int currentIndex) {
        for (int i = 0; i < playerCount; i++) {
            Color color = Constants.PLAYER_COLORS[i];
            String name = Constants.COLOR_NAMES[i];
            int finished = 0;
            if (players != null) {
                for (var p : players[i].getPieces()) {
                    if (p.getState() == com.ludo.model.Piece.State.FINISHED) finished++;
                }
            }
            String text = String.format("  ● %s  [%d/4 完成]", name, finished);
            playerLabels[i].setText(text);
            playerLabels[i].setForeground(color);

            if (i == currentIndex) {
                playerLabels[i].setBackground(Constants.PLAYER_COLORS_LIGHT[i]);
                playerLabels[i].setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(color, 2),
                        new EmptyBorder(7, 11, 7, 11)
                ));
            } else {
                playerLabels[i].setBackground(Color.WHITE);
                playerLabels[i].setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(0xDDDDDD), 1),
                        new EmptyBorder(8, 12, 8, 12)
                ));
            }
        }
    }

    public void setTurnText(String text, Color color) {
        turnLabel.setText(text);
        turnLabel.setForeground(color);
    }

    public void appendLog(String msg) {
        logArea.append(msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public void clearLog() {
        logArea.setText("");
    }
}
