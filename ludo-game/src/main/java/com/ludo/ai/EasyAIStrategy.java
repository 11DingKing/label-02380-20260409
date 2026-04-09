package com.ludo.ai;

import com.ludo.model.Piece;
import com.ludo.model.Player;

import java.util.List;
import java.util.Random;

/**
 * 简单AI策略：随机选择可移动的棋子
 */
public class EasyAIStrategy implements AIStrategy {
    private final Random random = new Random();

    @Override
    public Piece selectPiece(List<Piece> movablePieces, Player currentPlayer, Player[] allPlayers, int diceValue) {
        if (movablePieces.isEmpty()) {
            return null;
        }
        int index = random.nextInt(movablePieces.size());
        return movablePieces.get(index);
    }
}
