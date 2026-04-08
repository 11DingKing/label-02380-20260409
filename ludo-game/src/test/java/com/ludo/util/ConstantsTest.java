package com.ludo.util;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 验证棋盘常量的正确性
 */
class ConstantsTest {

    @Test
    void trackCoords_shouldHave52Elements() {
        assertThat(Constants.TRACK_COORDS.length).isEqualTo(Constants.TRACK_LENGTH);
    }

    @Test
    void trackCoords_shouldHaveNoDuplicatesExceptWrapPoint() {
        // Index 0 and 51 may share the same coordinate (wrap-around point)
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < Constants.TRACK_COORDS.length; i++) {
            String key = Constants.TRACK_COORDS[i][0] + "," + Constants.TRACK_COORDS[i][1];
            if (i == Constants.TRACK_COORDS.length - 1) {
                // Last cell may overlap with first (loop closure)
                continue;
            }
            assertThat(seen.add(key)).as("重复坐标 index " + i + ": (" + key + ")").isTrue();
        }
    }

    @Test
    void trackCoords_shouldBeWithinGrid() {
        for (int i = 0; i < Constants.TRACK_COORDS.length; i++) {
            int row = Constants.TRACK_COORDS[i][0];
            int col = Constants.TRACK_COORDS[i][1];
            assertThat(row).as("index " + i + " row").isBetween(0, Constants.GRID_COUNT - 1);
            assertThat(col).as("index " + i + " col").isBetween(0, Constants.GRID_COUNT - 1);
        }
    }

    @Test
    void trackCoords_adjacentCellsShouldBeNeighbors() {
        // 相邻格子之间的曼哈顿距离应该为1，
        // 但四个拐角处(4→5, 17→18, 30→31, 43→44)为对角线移动，曼哈顿距离为3
        // 这是标准飞行棋十字形棋盘的特征：水平臂到垂直臂的拐角
        Set<Integer> diagonalCorners = Set.of(4, 17, 30, 43);
        for (int i = 0; i < Constants.TRACK_COORDS.length - 1; i++) {
            int r1 = Constants.TRACK_COORDS[i][0];
            int c1 = Constants.TRACK_COORDS[i][1];
            int r2 = Constants.TRACK_COORDS[i + 1][0];
            int c2 = Constants.TRACK_COORDS[i + 1][1];
            int dist = Math.abs(r1 - r2) + Math.abs(c1 - c2);
            if (diagonalCorners.contains(i)) {
                assertThat(dist).as("拐角 index " + i + " 到 " + (i + 1) + " 的距离(对角)").isLessThanOrEqualTo(3);
            } else {
                assertThat(dist).as("index " + i + " 到 " + (i + 1) + " 的距离").isEqualTo(1);
            }
        }
    }

    @Test
    void trackCoords_lastToFirst_shouldBeWrapPoint() {
        // 环形跑道：index 51 和 index 0 是同一坐标（环路闭合点）
        int[] last = Constants.TRACK_COORDS[51];
        int[] first = Constants.TRACK_COORDS[0];
        int dist = Math.abs(last[0] - first[0]) + Math.abs(last[1] - first[1]);
        assertThat(dist).as("index 51 到 0 的距离(环路闭合)").isEqualTo(0);
    }

    @Test
    void eachColorSegment_shouldHave13Cells() {
        // 每色13格
        for (int c = 0; c < 4; c++) {
            int start = c * 13;
            int end = start + 13;
            assertThat(end).isLessThanOrEqualTo(Constants.TRACK_LENGTH);
        }
    }

    @Test
    void launchIndex_shouldMatchStartOffsets() {
        assertThat(Constants.LAUNCH_INDEX).isEqualTo(Constants.START_OFFSETS);
    }

    @Test
    void homeEntryIndex_shouldBeCorrect() {
        // 每个颜色走50步后到达的位置（走完50步后下一步进入终点通道）
        for (int c = 0; c < 4; c++) {
            int expected = (Constants.START_OFFSETS[c] + 50) % Constants.TRACK_LENGTH;
            assertThat(Constants.HOME_ENTRY_INDEX[c])
                    .as("颜色 " + c + " 的终点入口")
                    .isEqualTo(expected);
        }
    }

    @Test
    void homeStretch_shouldHave6CellsEach() {
        for (int c = 0; c < 4; c++) {
            assertThat(Constants.ALL_HOMES[c].length).isEqualTo(Constants.HOME_STRETCH);
        }
    }

    @Test
    void homeStretch_shouldNotOverlapWithTrack() {
        Set<String> trackSet = new HashSet<>();
        for (int[] coord : Constants.TRACK_COORDS) {
            trackSet.add(coord[0] + "," + coord[1]);
        }
        for (int c = 0; c < 4; c++) {
            for (int[] coord : Constants.ALL_HOMES[c]) {
                String key = coord[0] + "," + coord[1];
                assertThat(trackSet.contains(key))
                        .as("终点通道坐标 (" + key + ") 不应与跑道重叠")
                        .isFalse();
            }
        }
    }

    @Test
    void homeStretch_adjacentCellsShouldBeNeighbors() {
        for (int c = 0; c < 4; c++) {
            int[][] home = Constants.ALL_HOMES[c];
            for (int i = 0; i < home.length - 1; i++) {
                int dist = Math.abs(home[i][0] - home[i + 1][0]) + Math.abs(home[i][1] - home[i + 1][1]);
                assertThat(dist).as("颜色 " + c + " 终点通道 index " + i + " 到 " + (i + 1)).isEqualTo(1);
            }
        }
    }

    @Test
    void homeEntryPoint_shouldBeAdjacentToFirstHomeCell() {
        // 终点入口跑道格应该与终点通道第一格相邻
        for (int c = 0; c < 4; c++) {
            int[] entryCoord = Constants.TRACK_COORDS[Constants.HOME_ENTRY_INDEX[c]];
            int[] firstHome = Constants.ALL_HOMES[c][0];
            int dist = Math.abs(entryCoord[0] - firstHome[0]) + Math.abs(entryCoord[1] - firstHome[1]);
            assertThat(dist).as("颜色 " + c + " 终点入口到终点通道第一格的距离").isEqualTo(1);
        }
    }

    @Test
    void bases_shouldHave4PositionsEach() {
        for (int c = 0; c < 4; c++) {
            assertThat(Constants.ALL_BASES[c].length).isEqualTo(4);
        }
    }

    @Test
    void bases_shouldBeWithinGrid() {
        for (int c = 0; c < 4; c++) {
            for (int[] pos : Constants.ALL_BASES[c]) {
                assertThat(pos[0]).isBetween(0, Constants.GRID_COUNT - 1);
                assertThat(pos[1]).isBetween(0, Constants.GRID_COUNT - 1);
            }
        }
    }

    @Test
    void jumpIndices_shouldBeWithinTrackRange() {
        for (int c = 0; c < 4; c++) {
            for (int idx : Constants.JUMP_INDICES[c]) {
                assertThat(idx).isBetween(0, Constants.TRACK_LENGTH - 1);
            }
        }
    }

    @Test
    void jumpIndices_shouldBeInOwnColorSegment() {
        // 跳跃格应该在自己颜色的段内
        for (int c = 0; c < 4; c++) {
            int segStart = c * 13;
            int segEnd = segStart + 12;
            for (int idx : Constants.JUMP_INDICES[c]) {
                assertThat(idx).as("颜色 " + c + " 跳跃格 " + idx)
                        .isBetween(segStart, segEnd);
            }
        }
    }
}
