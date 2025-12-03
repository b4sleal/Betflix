package com.example.betflix.games.BlackJack.state;

import android.util.Log;
import com.example.betflix.Betflix;
import com.example.betflix.games.BlackJack.model.GameEngine;

/**
 * Insurance bet state - offered when dealer shows an Ace
 * Player can bet up to half their original wager that dealer has blackjack
 * Insurance pays 2:1 if dealer has blackjack
 */
public class InsuranceState extends GameState {
    private static final String TAG = "BlackjackGame";
    
    private final boolean playerHasBlackjack;
    private final boolean dealerHasBlackjack;
    
    public InsuranceState(boolean playerHasBlackjack, boolean dealerHasBlackjack) {
        this.playerHasBlackjack = playerHasBlackjack;
        this.dealerHasBlackjack = dealerHasBlackjack;
        Log.d(TAG, "=== INSURANCE STATE CREATED ===");
        Log.d(TAG, "Player has blackjack: " + playerHasBlackjack + " | Dealer has blackjack: " + dealerHasBlackjack);
    }
    
    @Override
    public void onEnter(GameEngine engine) {
        Log.d(TAG, "=== INSURANCE OFFERED ===");
        engine.enableActions(false);
        engine.enableBetting(false);
        
        int insuranceAmount = engine.getCurrentBet() / 2;
        Log.d(TAG, "Insurance cost: $" + insuranceAmount + " | Current bet: $" + engine.getCurrentBet());
        Log.d(TAG, "Player balance: $" + Betflix.wallet().getBalance() + " | Can afford: " + (Betflix.wallet().getBalance() >= insuranceAmount));
        engine.updateMessage("Insurance? (Cost: $" + insuranceAmount + ")");
        
        // Signal UI to show insurance prompt
        engine.getListener().onInsuranceOffered(insuranceAmount);
    }
    
    @Override
    public void onExit(GameEngine engine) {
        // Nothing to clean up
    }
    
    /**
     * Player accepts insurance bet
     */
    @Override
    public void onInsuranceAccepted(GameEngine engine) {
        Log.d(TAG, "=== INSURANCE ACCEPTED ===");
        int insuranceBet = engine.getCurrentBet() / 2;
        
        // Check if player can afford insurance
        if (Betflix.wallet().getBalance() < insuranceBet) {
            Log.d(TAG, "Insurance declined - insufficient funds (need $" + insuranceBet + ", have $" + Betflix.wallet().getBalance() + ")");
            onInsuranceDeclined(engine);
            return;
        }
        
        // Deduct insurance bet
        engine.setInsuranceBet(insuranceBet);
        Betflix.transaction().wager(insuranceBet, "Blackjack Insurance");
        Log.d(TAG, "Insurance bet placed: $" + insuranceBet + " | New balance: $" + Betflix.wallet().getBalance());
        
        resolveInsurance(engine);
    }
    
    /**
     * Player declines insurance bet
     */
    @Override
    public void onInsuranceDeclined(GameEngine engine) {
        Log.d(TAG, "=== INSURANCE DECLINED ===");
        engine.setInsuranceBet(0);
        resolveInsurance(engine);
    }
    
    /**
     * Resolve the insurance outcome and continue game
     */
    private void resolveInsurance(GameEngine engine) {
        Log.d(TAG, "=== RESOLVING INSURANCE ===");
        int insuranceBet = engine.getInsuranceBet();
        Log.d(TAG, "Insurance bet: $" + insuranceBet + " | Dealer has blackjack: " + dealerHasBlackjack);
        
        if (dealerHasBlackjack) {
            Log.d(TAG, "DEALER HAS BLACKJACK!");
            // Dealer has blackjack - reveal hole card
            engine.flipDealerHoleCard();
            
            engine.postDelayed(() -> {
                if (insuranceBet > 0) {
                    // Insurance pays 2:1
                    int insurancePayout = insuranceBet * 2;
                    Betflix.transaction().win(insurancePayout, "Blackjack Insurance");
                    Log.d(TAG, "Insurance WINS! Payout: $" + insurancePayout + " (2:1 on $" + insuranceBet + ")");
                }
                
                if (playerHasBlackjack) {
                    Log.d(TAG, "Both have blackjack - PUSH on main bet");
                    // Both have blackjack - Push on main bet, insurance pays
                    engine.setState(new GameOverState(false, "Push - Both have Blackjack!", true));
                } else {
                    Log.d(TAG, "Player loses main bet, insurance " + (insuranceBet > 0 ? "paid" : "not taken"));
                    // Player loses main bet (already deducted), but insurance paid
                    String message = insuranceBet > 0 
                        ? "Dealer Blackjack! Insurance pays." 
                        : "Dealer has Blackjack!";
                    engine.setState(new GameOverState(false, message));
                }
            }, 500);
        } else {
            Log.d(TAG, "Dealer does NOT have blackjack");
            // Dealer doesn't have blackjack - insurance is lost
            if (insuranceBet > 0) {
                Log.d(TAG, "Insurance LOST: $" + insuranceBet);
                // Insurance bet already deducted, no payout
            }
            
            if (playerHasBlackjack) {
                Log.d(TAG, "Player has BLACKJACK! Dealer doesn't - Player wins");
                // Player has blackjack, dealer doesn't - flip and win
                engine.flipDealerHoleCard();
                engine.postDelayed(() -> {
                    engine.setState(new GameOverState(true, "Blackjack!"));
                }, 500);
            } else {
                Log.d(TAG, "No blackjacks - continuing to player's turn");
                // Continue to player's turn
                engine.updateMessage("No dealer blackjack. Your turn.");
                engine.postDelayed(() -> {
                    engine.setState(new PlayerTurnState());
                }, 300);
            }
        }
    }
    
    @Override
    public String getStateName() {
        return "Insurance";
    }
}
