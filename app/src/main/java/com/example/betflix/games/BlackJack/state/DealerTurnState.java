package com.example.betflix.games.BlackJack.state;

import android.util.Log;
import com.example.betflix.games.BlackJack.model.Card;
import com.example.betflix.games.BlackJack.model.GameEngine;

/**
 * Dealer's automated turn
 * Dealer must hit on 16 or less, AND hit on soft 17 (standard Vegas rule)
 * Stands on hard 17 or higher
 */
public class DealerTurnState extends GameState {
    private static final String TAG = "BlackjackGame";
    
    @Override
    public void onEnter(GameEngine engine) {
        Log.d(TAG, "=== DEALER'S TURN ===");
        engine.updateMessage("Dealer's turn...");
        
        // Flip dealer's face-down card
        engine.flipDealerHoleCard();
        Log.d(TAG, "Dealer hole card flipped");
        
        // Update hand values to show full dealer value
        engine.postDelayed(() -> engine.updateHandValues(false), 400);
        
        // Start dealer's automated play after flip animation
        engine.postDelayed(() -> playDealerHand(engine), 500);
    }
    
    private void playDealerHand(GameEngine engine) {
        int dealerValue = engine.getDealerHand().calculateValue();
        boolean isSoft17 = (dealerValue == 17) && engine.getDealerHand().isSoft();
        
        Log.d(TAG, "Dealer hand value: " + dealerValue + " | isSoft: " + engine.getDealerHand().isSoft() + " | isSoft17: " + isSoft17);
        
        // Dealer hits on 16 or less, OR on soft 17 (Ace + 6)
        if (dealerValue < 17 || isSoft17) {
            String reason = isSoft17 ? "SOFT 17 RULE - Dealer must hit" : "Dealer value < 17";
            Log.d(TAG, "Dealer HITS: " + reason);
            Card card = engine.dealCardToDealer(true);
            Log.d(TAG, "Dealer draws: " + card.toString());
            engine.getListener().onCardDealt(card, false, true, 0);
            
            // Update hand value display
            engine.postDelayed(() -> engine.updateHandValues(false), 300);
            
            // Continue after animation
            engine.postDelayed(() -> playDealerHand(engine), 800);
        } else {
            // Dealer stands, determine winner
            Log.d(TAG, "Dealer STANDS at: " + dealerValue);
            engine.postDelayed(() -> determineWinner(engine), 500);
        }
    }
    
    private void determineWinner(GameEngine engine) {
        Log.d(TAG, "=== DETERMINING WINNER ===");
        Log.d(TAG, "Player has split: " + engine.hasSplit());
        
        // Check if player split - need to evaluate both hands
        if (engine.hasSplit()) {
            determineSplitWinner(engine);
        } else {
            determineSingleHandWinner(engine);
        }
    }
    
    /**
     * Determine winner for single hand (no split)
     */
    private void determineSingleHandWinner(GameEngine engine) {
        int playerValue = engine.getPlayerHand().calculateValue();
        int dealerValue = engine.getDealerHand().calculateValue();
        
        Log.d(TAG, "Single Hand Result - Player: " + playerValue + " vs Dealer: " + dealerValue);
        
        boolean playerWins;
        String message;
        boolean isPush = false;
        
        if (dealerValue > 21) {
            playerWins = true;
            message = "Dealer busts! You win!";
        } else if (playerValue > dealerValue) {
            playerWins = true;
            message = "You win!";
        } else if (playerValue < dealerValue) {
            playerWins = false;
            message = "Dealer wins.";
        } else {
            playerWins = false;
            message = "Push (Tie)";
            isPush = true;
        }
        
        Log.d(TAG, "Single Hand Outcome: " + message + " | playerWins=" + playerWins + " | isPush=" + isPush);
        engine.setState(new GameOverState(playerWins, message, isPush));
    }
    
    /**
     * Determine winner when player has split hands
     * Each hand is evaluated separately against dealer
     */
    private void determineSplitWinner(GameEngine engine) {
        Log.d(TAG, "=== SPLIT HAND EVALUATION ===");
        int dealerValue = engine.getDealerHand().calculateValue();
        boolean dealerBusted = dealerValue > 21;
        Log.d(TAG, "Dealer final value: " + dealerValue + " | Busted: " + dealerBusted);
        
        int hand1Value = engine.getPlayerHand().calculateValue();
        int hand2Value = engine.getSplitHand().calculateValue();
        boolean hand1Busted = hand1Value > 21;
        boolean hand2Busted = hand2Value > 21;
        
        Log.d(TAG, "Hand 1 value: " + hand1Value + " | Busted: " + hand1Busted);
        Log.d(TAG, "Hand 2 value: " + hand2Value + " | Busted: " + hand2Busted);
        
        int bet1 = engine.getCurrentBet();
        int bet2 = engine.getSplitBet();
        Log.d(TAG, "Bet 1: $" + bet1 + " | Bet 2: $" + bet2);
        
        // Evaluate first hand
        int hand1Result = 0; // -1 = lose, 0 = push, 1 = win
        if (hand1Busted) {
            hand1Result = -1;
        } else if (dealerBusted) {
            hand1Result = 1;
        } else if (hand1Value > dealerValue) {
            hand1Result = 1;
        } else if (hand1Value < dealerValue) {
            hand1Result = -1;
        } else {
            hand1Result = 0; // Push
        }
        
        // Evaluate second hand
        int hand2Result = 0;
        if (hand2Busted) {
            hand2Result = -1;
        } else if (dealerBusted) {
            hand2Result = 1;
        } else if (hand2Value > dealerValue) {
            hand2Result = 1;
        } else if (hand2Value < dealerValue) {
            hand2Result = -1;
        } else {
            hand2Result = 0; // Push
        }
        
        // Build result message and calculate net result
        StringBuilder message = new StringBuilder();
        int totalWins = 0;
        int totalPushes = 0;
        
        // Hand 1 result
        if (hand1Result == 1) {
            message.append("Hand 1: WIN!");
            totalWins++;
        } else if (hand1Result == 0) {
            message.append("Hand 1: Push");
            totalPushes++;
        } else {
            message.append("Hand 1: Lose");
        }
        
        message.append(" | ");
        
        // Hand 2 result
        if (hand2Result == 1) {
            message.append("Hand 2: WIN!");
            totalWins++;
        } else if (hand2Result == 0) {
            message.append("Hand 2: Push");
            totalPushes++;
        } else {
            message.append("Hand 2: Lose");
        }
        
        // Determine overall outcome
        boolean overallWin = totalWins > 0;
        boolean allPush = (totalWins == 0 && totalPushes == 2);
        
        Log.d(TAG, "Split Results - Hand1: " + hand1Result + " | Hand2: " + hand2Result);
        Log.d(TAG, "Split Message: " + message.toString());
        
        // Use SplitGameOverState with both results
        engine.setState(new SplitGameOverState(
            hand1Result, hand2Result, 
            bet1, bet2,
            message.toString()
        ));
    }
    
    @Override
    public void onExit(GameEngine engine) {
        // Nothing to clean up
    }
    
    @Override
    public String getStateName() {
        return "DealerTurn";
    }
}
