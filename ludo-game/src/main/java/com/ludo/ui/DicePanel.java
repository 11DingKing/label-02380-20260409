package com.ludo.ui;

import com.ludo.util.Constants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * 骰子显示与掷骰按钮面板
 */
public class DicePanel extends JPanel {

    private int diceValue = 0;
    private boolean rolling = false;
    private final JButton rollButton;
    private Timer animTimer;
    private int currentPlayerColor = 0;

    public DicePanel() {
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        // 骰子显示区域
        JPanel diceDisplay = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawDice((Graphics2D) g);
            }
        };
        diceDisplay.setPreferredSize(new Dimension(120, 120));
        diceDisplay.setOpaque(false);
        add(diceDisplay, BorderLayout.CENTER);

        // 掷骰按钮
        rollButton = new JButton("🎲 掷骰子");
        rollButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        rollButton.setFocusPainted(false);
        rollButton.setBackground(new Color(0x4A90D9));
        rollButton.setForeground(Color.WHITE);
        rollButton.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        rollButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        rollButton.setOpaque(true);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setOpaque(false);
        btnPanel.add(rollButton);
        add(btnPanel, BorderLayout.SOUTH);
    }

    public void setDiceValue(int value) {
        this.diceValue = value;
        repaint();
    }

    public void setCurrentPlayerColor(int colorIndex) {
        this.currentPlayerColor = colorIndex;
        rollButton.setBackground(Constants.PLAYER_COLORS[colorIndex]);
        repaint();
    }

    public void setRollEnabled(boolean enabled) {
        rollButton.setEnabled(enabled);
    }

    public void addRollListener(ActionListener listener) {
        rollButton.addActionListener(listener);
    }

    /**
     * 播放掷骰动画
     */
    public void playRollAnimation(int finalValue, Runnable onComplete) {
        rolling = true;
        rollButton.setEnabled(false);
        final int[] count = {0};
        animTimer = new Timer(60, e -> {
            diceValue = (int)(Math.random() * 6) + 1;
            repaint();
            count[0]++;
            if (count[0] >= 10) {
                animTimer.stop();
                diceValue = finalValue;
                rolling = false;
                repaint();
                if (onComplete != null) onComplete.run();
            }
        });
        animTimer.start();
    }

    private void drawDice(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int panelH = 120;
        int size = 90;
        int x = (w - size) / 2;
        int y = (panelH - size) / 2;

        if (diceValue == 0) {
            // 未掷骰
            g2.setColor(new Color(0xDDDDDD));
            g2.fill(new RoundRectangle2D.Float(x, y, size, size, 16, 16));
            g2.setColor(new Color(0x999999));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
            FontMetrics fm = g2.getFontMetrics();
            String text = "点击掷骰";
            g2.drawString(text, x + (size - fm.stringWidth(text)) / 2, y + size / 2 + fm.getAscent() / 2);
            return;
        }

        // 骰子背景
        Color shadowColor = new Color(0, 0, 0, 30);
        g2.setColor(shadowColor);
        g2.fill(new RoundRectangle2D.Float(x + 3, y + 3, size, size, 16, 16));

        g2.setColor(Color.WHITE);
        g2.fill(new RoundRectangle2D.Float(x, y, size, size, 16, 16));
        g2.setColor(rolling ? new Color(0xF39C12) : Constants.PLAYER_COLORS[currentPlayerColor]);
        g2.setStroke(new BasicStroke(3f));
        g2.draw(new RoundRectangle2D.Float(x, y, size, size, 16, 16));

        // 骰子点数
        g2.setColor(new Color(0x2C3E50));
        int dotR = 8;
        int cx = x + size / 2;
        int cy = y + size / 2;
        int off = 22;

        switch (diceValue) {
            case 1:
                drawDot(g2, cx, cy, dotR);
                break;
            case 2:
                drawDot(g2, cx - off, cy - off, dotR);
                drawDot(g2, cx + off, cy + off, dotR);
                break;
            case 3:
                drawDot(g2, cx - off, cy - off, dotR);
                drawDot(g2, cx, cy, dotR);
                drawDot(g2, cx + off, cy + off, dotR);
                break;
            case 4:
                drawDot(g2, cx - off, cy - off, dotR);
                drawDot(g2, cx + off, cy - off, dotR);
                drawDot(g2, cx - off, cy + off, dotR);
                drawDot(g2, cx + off, cy + off, dotR);
                break;
            case 5:
                drawDot(g2, cx - off, cy - off, dotR);
                drawDot(g2, cx + off, cy - off, dotR);
                drawDot(g2, cx, cy, dotR);
                drawDot(g2, cx - off, cy + off, dotR);
                drawDot(g2, cx + off, cy + off, dotR);
                break;
            case 6:
                drawDot(g2, cx - off, cy - off, dotR);
                drawDot(g2, cx + off, cy - off, dotR);
                drawDot(g2, cx - off, cy, dotR);
                drawDot(g2, cx + off, cy, dotR);
                drawDot(g2, cx - off, cy + off, dotR);
                drawDot(g2, cx + off, cy + off, dotR);
                break;
        }
    }

    private void drawDot(Graphics2D g2, int x, int y, int r) {
        g2.fill(new Ellipse2D.Float(x - r, y - r, r * 2, r * 2));
    }
}
