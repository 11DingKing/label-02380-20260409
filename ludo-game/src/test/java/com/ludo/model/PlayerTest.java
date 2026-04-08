package com.ludo.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerTest {

    @Test
    void newPlayer_shouldHave4PiecesInBase() {
        Player player = new Player(0);
        assertThat(player.getPieces()).hasSize(4);
        for (Piece p : player.getPieces()) {
            assertThat(p.getState()).isEqualTo(Piece.State.IN_BASE);
            assertThat(p.getColorIndex()).isEqualTo(0);
        }
    }

    @Test
    void getName_shouldReturnColorName() {
        assertThat(new Player(0).getName()).isEqualTo("红方");
        assertThat(new Player(1).getName()).isEqualTo("黄方");
        assertThat(new Player(2).getName()).isEqualTo("蓝方");
        assertThat(new Player(3).getName()).isEqualTo("绿方");
    }

    @Test
    void isFinished_initiallyFalse() {
        Player player = new Player(0);
        assertThat(player.isFinished()).isFalse();
    }

    @Test
    void checkFinished_allFinished_shouldReturnTrue() {
        Player player = new Player(0);
        for (Piece p : player.getPieces()) {
            p.setState(Piece.State.FINISHED);
        }
        assertThat(player.checkFinished()).isTrue();
        assertThat(player.isFinished()).isTrue();
    }

    @Test
    void checkFinished_notAllFinished_shouldReturnFalse() {
        Player player = new Player(0);
        player.getPiece(0).setState(Piece.State.FINISHED);
        player.getPiece(1).setState(Piece.State.FINISHED);
        player.getPiece(2).setState(Piece.State.FINISHED);
        // piece 3 still in base
        assertThat(player.checkFinished()).isFalse();
        assertThat(player.isFinished()).isFalse();
    }

    @Test
    void hasMovablePiece_noneOnTrack_shouldReturnFalse() {
        Player player = new Player(0);
        assertThat(player.hasMovablePiece()).isFalse();
    }

    @Test
    void hasMovablePiece_oneOnTrack_shouldReturnTrue() {
        Player player = new Player(0);
        player.getPiece(0).setState(Piece.State.ON_TRACK);
        player.getPiece(0).setTrackPosition(5);
        assertThat(player.hasMovablePiece()).isTrue();
    }

    @Test
    void hasMovablePiece_oneInHome_shouldReturnTrue() {
        Player player = new Player(0);
        player.getPiece(0).setState(Piece.State.IN_HOME);
        player.getPiece(0).setHomePosition(2);
        assertThat(player.hasMovablePiece()).isTrue();
    }

    @Test
    void hasPieceInBase_initially_shouldReturnTrue() {
        Player player = new Player(0);
        assertThat(player.hasPieceInBase()).isTrue();
    }

    @Test
    void hasPieceInBase_allOnTrack_shouldReturnFalse() {
        Player player = new Player(0);
        for (Piece p : player.getPieces()) {
            p.setState(Piece.State.ON_TRACK);
            p.setTrackPosition(0);
        }
        assertThat(player.hasPieceInBase()).isFalse();
    }
}
