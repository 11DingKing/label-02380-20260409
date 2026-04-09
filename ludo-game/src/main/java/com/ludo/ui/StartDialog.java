package com.ludo.ui;

import com.ludo.model.Player;
import com.ludo.util.Constants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * 游戏开始对话框：选择玩家数量和AI类型
 */
public class StartDialog extends JDialog {

    private int selectedPlayers = -1;
    private Player.PlayerType[] playerTypes;
    private JComboBox<String>[] typeCombos;
    private JButton[] playerCountButtons;
    private JPanel typePanel;
    private JButton startButton;

    public StartDialog(JFrame parent) {
        super(parent, "飞行棋", true);
        setSize(450, 420);
        setLocationRelativeTo(parent);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(Constants.BG_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        // 标题
        JLabel title = new JLabel("🎲 飞行棋", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(new Color(0x2C3E50));
        mainPanel.add(title, BorderLayout.NORTH);

        // 中间区域
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        // 玩家数量选择
        JLabel countHint = new JLabel("选择玩家数量", SwingConstants.CENTER);
        countHint.setFont(new Font("SansSerif", Font.PLAIN, 14));
        countHint.setForeground(new Color(0x7F8C8D));
        countHint.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(countHint);
        centerPanel.add(Box.createVerticalStrut(10));

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnGroup.setOpaque(false);
        playerCountButtons = new JButton[3];

        for (int i = 0; i < 3; i++) {
            final int count = i + 2;
            JButton btn = new JButton(count + " 人");
            btn.setFont(new Font("SansSerif", Font.BOLD, 16));
            btn.setPreferredSize(new Dimension(70, 45));
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setBackground(Constants.PLAYER_COLORS[i]);
            btn.setForeground(Color.WHITE);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            final int btnIndex = i;
            btn.addActionListener(e -> selectPlayerCount(count, btnIndex));
            btnGroup.add(btn);
            playerCountButtons[i] = btn;
        }
        centerPanel.add(btnGroup);
        centerPanel.add(Box.createVerticalStrut(15));

        // 玩家类型选择区域
        typePanel = new JPanel();
        typePanel.setLayout(new GridLayout(4, 1, 0, 8));
        typePanel.setOpaque(false);
        typePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xDDDDDD)),
                "玩家类型设置",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12),
                new Color(0x666666)
        ));

        typeCombos = new JComboBox[4];
        String[] typeOptions = {"人类", "简单AI", "困难AI"};

        for (int i = 0; i < 4; i++) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            row.setOpaque(false);

            JLabel colorLabel = new JLabel("  ● " + Constants.COLOR_NAMES[i]);
            colorLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
            colorLabel.setForeground(Constants.PLAYER_COLORS[i]);
            colorLabel.setPreferredSize(new Dimension(60, 25));
            row.add(colorLabel);

            JComboBox<String> combo = new JComboBox<>(typeOptions);
            combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
            combo.setPreferredSize(new Dimension(120, 28));
            combo.setEnabled(false);
            row.add(combo);
            typeCombos[i] = combo;

            typePanel.add(row);
        }
        typePanel.setVisible(false);
        centerPanel.add(typePanel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // 底部按钮
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        bottomPanel.setOpaque(false);

        startButton = new JButton("开始游戏");
        startButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        startButton.setPreferredSize(new Dimension(120, 40));
        startButton.setFocusPainted(false);
        startButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startButton.setBackground(new Color(0x27AE60));
        startButton.setForeground(Color.WHITE);
        startButton.setOpaque(true);
        startButton.setBorderPainted(false);
        startButton.setEnabled(false);
        startButton.addActionListener(e -> confirmAndStart());
        bottomPanel.add(startButton);

        JButton cancelButton = new JButton("取消");
        cancelButton.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cancelButton.setPreferredSize(new Dimension(80, 40));
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelButton.addActionListener(e -> dispose());
        bottomPanel.add(cancelButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // 底部提示
        JLabel footer = new JLabel("至少需要一个人类玩家", SwingConstants.CENTER);
        footer.setFont(new Font("SansSerif", Font.ITALIC, 11));
        footer.setForeground(new Color(0xBDC3C7));
        mainPanel.add(footer, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void selectPlayerCount(int count, int btnIndex) {
        selectedPlayers = count;

        // 更新按钮样式
        for (int i = 0; i < playerCountButtons.length; i++) {
            if (i == btnIndex) {
                playerCountButtons[i].setBorder(BorderFactory.createLineBorder(new Color(0x2C3E50), 3));
            } else {
                playerCountButtons[i].setBorderPainted(false);
            }
        }

        // 显示类型选择面板
        typePanel.setVisible(true);
        for (int i = 0; i < 4; i++) {
            typeCombos[i].setEnabled(i < count);
            if (i < count) {
                typeCombos[i].setSelectedIndex(0);
            }
        }

        // 默认第一个玩家是人类，其他是简单AI
        if (count > 1) {
            typeCombos[0].setSelectedIndex(0);
            for (int i = 1; i < count; i++) {
                typeCombos[i].setSelectedIndex(1);
            }
        }

        startButton.setEnabled(true);

        // 调整窗口大小
        setSize(450, 500);
        revalidate();
    }

    private void confirmAndStart() {
        playerTypes = new Player.PlayerType[selectedPlayers];
        boolean hasHuman = false;

        for (int i = 0; i < selectedPlayers; i++) {
            int selected = typeCombos[i].getSelectedIndex();
            switch (selected) {
                case 0:
                    playerTypes[i] = Player.PlayerType.HUMAN;
                    hasHuman = true;
                    break;
                case 1:
                    playerTypes[i] = Player.PlayerType.EASY_AI;
                    break;
                case 2:
                    playerTypes[i] = Player.PlayerType.HARD_AI;
                    break;
            }
        }

        if (!hasHuman) {
            JOptionPane.showMessageDialog(this,
                    "至少需要一个人类玩家！",
                    "提示",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        dispose();
    }

    public int getSelectedPlayers() {
        return selectedPlayers;
    }

    public Player.PlayerType[] getPlayerTypes() {
        return playerTypes;
    }

    /**
     * 显示对话框并返回选择的玩家数量，-1表示取消
     */
    public static StartDialogResult showDialog(JFrame parent) {
        StartDialog dialog = new StartDialog(parent);
        dialog.setVisible(true);
        return new StartDialogResult(dialog.getSelectedPlayers(), dialog.getPlayerTypes());
    }

    public static class StartDialogResult {
        public final int playerCount;
        public final Player.PlayerType[] playerTypes;

        public StartDialogResult(int playerCount, Player.PlayerType[] playerTypes) {
            this.playerCount = playerCount;
            this.playerTypes = playerTypes;
        }
    }
}
