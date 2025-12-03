package com.example.betflix.games.BlackJack.state;

import android.util.Log;
import com.example.betflix.Betflix;
import com.example.betflix.games.BlackJack.model.GameEngine;
import com.example.betflix.ui.profile.ProfileManager;
import com.example.betflix.ui.wallet.WalletManager;

/**
 * Game over state - handle win/loss and prepare for next round
 */
public class GameOverState extends GameState {
    private final boolean playerWon;
    private final String message;
    private final boolean isPush;
    private final boolean isSurrender;
    
    public GameOverState(boolean playerWon, String message) {
        this(playerWon, message, false, false);
    }
    
    public GameOverState(boolean playerWon, String message, boolean isPush) {
        this(playerWon, message, isPush, false);
    }
    
    public GameOverState(boolean playerWon, String message, boolean isPush, boolean isSurrender) {
        this.playerWon = playerWon;
        this.message = message;
        this.isPush = isPush;
        this.isSurrender = isSurrender;
    }
    
    @Override
    public void onEnter(GameEngine engine) {
        engine.updateMessage(message);
        engine.enableActions(false);
        
        // SCORE SETTLEMENT LOGIC:
        // - Wagers are recorded in DealingState and PlayerTurnState (for doubles)
        // - Now we settle the outcome: win adds money, lose deducts money, push is neutral

        int betAmount = engine.getCurrentBet();
        long balanceBefore = Betflix.wallet().getBalance();
        Log.d("BlackjackGame", "=== GAME OVER ===");
        Log.d("BlackjackGame", "Result: " + message + " | playerWon=" + playerWon + " | isPush=" + isPush + " | isSurrender=" + isSurrender);
        Log.d("BlackjackGame", "Bet amount: $" + betAmount + " | Balance BEFORE: $" + balanceBefore);
        
        if (isSurrender) {
            // Surrender - player already lost half bet via lose() call in PlayerTurnState
            // Wager was already settled there, nothing more to do here
            Log.d("BlackjackGame", "ACTION: Surrender - half bet already deducted in PlayerTurnState");
        } else if (isPush) {
            // Push - no money changes hands, wagers are cancelled
            // Clear wagers without any balance change
            Log.d("BlackjackGame", "ACTION: Push - clearing wagers with 0 win");
            Betflix.transaction().win(0, "Blackjack"); // This clears wagers with zero win
        } else if (playerWon) {
            if (message.contains("Blackjack")) {
                // Blackjack pays 3:2 - player wins 1.5x their bet as profit
                // Net gain = bet * 1.5 (original bet + 50% bonus)
                int winAmount = betAmount + (int)(betAmount * 1.5);
                Log.d("BlackjackGame", "ACTION: Blackjack WIN - adding $" + winAmount);
                Betflix.transaction().win(winAmount, "Blackjack");
            } else {
                // Regular win pays 1:1 - player wins equal to their bet as profit
                // Net gain = bet (original bet returned + bet as winnings)
                Log.d("BlackjackGame", "ACTION: Regular WIN - adding $" + (betAmount * 2));
                Betflix.transaction().win(betAmount * 2, "Blackjack");
            }
        } else {
            // Player lost - deduct the bet amount
            Log.d("BlackjackGame", "ACTION: LOSE - deducting $" + betAmount);
            Betflix.transaction().lose(betAmount, "Blackjack");
        }
        
        long balanceAfter = Betflix.wallet().getBalance();
        Log.d("BlackjackGame", "Balance AFTER: $" + balanceAfter + " | Change: $" + (balanceAfter - balanceBefore));
        
        // Record game result for profile stats (Games Played / Games Won)
        if (!isPush && !isSurrender) {
            int winAmount = playerWon ? (int)(balanceAfter - balanceBefore) : 0;
            Betflix.profile().recordGameResult(playerWon, winAmount);
            Log.d("BlackjackGame", "Profile stats updated - Won: " + playerWon + " | Win Amount: $" + winAmount);
        }
        
        // Update the score display immediately so player sees the result
        engine.updateScoreDisplay();
        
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
