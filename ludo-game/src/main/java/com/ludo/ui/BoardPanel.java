package com.ludo.ui;

import com.ludo.engine.GameEngine;
import com.ludo.model.Piece;
import com.ludo.model.Player;
import com.ludo.util.Constants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * 棋盘绘制面板
 */
public class BoardPanel extends JPanel {

    private GameEngine engine;
    private List<Piece> movablePieces;
    private Piece hoveredPiece;
    private PieceClickListener pieceClickListener;

    public interface PieceClickListener {
        void onPieceClicked(Piece piece);
    }

    public BoardPanel() {
        setPreferredSize(new Dimension(Constants.BOARD_SIZE, Constants.BOARD_SIZE));
        setBackground(Constants.BG_COLOR);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                handleHover(e.getX(), e.getY());
            }
        });
    }

    public void setEngine(GameEngine engine) {
        this.engine = engine;
    }

    public void setMovablePieces(List<Piece> pieces) {
        this.movablePieces = pieces;
        repaint();
    }

    public void setPieceClickListener(PieceClickListener listener) {
        this.pieceClickListener = listener;
    }

    private void handleClick(int mx, int my) {
        if (engine == null || movablePieces == null) return;
        Piece clicked = findPieceAt(mx, my);
        if (clicked != null && movablePieces.contains(clicked) && pieceClickListener != null) {
            pieceClickListener.onPieceClicked(clicked);
        }
    }

    private void handleHover(int mx, int my) {
        if (engine == null || movablePieces == null) return;
        Piece found = findPieceAt(mx, my);
        if (found != hoveredPiece) {
            hoveredPiece = found;
            setCursor(found != null && movablePieces.contains(found)
                    ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    : Cursor.getDefaultCursor());
            repaint();
        }
    }

    private Piece findPieceAt(int mx, int my) {
        if (engine == null) return null;
        for (Player player : engine.getPlayers()) {
            for (Piece piece : player.getPieces()) {
                int[] pos = getPiecePixelPosition(piece);
                if (pos == null) continue;
                double dist = Math.sqrt(Math.pow(mx - pos[0], 2) + Math.pow(my - pos[1], 2));
                if (dist <= Constants.PIECE_RADIUS + 2) return piece;
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        drawBoard(g2);
        if (engine != null) {
            drawPieces(g2);
        }
        g2.dispose();
    }

    private void drawBoard(Graphics2D g2) {
        int cs = Constants.CELL_SIZE;
        int margin = 2;

        // 棋盘背景
        g2.setColor(Constants.BOARD_BG);
        g2.fill(new RoundRectangle2D.Float(margin, margin,
                Constants.BOARD_SIZE - margin * 2, Constants.BOARD_SIZE - margin * 2, 16, 16));

        // 绘制四个基地区域
        drawBase(g2, 0, 0, Constants.COLOR_RED, Constants.COLOR_RED_LIGHT, Constants.BASE_RED);
        drawBase(g2, 9 * cs, 0, Constants.COLOR_YELLOW, Constants.COLOR_YELLOW_LIGHT, Constants.BASE_YELLOW);
        drawBase(g2, 9 * cs, 9 * cs, Constants.COLOR_BLUE, Constants.COLOR_BLUE_LIGHT, Constants.BASE_BLUE);
        drawBase(g2, 0, 9 * cs, Constants.COLOR_GREEN, Constants.COLOR_GREEN_LIGHT, Constants.BASE_GREEN);

        // 绘制公共跑道
        drawTrack(g2);

        // 绘制终点通道
        drawHomeStretch(g2);

        // 绘制中心区域
        drawCenter(g2);
    }

    private void drawBase(Graphics2D g2, int x, int y, Color color, Color lightColor, int[][] positions) {
        int cs = Constants.CELL_SIZE;
        int baseSize = 6 * cs;

        // 基地背景
        g2.setColor(lightColor);
        g2.fill(new RoundRectangle2D.Float(x + 4, y + 4, baseSize - 8, baseSize - 8, 16, 16));
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.5f));
        g2.draw(new RoundRectangle2D.Float(x + 4, y + 4, baseSize - 8, baseSize - 8, 16, 16));

        // 基地中的停机位
        for (int[] pos : positions) {
            int cx = pos[1] * cs + cs / 2;
            int cy = pos[0] * cs + cs / 2;
            int r = Constants.PIECE_RADIUS;

            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
        }
    }

    private void drawTrack(Graphics2D g2) {
        int cs = Constants.CELL_SIZE;
        for (int i = 0; i < Constants.TRACK_COORDS.length; i++) {
            int[] coord = Constants.TRACK_COORDS[i];
            int x = coord[1] * cs;
            int y = coord[0] * cs;

            // 判断是否是某个颜色的特殊格
            Color cellColor = getCellColor(i);
            g2.setColor(cellColor);
            g2.fillRoundRect(x + 2, y + 2, cs - 4, cs - 4, 6, 6);
            g2.setColor(Constants.CELL_BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x + 2, y + 2, cs - 4, cs - 4, 6, 6);

            // 起飞点标记箭头
            for (int li = 0; li < 4; li++) {
                if (i == Constants.LAUNCH_INDEX[li]) {
                    g2.setColor(Constants.PLAYER_COLORS[li]);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                    FontMetrics fm = g2.getFontMetrics();
                    String arrow = "★";
                    g2.drawString(arrow, x + (cs - fm.stringWidth(arrow)) / 2, y + (cs + fm.getAscent()) / 2 - 2);
                }
            }
        }
    }

    private Color getCellColor(int trackIndex) {
        // 检查是否是跳跃格
        for (int c = 0; c < 4; c++) {
            for (int ji : Constants.JUMP_INDICES[c]) {
                if (trackIndex == ji) {
                    return Constants.PLAYER_COLORS_LIGHT[c];
                }
            }
            if (trackIndex == Constants.LAUNCH_INDEX[c]) {
                return Constants.PLAYER_COLORS_LIGHT[c];
            }
        }
        return Color.WHITE;
    }

    private void drawHomeStretch(Graphics2D g2) {
        int cs = Constants.CELL_SIZE;
        for (int c = 0; c < 4; c++) {
            int[][] home = Constants.ALL_HOMES[c];
            Color color = Constants.PLAYER_COLORS[c];
            Color light = Constants.PLAYER_COLORS_LIGHT[c];
            for (int i = 0; i < home.length; i++) {
                int x = home[i][1] * cs;
                int y = home[i][0] * cs;
                // 渐变效果：越靠近终点颜色越深
                float ratio = (float)(i + 1) / home.length;
                Color cellColor = blendColor(light, color, ratio * 0.5f);
                g2.setColor(cellColor);
                g2.fillRoundRect(x + 2, y + 2, cs - 4, cs - 4, 6, 6);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(x + 2, y + 2, cs - 4, cs - 4, 6, 6);

                // 最后一格画终点标记
                if (i == home.length - 1) {
                    g2.setColor(color);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                    FontMetrics fm = g2.getFontMetrics();
                    String text = "终";
                    g2.drawString(text, x + (cs - fm.stringWidth(text)) / 2, y + (cs + fm.getAscent()) / 2 - 2);
                }
            }
        }
    }

    private void drawCenter(Graphics2D g2) {
        int cs = Constants.CELL_SIZE;
        int cx = 6 * cs;
        int cy = 6 * cs;
        int size = 3 * cs;

        // 中心区域四色三角形
        int midX = cx + size / 2;
        int midY = cy + size / 2;

        // 上三角 - 黄色
        g2.setColor(Constants.COLOR_YELLOW);
        g2.fillPolygon(new int[]{cx, cx + size, midX}, new int[]{cy, cy, midY}, 3);
        // 右三角 - 蓝色
        g2.setColor(Constants.COLOR_BLUE);
        g2.fillPolygon(new int[]{cx + size, cx + size, midX}, new int[]{cy, cy + size, midY}, 3);
        // 下三角 - 绿色
        g2.setColor(Constants.COLOR_GREEN);
        g2.fillPolygon(new int[]{cx + size, cx, midX}, new int[]{cy + size, cy + size, midY}, 3);
        // 左三角 - 红色
        g2.setColor(Constants.COLOR_RED);
        g2.fillPolygon(new int[]{cx, cx, midX}, new int[]{cy + size, cy, midY}, 3);

        // 中心圆
        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Float(midX - 16, midY - 16, 32, 32));
        g2.setColor(new Color(0x34495E));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new Ellipse2D.Float(midX - 16, midY - 16, 32, 32));

        // 边框
        g2.setColor(new Color(0x34495E));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(cx, cy, size, size);
    }

    private void drawPieces(Graphics2D g2) {
        for (Player player : engine.getPlayers()) {
            for (Piece piece : player.getPieces()) {
                int[] pos = getPiecePixelPosition(piece);
                if (pos == null) continue;

                int cx = pos[0];
                int cy = pos[1];
                int r = Constants.PIECE_RADIUS;
                Color color = Constants.PLAYER_COLORS[piece.getColorIndex()];
                boolean isMovable = movablePieces != null && movablePieces.contains(piece);
                boolean isHovered = piece == hoveredPiece && isMovable;

                // 阴影
                g2.setColor(new Color(0, 0, 0, 40));
                g2.fill(new Ellipse2D.Float(cx - r + 2, cy - r + 2, r * 2, r * 2));

                // 棋子主体
                g2.setColor(color);
                g2.fill(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));

                // 高光
                g2.setColor(new Color(255, 255, 255, 100));
                g2.fill(new Ellipse2D.Float(cx - r / 2f, cy - r / 2f - 2, r, r * 0.7f));

                // 棋子编号
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                FontMetrics fm = g2.getFontMetrics();
                String num = String.valueOf(piece.getPieceIndex() + 1);
                g2.drawString(num, cx - fm.stringWidth(num) / 2, cy + fm.getAscent() / 2 - 1);

                // AI标记（机器人图标）
                if (player.isAI()) {
                    drawAIIcon(g2, cx, cy, r, player);
                }

                // 可移动高亮
                if (isMovable) {
                    g2.setColor(isHovered ? new Color(255, 255, 0, 160) : new Color(255, 255, 0, 80));
                    g2.setStroke(new BasicStroke(3f));
                    g2.draw(new Ellipse2D.Float(cx - r - 3, cy - r - 3, r * 2 + 6, r * 2 + 6));
                }
            }
        }
    }

    /**
     * 绘制AI标记（机器人图标）
     */
    private void drawAIIcon(Graphics2D g2, int cx, int cy, int r, Player player) {
        int iconSize = 10;
        int iconX = cx + r - 2;
        int iconY = cy - r + 2;

        // 简单AI：蓝色机器人
        // 困难AI：红色机器人
        Color iconColor;
        if (player.isEasyAI()) {
            iconColor = new Color(0x3498DB);
        } else {
            iconColor = new Color(0xE74C3C);
        }

        // 绘制机器人头部（圆形）
        g2.setColor(iconColor);
        g2.fill(new Ellipse2D.Float(iconX - iconSize / 2f, iconY - iconSize / 2f, iconSize, iconSize));

        // 绘制机器人眼睛
        g2.setColor(Color.WHITE);
        int eyeSize = 3;
        int eyeY = iconY - 1;
        g2.fill(new Ellipse2D.Float(iconX - 3, eyeY - eyeSize / 2f, eyeSize, eyeSize));
        g2.fill(new Ellipse2D.Float(iconX + 1, eyeY - eyeSize / 2f, eyeSize, eyeSize));

        // 绘制边框
        g2.setColor(new Color(0, 0, 0, 80));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(new Ellipse2D.Float(iconX - iconSize / 2f, iconY - iconSize / 2f, iconSize, iconSize));
    }

    /**
     * 获取棋子的像素坐标
     */
    private int[] getPiecePixelPosition(Piece piece) {
        int cs = Constants.CELL_SIZE;
        switch (piece.getState()) {
            case IN_BASE: {
                int[][] base = Constants.ALL_BASES[piece.getColorIndex()];
                int[] pos = base[piece.getPieceIndex()];
                return new int[]{pos[1] * cs + cs / 2, pos[0] * cs + cs / 2};
            }
            case ON_TRACK: {
                int tp = piece.getTrackPosition();
                if (tp >= 0 && tp < Constants.TRACK_COORDS.length) {
                    int[] coord = Constants.TRACK_COORDS[tp];
                    return new int[]{coord[1] * cs + cs / 2, coord[0] * cs + cs / 2};
                }
                return null;
            }
            case IN_HOME: {
                int hp = piece.getHomePosition();
                int[][] home = Constants.ALL_HOMES[piece.getColorIndex()];
                if (hp >= 0 && hp < home.length) {
                    return new int[]{home[hp][1] * cs + cs / 2, home[hp][0] * cs + cs / 2};
                }
                return null;
            }
            case FINISHED:
                return null;
            default:
                return null;
        }
    }

    private Color blendColor(Color c1, Color c2, float ratio) {
        int r = (int)(c1.getRed() + (c2.getRed() - c1.getRed()) * ratio);
        int g = (int)(c1.getGreen() + (c2.getGreen() - c1.getGreen()) * ratio);
        int b = (int)(c1.getBlue() + (c2.getBlue() - c1.getBlue()) * ratio);
        return new Color(Math.min(255, Math.max(0, r)), Math.min(255, Math.max(0, g)), Math.min(255, Math.max(0, b)));
    }
}
