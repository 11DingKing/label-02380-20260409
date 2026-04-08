package com.ludo.ui;

import com.ludo.util.Constants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * 游戏开始对话框：选择玩家数量
 */
public class StartDialog extends JDialog {

    private int selectedPlayers = -1;

    public StartDialog(JFrame parent) {
        super(parent, "飞行棋", true);
        setSize(400, 340);
        setLocationRelativeTo(parent);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(Constants.BG_COLOR);
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        // 标题
        JLabel title = new JLabel("🎲 飞行棋", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(new Color(0x2C3E50));
        mainPanel.add(title, BorderLayout.NORTH);

        // 选择区域
        JPanel selectPanel = new JPanel(new GridLayout(2, 1, 0, 16));
        selectPanel.setOpaque(false);

        JLabel hint = new JLabel("选择玩家数量", SwingConstants.CENTER);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 16));
        hint.setForeground(new Color(0x7F8C8D));
        selectPanel.add(hint);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btnGroup.setOpaque(false);

        for (int i = 2; i <= 4; i++) {
            final int count = i;
            JButton btn = new JButton(i + " 人");
            btn.setFont(new Font("SansSerif", Font.BOLD, 18));
            btn.setPreferredSize(new Dimension(80, 50));
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setBackground(Constants.PLAYER_COLORS[i - 1]);
            btn.setForeground(Color.WHITE);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.addActionListener(e -> {
                selectedPlayers = count;
                dispose();
            });
            btnGroup.add(btn);
        }
        selectPanel.add(btnGroup);
        mainPanel.add(selectPanel, BorderLayout.CENTER);

        // 底部提示
        JLabel footer = new JLabel("本地对战 · 回合制", SwingConstants.CENTER);
        footer.setFont(new Font("SansSerif", Font.ITALIC, 12));
        footer.setForeground(new Color(0xBDC3C7));
        mainPanel.add(footer, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    public int getSelectedPlayers() {
        return selectedPlayers;
    }

    /**
     * 显示对话框并返回选择的玩家数量，-1表示取消
     */
    public static int showDialog(JFrame parent) {
        StartDialog dialog = new StartDialog(parent);
        dialog.setVisible(true);
        return dialog.getSelectedPlayers();
    }
}
