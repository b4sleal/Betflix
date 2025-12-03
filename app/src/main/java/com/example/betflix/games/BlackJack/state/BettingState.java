package com.example.betflix.games.BlackJack.state;

import android.util.Log;
import com.example.betflix.Betflix;
import com.example.betflix.games.BlackJack.model.GameEngine;

/**
 * Initial state - waiting for player to place bet and deal
 */
public class BettingState extends GameState {
    private static final String TAG = "BlackjackGame";
    
    @Override
    public void onEnter(GameEngine engine) {
        Log.d(TAG, "========================================");
        Log.d(TAG, "=== BETTING STATE ===");
        Log.d(TAG, "Current balance: $" + Betflix.wallet().getBalance());
        engine.enableBetting(true);
        engine.enableActions(false);
        engine.updateMessage("Place your bet and tap Deal");
    }
    
    @Override
    public void onExit(GameEngine engine) {
        engine.enableBetting(false);
    }
    
    @Override
    public void onDeal(GameEngine engine) {
        if (engine.getCurrentBet() > 0) {
            Log.d(TAG, "DEAL pressed - Bet: $" + engine.getCurrentBet());
            engine.setState(new DealingState());
        } else {
            Log.d(TAG, "DEAL pressed but bet is 0 - ignored");
        }
    }
    
    @Override
    public String getStateName() {
        return "Betting";
    }
}
