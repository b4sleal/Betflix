package com.example.betflix.games.BlackJack.state;

import android.util.Log;
import com.example.betflix.Betflix;
import com.example.betflix.games.BlackJack.model.Card;
import com.example.betflix.games.BlackJack.model.GameEngine;
import com.example.betflix.games.BlackJack.model.Hand;

/**
 * Player's turn to make decisions
 */
public class PlayerTurnState extends GameState {
    private static final String TAG = "BlackjackGame";
    
    @Override
    public void onEnter(GameEngine engine) {
        Log.d(TAG, "=== PLAYER'S TURN ===");
        engine.enableActions(true);
        
        // Update message based on which hand is active
        if (engine.hasSplit()) {
            String handLabel = engine.isPlayingSplitHand() ? "Second hand" : "First hand";
            Log.d(TAG, "Playing split hand: " + handLabel);
            engine.updateMessage(handLabel + " - Hit or Stand?");
        } else {
            engine.updateMessage("Your turn - Hit or Stand?");
        }
        
        Hand activeHand = engine.getActivePlayerHand();
        Log.d(TAG, "Active hand value: " + activeHand.calculateValue() + " | Cards: " + activeHand.getCardCount());
        
        // Enable surrender only on initial 2-card hand (late surrender), no surrender after split
        boolean canSurrender = engine.getPlayerHand().getCardCount() == 2 && !engine.hasSplit();
        engine.setCanSurrender(canSurrender);
        engine.getListener().onSurrenderEnabled(engine.canSurrender());
        Log.d(TAG, "Can surrender: " + engine.canSurrender());
        
        // Enable split if applicable
        boolean canSplit = engine.canSplit();
        engine.getListener().onSplitEnabled(canSplit);
        Log.d(TAG, "Can split: " + canSplit);
        Log.d(TAG, "Can double: " + engine.canDouble());
    }
    
    @Override
    public void onExit(GameEngine engine) {
        engine.enableActions(false);
        engine.setCanSurrender(false);
        engine.getListener().onSurrenderEnabled(false);
        engine.getListener().onSplitEnabled(false);
    }
    
    @Override
    public void onPlayerHit(GameEngine engine) {
        Log.d(TAG, "=== PLAYER HIT ===");
        // Disable surrender and split after first action
        engine.setCanSurrender(false);
        engine.getListener().onSurrenderEnabled(false);
        engine.getListener().onSplitEnabled(false);
        
        // Determine which hand we're dealing to
        int handIndex = engine.isPlayingSplitHand() ? 1 : 0;
        Log.d(TAG, "Hitting on hand index: " + handIndex);
        
        // Deal to active hand (main or split)
        Card card;
        if (engine.isPlayingSplitHand()) {
            card = engine.dealCardToSplitHand(true);
        } else {
            card = engine.dealCardToPlayer(true);
        }
        Log.d(TAG, "Player draws: " + card.toString());
        engine.getListener().onCardDealt(card, true, true, handIndex);
        
        // Update hand value display after card is dealt
        engine.postDelayed(() -> engine.updateHandValues(true), 300);
        
        // Check for bust after animation
        engine.postDelayed(() -> {
            Hand activeHand = engine.getActivePlayerHand();
            if (activeHand.isBusted()) {
                // Check if there's a split hand to play
                if (!engine.isPlayingSplitHand() && engine.hasSplit()) {
                    // First hand busted, move to second hand
                    engine.updateMessage("First hand busts! Playing second hand...");
                    engine.postDelayed(() -> {
                        engine.setPlayingSplitHand(true);
                        engine.setState(new PlayerTurnState()); // Re-enter for second hand
                    }, 500);
                } else {
                    // No more hands or split hand busted - check results
                    handleAllHandsComplete(engine);
                }
            } else if (activeHand.calculateValue() == 21) {
                // Auto-stand on 21
                handleStand(engine);
            }
        }, 350);
    }
    
    @Override
    public void onPlayerStand(GameEngine engine) {
        Log.d(TAG, "=== PLAYER STAND ===");
        Log.d(TAG, "Standing with hand value: " + engine.getActivePlayerHand().calculateValue());
        handleStand(engine);
    }
    
    /**
     * Handle standing - move to next hand or dealer's turn
     */
    private void handleStand(GameEngine engine) {
        if (!engine.isPlayingSplitHand() && engine.hasSplit()) {
            Log.d(TAG, "First hand complete, moving to split hand");
            // First hand done, move to second (split) hand
            engine.updateMessage("Playing second hand...");
            engine.postDelayed(() -> {
                engine.setPlayingSplitHand(true);
                engine.setState(new PlayerTurnState());
            }, 300);
        } else {
            // All hands done, dealer's turn
            Log.d(TAG, "All player hands complete, dealer's turn");
            engine.setState(new DealerTurnState());
        }
    }
    
    /**
     * Handle when all player hands are complete (both busted or done)
     */
    private void handleAllHandsComplete(GameEngine engine) {
        // Check if both hands busted
        boolean firstBusted = engine.getPlayerHand().isBusted();
        boolean secondBusted = !engine.hasSplit() || engine.getSplitHand().isBusted();
        
        if (firstBusted && secondBusted) {
            // All hands busted
            engine.flipDealerHoleCard();
            engine.postDelayed(() -> {
                engine.setState(new GameOverState(false, "Bust! You lose."));
            }, 500);
        } else {
            // At least one hand survived, go to dealer
            engine.setState(new DealerTurnState());
        }
    }
    
