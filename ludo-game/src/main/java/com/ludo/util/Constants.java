package com.ludo.util;

import java.awt.*;

/**
 * 全局常量定义
 *
 * 飞行棋棋盘 15x15 网格 (row 0-14, col 0-14)
 * 四角基地各 6x6，中间十字形跑道（宽3格），中心 3x3 终点区
 * 每色13格，共52格环形跑道
 *
 * 扩展说明：
 * - 跳跃格位置由 {@link #buildJumpIndices(int[], int)} 根据每色段内偏移量自动派生，
 *   修改 JUMP_OFFSETS_IN_SEGMENT 即可调整跳跃格在段内的相对位置。
 * - 颜色、名称、基地坐标等均集中于此类，新增颜色/变体规则只需扩展对应数组。
 * - 跑道坐标 TRACK_COORDS 定义了棋盘物理布局，如需自定义地图可替换此数组
 *   （需保证长度等于 TRACK_LENGTH，且相邻格坐标连续）。
 */
public final class Constants {

    private Constants() {}

    public static final int WINDOW_WIDTH = 950;
    public static final int WINDOW_HEIGHT = 720;
    public static final int BOARD_SIZE = 660;
    public static final int CONTROL_WIDTH = 280;

    public static final int GRID_COUNT = 15;
    public static final int CELL_SIZE = BOARD_SIZE / GRID_COUNT;
    public static final int PIECE_RADIUS = CELL_SIZE / 2 - 4;

    public static final int TRACK_LENGTH = 52;
    public static final int HOME_STRETCH = 6;
    public static final int[] START_OFFSETS = {0, 13, 26, 39};

    public static final Color COLOR_RED = new Color(0xE74C3C);
    public static final Color COLOR_YELLOW = new Color(0xF5A623);
    public static final Color COLOR_BLUE = new Color(0x4A90D9);
    public static final Color COLOR_GREEN = new Color(0x27AE60);

    public static final Color COLOR_RED_LIGHT = new Color(0xFDEDEC);
    public static final Color COLOR_YELLOW_LIGHT = new Color(0xFEF9E7);
    public static final Color COLOR_BLUE_LIGHT = new Color(0xEBF5FB);
    public static final Color COLOR_GREEN_LIGHT = new Color(0xEAFBF1);

    public static final Color BG_COLOR = new Color(0xECF0F1);
    public static final Color BOARD_BG = new Color(0xFAFAFA);
    public static final Color CELL_BORDER = new Color(0xBDC3C7);

    public static final Color[] PLAYER_COLORS = {COLOR_RED, COLOR_YELLOW, COLOR_BLUE, COLOR_GREEN};
    public static final Color[] PLAYER_COLORS_LIGHT = {COLOR_RED_LIGHT, COLOR_YELLOW_LIGHT, COLOR_BLUE_LIGHT, COLOR_GREEN_LIGHT};
    public static final String[] COLOR_NAMES = {"红方", "黄方", "蓝方", "绿方"};

    public static final int[][] BASE_RED = {{1, 1}, {1, 4}, {4, 1}, {4, 4}};
    public static final int[][] BASE_YELLOW = {{1, 10}, {1, 13}, {4, 10}, {4, 13}};
    public static final int[][] BASE_BLUE = {{10, 10}, {10, 13}, {13, 10}, {13, 13}};
    public static final int[][] BASE_GREEN = {{10, 1}, {10, 4}, {13, 1}, {13, 4}};
    public static final int[][][] ALL_BASES = {BASE_RED, BASE_YELLOW, BASE_BLUE, BASE_GREEN};

