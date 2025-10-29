package com.example.betflix.games.BlackJack.state;

import com.example.betflix.games.BlackJack.model.GameEngine;
import com.example.betflix.games.Common;

/**
 * Game over state - handle win/loss and prepare for next round
 */
public class GameOverState extends GameState {
    private final boolean playerWon;
    private final String message;
    private final boolean isPush;
    
    public GameOverState(boolean playerWon, String message) {
        this(playerWon, message, false);
    }
    
    public GameOverState(boolean playerWon, String message, boolean isPush) {
        this.playerWon = playerWon;
        this.message = message;
        this.isPush = isPush;
    }
    
    @Override
    public void onEnter(GameEngine engine) {
        engine.updateMessage(message);
        engine.enableActions(false);
        
        // FIX: Bet was already deducted in DealingState
        // Now we ADD back winnings (bet was already taken)
        int betAmount = engine.getCurrentBet();
        
        if (isPush) {
            // Push - return the bet (add it back)
            Common.SCORE += betAmount;
        } else if (playerWon) {
            if (message.contains("Blackjack")) {
                // Blackjack pays 3:2 - return bet + win 1.5x
                Common.SCORE += betAmount + (int)(betAmount * 1.5);
            } else {
                // Regular win pays 1:1 - return bet + win equal amount
                Common.SCORE += betAmount * 2;
            }
        }
        // If player lost: bet was already deducted, no change needed
        
        engine.updateScoreDisplay();
        
        // Enable new round after delay
        engine.postDelayed(() -> {
            engine.setState(new BettingState());
        }, 2000);
    }
    
    @Override
    public void onExit(GameEngine engine) {
        // Reset bet for new round
        engine.resetBet();
    }
    
    @Override
    public String getStateName() {
        return "GameOver";
    }
}
