package com.ludo.ai;

import com.ludo.model.Piece;
import com.ludo.model.Player;

import java.util.List;

/**
 * AI策略接口
 */
public interface AIStrategy {
    /**
     * 从可移动棋子中选择一个
     * @param movablePieces 可移动的棋子列表
     * @param currentPlayer 当前玩家
     * @param allPlayers 所有玩家
     * @param diceValue 骰子值
     * @return 选择的棋子
     */
    Piece selectPiece(List<Piece> movablePieces, Player currentPlayer, Player[] allPlayers, int diceValue);
}