    /**
     * 公共跑道52格坐标 (row, col)，每色13格，顺时针排列。
     *
     * 每段结构: 直行5格 → 拐角(对角)1格 → 直行5格 → 转角2格 = 13格
     * 四个拐角处为对角线移动（曼哈顿距离2），这是标准飞行棋棋盘的特征。
     */
    public static final int[][] TRACK_COORDS = {
        // === 红色段 [0-12] ===
        {6, 0},  // 0  ★ 红色起飞
        {6, 1},  // 1
        {6, 2},  // 2
        {6, 3},  // 3
        {6, 4},  // 4
        {5, 6},  // 5  拐角(对角)
        {4, 6},  // 6
        {3, 6},  // 7
        {2, 6},  // 8
        {1, 6},  // 9
        {0, 6},  // 10
        {0, 7},  // 11 顶部横移
        {0, 8},  // 12

        // === 黄色段 [13-25] ===
        {1, 8},  // 13 ★ 黄色起飞
        {2, 8},  // 14
        {3, 8},  // 15
        {4, 8},  // 16
        {5, 8},  // 17
        {6, 9},  // 18 拐角(对角)
        {6, 10}, // 19
        {6, 11}, // 20
        {6, 12}, // 21
        {6, 13}, // 22
        {6, 14}, // 23
        {7, 14}, // 24 右侧纵移
        {8, 14}, // 25

        // === 蓝色段 [26-38] ===
        {8, 13}, // 26 ★ 蓝色起飞
        {8, 12}, // 27
        {8, 11}, // 28
        {8, 10}, // 29
        {8, 9},  // 30
        {9, 8},  // 31 拐角(对角)
        {10, 8}, // 32
        {11, 8}, // 33
        {12, 8}, // 34
        {13, 8}, // 35
        {14, 8}, // 36
        {14, 7}, // 37 底部横移
        {14, 6}, // 38

        // === 绿色段 [39-51] ===
        {13, 6}, // 39 ★ 绿色起飞
        {12, 6}, // 40
        {11, 6}, // 41
        {10, 6}, // 42
        {9, 6},  // 43
        {8, 5},  // 44 拐角(对角)
        {8, 4},  // 45
        {8, 3},  // 46
        {8, 2},  // 47
        {8, 1},  // 48
        {8, 0},  // 49
        {7, 0},  // 50 左侧纵移
        {6, 0},  // 51 环路闭合(与index 0同坐标)
    };

    // 终点通道（6格，从跑道入口向中心延伸）
    public static final int[][] HOME_RED = {{7, 1}, {7, 2}, {7, 3}, {7, 4}, {7, 5}, {7, 6}};
    public static final int[][] HOME_YELLOW = {{1, 7}, {2, 7}, {3, 7}, {4, 7}, {5, 7}, {6, 7}};
    public static final int[][] HOME_BLUE = {{7, 13}, {7, 12}, {7, 11}, {7, 10}, {7, 9}, {7, 8}};
    public static final int[][] HOME_GREEN = {{13, 7}, {12, 7}, {11, 7}, {10, 7}, {9, 7}, {8, 7}};
    public static final int[][][] ALL_HOMES = {HOME_RED, HOME_YELLOW, HOME_BLUE, HOME_GREEN};

    /**
     * 进入终点通道的跑道索引（走到此格后下一步进入终点通道）。
     * 红色: 走50步到 index 50 (7,0)，下一步进入 HOME_RED[0] (7,1)
     * 黄色: 走50步到 index (13+50)%52 = 11 (0,7)，下一步进入 HOME_YELLOW[0] (1,7)
     * 蓝色: 走50步到 index (26+50)%52 = 24 (7,14)，下一步进入 HOME_BLUE[0] (7,13)
     * 绿色: 走50步到 index (39+50)%52 = 37 (14,7)，下一步进入 HOME_GREEN[0] (13,7)
     */
    public static final int[] HOME_ENTRY_INDEX = {50, 11, 24, 37};

    public static final int[] LAUNCH_INDEX = {0, 13, 26, 39};

    /**
     * 跳跃格在每色段内的偏移量（相对于该色起飞点）。
     * 例如偏移 4 表示从起飞点走 4 步处为跳跃格。
     * 修改此数组即可调整所有颜色的跳跃格位置，无需逐一硬编码。
     */
    private static final int[] JUMP_OFFSETS_IN_SEGMENT = {4, 10};

    // 跳跃格（踩到同色跳跃格额外前进4步），由段内偏移自动派生
    public static final int[][] JUMP_INDICES = buildAllJumpIndices();

    private static int[][] buildAllJumpIndices() {
        int[][] result = new int[4][];
        for (int c = 0; c < 4; c++) {
            result[c] = buildJumpIndices(JUMP_OFFSETS_IN_SEGMENT, START_OFFSETS[c]);
        }
        return result;
    }

    private static int[] buildJumpIndices(int[] offsets, int startOffset) {
        int[] indices = new int[offsets.length];
        for (int i = 0; i < offsets.length; i++) {
            indices[i] = (startOffset + offsets[i]) % TRACK_LENGTH;
        }
        return indices;
    }
}
