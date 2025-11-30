package com.example.betflix.games.BlackJack.state;

import com.example.betflix.Betflix;
import com.example.betflix.games.BlackJack.model.GameEngine;
import com.example.betflix.ui.wallet.WalletManager;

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
        
        // SCORE SETTLEMENT LOGIC:
        // - Initial bet was ALREADY deducted in DealingState when dealing started
        // - If player doubled, the extra bet was ALREADY deducted in PlayerTurnState
        // - Now we only ADD back winnings based on the outcome

        int betAmount = engine.getCurrentBet();
        
//        if (isPush) {
//            // Push - return the entire bet (player gets their money back)
////            engine.addToScore(betAmount);
//            Betflix.transaction().win(betAmount, "Blackjack");
//        } else

        if (playerWon) {
            if (message.contains("Blackjack")) {
                // Blackjack pays 3:2 - return bet + win 1.5x
                // Player gets back: bet + (bet * 1.5) = bet * 2.5
//                engine.addToScore(betAmount + (int)(betAmount * 1.5));
                Betflix.transaction().win(betAmount +  (int) (betAmount * 1.5), "Blackjack");
            } else {
                // Regular win pays 1:1 - return bet + win equal amount
                // Player gets back: bet + bet = bet * 2
//                engine.addToScore(betAmount * 2);
                Betflix.transaction().win(betAmount * 2, "Blackjack");
            }
        } else {
            Betflix.transaction().lose(betAmount, "Blackjack");
        }

        // If player lost: bet was already deducted, no change needed
        
        // Clear cards after showing result for a moment, then enable new round
        engine.postDelayed(() -> {
            engine.clearHands(); // Clear cards from table
            engine.updateMessage("Place your bet and tap Deal");
        }, 1500);
        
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
