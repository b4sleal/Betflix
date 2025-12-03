package com.example.betflix.games.BlackJack.state;

import android.util.Log;
import com.example.betflix.Betflix;
import com.example.betflix.games.BlackJack.model.GameEngine;

/**
 * Game over state specifically for split hands.
 * Handles payouts for both hands independently.
 * Result codes: -1 = lose, 0 = push, 1 = win
 */
public class SplitGameOverState extends GameState {
    private static final String TAG = "BlackjackGame";
    
    private final int hand1Result;  // -1, 0, or 1
    private final int hand2Result;  // -1, 0, or 1
    private final int bet1;
    private final int bet2;
    private final String message;
    
    public SplitGameOverState(int hand1Result, int hand2Result, int bet1, int bet2, String message) {
        this.hand1Result = hand1Result;
        this.hand2Result = hand2Result;
        this.bet1 = bet1;
        this.bet2 = bet2;
        this.message = message;
    }
    
    @Override
    public void onEnter(GameEngine engine) {
        Log.d(TAG, "========================================");
        Log.d(TAG, "=== SPLIT GAME OVER ===");
        Log.d(TAG, "Hand 1 Result: " + resultToString(hand1Result) + " | Bet: $" + bet1);
        Log.d(TAG, "Hand 2 Result: " + resultToString(hand2Result) + " | Bet: $" + bet2);
        Log.d(TAG, "Message: " + message);
        
        engine.updateMessage(message);
        engine.enableActions(false);
        
        // Process payouts for both hands
        processSplitPayouts(engine);
        
        // Update stats
        updateSplitStats();
        
        // Update the score display immediately
        engine.updateScoreDisplay();
        
        // Clear cards after showing result for a moment, then enable new round
        engine.postDelayed(() -> {
            engine.clearHands();
            engine.updateMessage("Place your bet and tap Deal");
        }, 1500);
        
        engine.postDelayed(() -> {
            engine.setState(new BettingState());
        }, 2000);
    }
    
    private String resultToString(int result) {
        if (result == 1) return "WIN";
        if (result == 0) return "PUSH";
        return "LOSE";
    }
    
    /**
     * Process payouts for split hands.
     * Each hand is evaluated independently against the dealer.
     */
    private void processSplitPayouts(GameEngine engine) {
        int totalPayout = 0;
        int totalLost = 0;
        
        // Hand 1 payout
        if (hand1Result == 1) {
            // Win - get bet back plus winnings (1:1)
            totalPayout += bet1 * 2;
            Log.d(TAG, "Hand 1 WIN: +$" + (bet1 * 2));
        } else if (hand1Result == 0) {
            // Push - get bet back
            totalPayout += bet1;
            Log.d(TAG, "Hand 1 PUSH: +$" + bet1);
        } else {
            // Lose - bet already deducted
            totalLost += bet1;
            Log.d(TAG, "Hand 1 LOSE: -$" + bet1);
        }
        
        // Hand 2 payout
        if (hand2Result == 1) {
            totalPayout += bet2 * 2;
            Log.d(TAG, "Hand 2 WIN: +$" + (bet2 * 2));
        } else if (hand2Result == 0) {
            totalPayout += bet2;
            Log.d(TAG, "Hand 2 PUSH: +$" + bet2);
        } else {
            totalLost += bet2;
            Log.d(TAG, "Hand 2 LOSE: -$" + bet2);
        }
        
        // Apply payouts
        if (totalPayout > 0) {
            Betflix.transaction().win(totalPayout, "Blackjack");
            Log.d(TAG, "Split total payout: $" + totalPayout);
        }
        
        if (totalLost > 0) {
            Betflix.transaction().lose(totalLost, "Blackjack");
            Log.d(TAG, "Split total loss: $" + totalLost);
        }
    }
    
    /**
     * Update statistics for split hands
     */
    private void updateSplitStats() {
        // Each hand counts as a separate game for stats
        // Record hand 1 result
        if (hand1Result == 1) {
            Betflix.profile().recordGameResult(true, bet1);
        } else if (hand1Result == -1) {
            Betflix.profile().recordGameResult(false, 0);
        }
        // Push doesn't count as win or loss
        
        // Record hand 2 result
        if (hand2Result == 1) {
            Betflix.profile().recordGameResult(true, bet2);
        } else if (hand2Result == -1) {
            Betflix.profile().recordGameResult(false, 0);
        }
    }
    
    @Override
    public void onDeal(GameEngine engine) {
        // Clear hands and reset for new round
        engine.clearHands();
        engine.resetBet();
        engine.setState(new BettingState());
    }
    
    @Override
    public void onExit(GameEngine engine) {
        // Nothing to clean up
    }
    
    @Override
    public String getStateName() {
        return "SplitGameOver";
    }
}
