package com.ludo.util;

import com.ludo.engine.GameEngine;
import com.ludo.ui.BoardPanel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Collections;

/**
 * 棋盘截图生成工具。
 * 可在无图形环境（headless）下运行，用于生成文档配图。
 *
 * 用法：java -Djava.awt.headless=true -cp ludo-game-1.0.0.jar com.ludo.util.ScreenshotGenerator [输出路径]
 */
public class ScreenshotGenerator {

    public static void main(String[] args) throws IOException {
        System.setProperty("java.awt.headless", "true");

        String outputPath = args.length > 0 ? args[0] : "docs/screenshot-board.png";

        GameEngine engine = new GameEngine(4);
        // 模拟一些棋子状态以展示棋盘效果
        setupDemoState(engine);

        BufferedImage image = renderBoard(engine);
        File outputFile = new File(outputPath);
        outputFile.getParentFile().mkdirs();
        ImageIO.write(image, "png", outputFile);
        System.out.println("截图已保存: " + outputFile.getAbsolutePath());
    }

    /**
     * 设置演示状态：每色各有棋子在不同位置
     */
    private static void setupDemoState(GameEngine engine) {
        var players = engine.getPlayers();

        // 红方：1个在跑道，1个在终点通道，2个在基地
        players[0].getPiece(0).setState(com.ludo.model.Piece.State.ON_TRACK);
        players[0].getPiece(0).setTrackPosition(8);
        players[0].getPiece(1).setState(com.ludo.model.Piece.State.IN_HOME);
        players[0].getPiece(1).setHomePosition(3);

        // 黄方：2个在跑道
        players[1].getPiece(0).setState(com.ludo.model.Piece.State.ON_TRACK);
        players[1].getPiece(0).setTrackPosition(20);
        players[1].getPiece(1).setState(com.ludo.model.Piece.State.ON_TRACK);
        players[1].getPiece(1).setTrackPosition(16);

        // 蓝方：1个在跑道，1个已完成
        players[2].getPiece(0).setState(com.ludo.model.Piece.State.ON_TRACK);
        players[2].getPiece(0).setTrackPosition(35);
        players[2].getPiece(1).setState(com.ludo.model.Piece.State.FINISHED);

        // 绿方：1个在跑道
        players[3].getPiece(0).setState(com.ludo.model.Piece.State.ON_TRACK);
        players[3].getPiece(0).setTrackPosition(45);
    }

    /**
     * 将棋盘渲染为 BufferedImage
     */
    public static BufferedImage renderBoard(GameEngine engine) {
        int size = Constants.BOARD_SIZE;
        BoardPanel panel = new BoardPanel();
        panel.setEngine(engine);
        panel.setMovablePieces(Collections.emptyList());
        panel.setSize(size, size);
        panel.setPreferredSize(new Dimension(size, size));

        // 触发布局
        panel.doLayout();
        panel.validate();

        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        // 填充背景
        g2.setColor(Constants.BG_COLOR);
        g2.fillRect(0, 0, size, size);

        // 绘制棋盘
        panel.paint(g2);
        g2.dispose();

        return image;
    }
}
