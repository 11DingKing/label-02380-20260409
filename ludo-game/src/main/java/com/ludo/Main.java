package com.ludo;

import com.ludo.ui.GameFrame;

import javax.swing.*;
import java.io.InputStream;
import java.util.logging.LogManager;
import java.util.logging.Logger;

/**
 * 飞行棋游戏入口
 */
public class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        // 加载日志配置
        try (InputStream is = Main.class.getResourceAsStream("/logging.properties")) {
            if (is != null) {
                LogManager.getLogManager().readConfiguration(is);
            }
        } catch (Exception e) {
            System.err.println("日志配置加载失败: " + e.getMessage());
        }

        LOG.info("飞行棋程序启动");

        // 检查图形环境是否可用
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            LOG.severe("当前环境无图形界面支持（headless 模式），无法启动飞行棋 GUI。请在桌面环境中运行。");
            System.err.println("错误：当前环境无图形界面支持（headless 模式），无法启动飞行棋。");
            System.err.println("请在具有显示器的桌面环境中运行，或参考 README.md 了解运行方式。");
            System.exit(1);
            return;
        }

        // 进一步验证图形设备可用性
        try {
            java.awt.GraphicsEnvironment ge = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment();
            java.awt.GraphicsDevice[] screens = ge.getScreenDevices();
            if (screens == null || screens.length == 0) {
                LOG.severe("未检测到可用的图形显示设备");
                System.err.println("错误：未检测到显示设备。请确认在有显示器的桌面环境中运行。");
                System.err.println("如通过 SSH 连接，请使用 X11 转发 (ssh -X)。");
                System.exit(1);
                return;
            }
            LOG.info("检测到 " + screens.length + " 个显示设备，默认分辨率: "
                    + screens[0].getDefaultConfiguration().getBounds().width + "x"
                    + screens[0].getDefaultConfiguration().getBounds().height);
        } catch (Exception e) {
            LOG.warning("图形设备检测异常（可能仍可运行）: " + e.getMessage());
        }

        // 设置系统外观
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            LOG.warning("系统外观设置失败，使用默认外观: " + e.getMessage());
        }

        // 设置全局未捕获异常处理
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            LOG.severe("未捕获异常 [" + thread.getName() + "]: " + throwable.getMessage());
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null,
                        "程序发生意外错误：\n" + throwable.getMessage() + "\n\n程序将尝试继续运行。",
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
            });
        });

        SwingUtilities.invokeLater(() -> {
            try {
                GameFrame frame = new GameFrame();
                frame.setVisible(true);
                frame.startNewGame();
            } catch (Exception e) {
                LOG.severe("游戏启动失败: " + e.getMessage());
                JOptionPane.showMessageDialog(null,
                        "游戏启动失败：\n" + e.getMessage(),
                        "启动错误",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