    @Override
    public void onPlayerDouble(GameEngine engine) {
        Log.d(TAG, "=== PLAYER DOUBLE ===");
        // Double After Split (DAS) allowed - check active hand
        Hand activeHand = engine.getActivePlayerHand();
        boolean isPlayingSplit = engine.isPlayingSplitHand();
        
        Log.d(TAG, "Active hand cards: " + activeHand.getCardCount() + " | Playing split: " + isPlayingSplit);
        
        // Double only allowed on 2-card hand
        if (activeHand.getCardCount() != 2 || !engine.canDouble()) {
            Log.d(TAG, "Double NOT allowed - cards: " + activeHand.getCardCount() + " | canDouble: " + engine.canDouble());
            return;
        }
        
        int doubleAmount;
        if (isPlayingSplit) {
            // Doubling on split hand - use split bet
            doubleAmount = engine.getSplitBet();
            Log.d(TAG, "DOUBLE AFTER SPLIT (DAS) - Split hand, doubling $" + doubleAmount);
            engine.doubleSplitBet();
        } else if (engine.hasSplit()) {
            // Doubling on first hand after split - use original bet
            doubleAmount = engine.getCurrentBet();
            Log.d(TAG, "DOUBLE AFTER SPLIT (DAS) - First hand, doubling $" + doubleAmount);
            engine.doubleBet();
        } else {
            // Normal double (no split)
            doubleAmount = engine.getCurrentBet();
            Log.d(TAG, "Normal DOUBLE - doubling $" + doubleAmount);
            engine.doubleBet();
        }
        
        // Deduct the additional bet amount
        Log.d(TAG, "Raising wager by $" + doubleAmount);
        Betflix.transaction().raiseWager(doubleAmount, "Blackjack");
        
        // Deal one card to active hand
        Card card;
        int handIndex;
        if (isPlayingSplit) {
            card = engine.dealCardToSplitHand(true);
            handIndex = 1;
        } else {
            card = engine.dealCardToPlayer(true);
            handIndex = 0;
        }
        Log.d(TAG, "Double draw: " + card.toString() + " | New hand value: " + activeHand.calculateValue());
        engine.getListener().onCardDealt(card, true, true, handIndex);
        
        // Update hand value display after card is dealt
        engine.postDelayed(() -> engine.updateHandValues(true), 300);
        
        // After double, check result
        engine.postDelayed(() -> {
            if (activeHand.isBusted()) {
                if (!isPlayingSplit && engine.hasSplit()) {
                    // First hand busted after double, move to split hand
                    engine.updateMessage("First hand busts! Playing second hand...");
                    engine.postDelayed(() -> {
                        engine.setPlayingSplitHand(true);
                        engine.setState(new PlayerTurnState());
                    }, 500);
                } else {
                    // Check if all hands done
                    handleAllHandsComplete(engine);
                }
            } else {
                // Double = stand after one card
                handleStand(engine);
            }
        }, 350);
    }
    
    @Override
    public void onPlayerSurrender(GameEngine engine) {
        Log.d(TAG, "=== PLAYER SURRENDER ===");
        // Late surrender - only valid on initial 2-card hand
        if (engine.canSurrender()) {
            int bet = engine.getCurrentBet();
            int halfBet = bet / 2;
            
            Log.d(TAG, "LATE SURRENDER - Total bet: $" + bet + " | Losing half: $" + halfBet);
            Log.d(TAG, "Player hand value: " + engine.getPlayerHand().calculateValue());
            
            // Flip dealer's hole card to reveal
            engine.flipDealerHoleCard();
            
            // Surrender: Player loses half their bet (wager system tracks bets, lose() settles them)
            engine.postDelayed(() -> {
                Betflix.transaction().lose(halfBet, "Blackjack");
                engine.setState(new GameOverState(false, "Surrendered - Half bet returned", false, true));
            }, 500);
        }
    }
    
    @Override
    public void onPlayerSplit(GameEngine engine) {
        Log.d(TAG, "=== PLAYER SPLIT ===");
        if (!engine.canSplit()) {
            Log.d(TAG, "Split NOT allowed");
            return;
        }
        
        int originalBet = engine.getCurrentBet();
        Log.d(TAG, "SPLIT PAIRS - Original bet: $" + originalBet + " | Additional bet: $" + originalBet);
        Log.d(TAG, "Player hand cards before split: " + engine.getPlayerHand().getCards().toString());
        
        // Deduct additional bet for the split hand
        Betflix.transaction().raiseWager(originalBet, "Blackjack");
        engine.setSplitBet(originalBet);
        
        // Perform the split
        engine.performSplit();
        
        // Notify listener of split
        engine.getListener().onPlayerSplit();
        
        // Disable split button after splitting
        engine.getListener().onSplitEnabled(false);
        
        // Deal one card to each hand
        engine.postDelayed(() -> {
            // Deal to first hand
            Card card1 = engine.dealCardToPlayer(true);
            engine.getListener().onCardDealt(card1, true, true, 0);
            
            engine.postDelayed(() -> {
                // Deal to split hand
                Card card2 = engine.dealCardToSplitHand(true);
                engine.getListener().onCardDealt(card2, true, true, 1);
                
                // Update hand values
                engine.postDelayed(() -> {
                    engine.updateHandValues(true);
                    engine.updateMessage("First hand - Hit or Stand?");
                }, 200);
            }, 300);
        }, 300);
    }
    
    @Override
    public String getStateName() {
        return "PlayerTurn";
    }
}
