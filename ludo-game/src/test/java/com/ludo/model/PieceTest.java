package com.ludo.model;

import com.ludo.util.Constants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class PieceTest {

    @Test
    void newPiece_shouldBeInBase() {
        Piece piece = new Piece(0, 0);
        assertThat(piece.getState()).isEqualTo(Piece.State.IN_BASE);
        assertThat(piece.getTrackPosition()).isEqualTo(-1);
        assertThat(piece.getHomePosition()).isEqualTo(-1);
        assertThat(piece.getColorIndex()).isEqualTo(0);
        assertThat(piece.getPieceIndex()).isEqualTo(0);
    }

    @Test
    void getStepsFromStart_inBase_shouldReturnNegative() {
        Piece piece = new Piece(0, 0);
        assertThat(piece.getStepsFromStart()).isEqualTo(-1);
    }

    @Test
    void getStepsFromStart_finished_shouldReturnNegative() {
        Piece piece = new Piece(0, 0);
        piece.setState(Piece.State.FINISHED);
        assertThat(piece.getStepsFromStart()).isEqualTo(-1);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, 0",   // 红色在起飞点 index=0，走了0步
        "0, 5, 5",   // 红色在 index=5，走了5步
        "0, 51, 51", // 红色在 index=51，走了51步
        "1, 13, 0",  // 黄色在起飞点 index=13，走了0步
        "1, 20, 7",  // 黄色在 index=20，走了7步
        "1, 12, 51", // 黄色在 index=12，走了51步（绕了一圈）
        "2, 26, 0",  // 蓝色在起飞点
        "2, 25, 51", // 蓝色在 index=25，走了51步
        "3, 39, 0",  // 绿色在起飞点
        "3, 38, 51", // 绿色在 index=38，走了51步
    })
    void getStepsFromStart_onTrack(int color, int trackPos, int expectedSteps) {
        Piece piece = new Piece(color, 0);
        piece.setState(Piece.State.ON_TRACK);
        piece.setTrackPosition(trackPos);
        assertThat(piece.getStepsFromStart()).isEqualTo(expectedSteps);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, 52",  // 红色终点通道第0格 = 走了52步
        "0, 5, 57",  // 红色终点通道第5格 = 走了57步
        "1, 3, 55",  // 黄色终点通道第3格
    })
    void getStepsFromStart_inHome(int color, int homePos, int expectedSteps) {
        Piece piece = new Piece(color, 0);
        piece.setState(Piece.State.IN_HOME);
        piece.setHomePosition(homePos);
        assertThat(piece.getStepsFromStart()).isEqualTo(expectedSteps);
    }

    @Test
    void sendToBase_shouldResetState() {
        Piece piece = new Piece(1, 2);
        piece.setState(Piece.State.ON_TRACK);
        piece.setTrackPosition(20);

        piece.sendToBase();

        assertThat(piece.getState()).isEqualTo(Piece.State.IN_BASE);
        assertThat(piece.getTrackPosition()).isEqualTo(-1);
        assertThat(piece.getHomePosition()).isEqualTo(-1);
    }

    @Test
    void toString_shouldContainColorAndIndex() {
        Piece piece = new Piece(2, 3);
        assertThat(piece.toString()).contains("蓝方").contains("4");
    }
}
