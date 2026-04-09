package com.ludo.ai;

import com.ludo.model.Piece;
import com.ludo.model.Player;

import java.util.List;

/**
 * AI控制器：管理AI的决策和执行
 */
public class AIController {
    private final EasyAIStrategy easyStrategy = new EasyAIStrategy();
    private final HardAIStrategy hardStrategy = new HardAIStrategy();

    /**
     * 根据玩家类型选择棋子
     */
    public Piece selectPiece(Player player, List<Piece> movablePieces, Player[] allPlayers, int diceValue) {
        if (player.isEasyAI()) {
            return easyStrategy.selectPiece(movablePieces, player, allPlayers, diceValue);
        } else if (player.isHardAI()) {
            return hardStrategy.selectPiece(movablePieces, player, allPlayers, diceValue);
        }
        return null;
    }
}
