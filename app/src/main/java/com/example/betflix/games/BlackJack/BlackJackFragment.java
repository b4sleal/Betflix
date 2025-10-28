package com.example.betflix.games.BlackJack;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.betflix.R;
import com.example.betflix.games.BlackJack.animation.AnimationController;
import com.example.betflix.games.BlackJack.animation.CardAnimator;
import com.example.betflix.games.BlackJack.animation.ChipAnimator;
import com.example.betflix.games.BlackJack.model.Card;
import com.example.betflix.games.BlackJack.model.GameEngine;
import com.example.betflix.games.BlackJack.state.GameState;
import com.example.betflix.games.BlackJack.views.CardView;
import com.example.betflix.games.Common;

import java.util.ArrayList;
import java.util.List;

/**
 * BlackJack game fragment implementing MVC pattern
 * Manages UI, user input, and coordinates with GameEngine
 */
public class BlackJackFragment extends Fragment implements GameEngine.GameEngineListener {

    // UI Components
    private TextView tvMessage;
    private TextView tvDealerScore;
    private TextView tvCurrentScore;
    private TextView tvCurrentBet;
    private FrameLayout playerCardsContainer;
    private FrameLayout dealerCardsContainer;
    private Button btnHit;
    private Button btnStand;
    private Button btnDouble;
    private Button btnDeal;
    private LinearLayout chipSelector;

    // Game Components
    private GameEngine gameEngine;
    private AnimationController animationController;
    
    // Card tracking
    private List<CardView> playerCardViews;
    private List<CardView> dealerCardViews;
    private CardView dealerHoleCard;
    
    // Card dimensions (cached to avoid recalculation)
    private int cardWidth;
    private int cardHeight;
    private int cardSpacing;
    
    // Betting
    private int[] chipValues = {10, 25, 50, 100, 500};
    private int selectedBet = 0;
    
    // State persistence keys
    private static final String KEY_PLAYER_CARDS = "player_cards";
    private static final String KEY_DEALER_CARDS = "dealer_cards";
    private static final String KEY_CURRENT_BET = "current_bet";
    private static final String KEY_GAME_STATE = "game_state";
    private static final String KEY_SELECTED_BET = "selected_bet";

    public BlackJackFragment() {
        // Required empty public constructor
    }

    public static BlackJackFragment newInstance() {
        return new BlackJackFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_black_jack, container, false);
        
        // Calculate card dimensions once
        calculateCardDimensions();
        
        // Initialize components
        initializeViews(root);
        setupClickListeners();
        initializeGame();
        
        // Restore state if available
        if (savedInstanceState != null) {
            restoreGameState(savedInstanceState);
        }
        
        return root;
    }
    
    /**
     * Calculate card dimensions once to avoid repeated calculations
     * Caches: cardWidth, cardHeight, cardSpacing
     */
    private void calculateCardDimensions() {
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        cardWidth = screenWidth / 4;
        cardHeight = (int)(cardWidth * 1.4f);
        cardSpacing = cardWidth / 3;
    }

    private void initializeViews(View root) {
        // Text views
        tvMessage = root.findViewById(R.id.tv_message);
        tvDealerScore = root.findViewById(R.id.tv_dealer_score);
        tvCurrentScore = root.findViewById(R.id.tv_current_score);
        tvCurrentBet = root.findViewById(R.id.tv_current_bet);
        
        // Containers
        playerCardsContainer = root.findViewById(R.id.player_cards_container);
        dealerCardsContainer = root.findViewById(R.id.dealer_cards_container);
        
        // Buttons
        btnHit = root.findViewById(R.id.btn_hit);
        btnStand = root.findViewById(R.id.btn_stand);
        btnDouble = root.findViewById(R.id.btn_double);
        btnDeal = root.findViewById(R.id.btn_deal);
        chipSelector = root.findViewById(R.id.chip_selector);
        
        // Initialize card lists
        playerCardViews = new ArrayList<>();
        dealerCardViews = new ArrayList<>();
        
        // Setup chip buttons
        setupChipSelector();
    }

    private void setupChipSelector() {
        for (int chipValue : chipValues) {
            Button chipButton = new Button(requireContext());
            chipButton.setText("$" + chipValue);
            chipButton.setOnClickListener(v -> {
                // Add chip selection animation
                ChipAnimator.animateChipSelection(chipButton);
                
                if (Common.SCORE >= chipValue) {
                    selectedBet = chipValue;
                    tvCurrentBet.setText("Bet: $" + selectedBet);
                } else {
                    Toast.makeText(requireContext(), "Insufficient funds", Toast.LENGTH_SHORT).show();
                }
            });
            
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
            );
            params.setMargins(4, 4, 4, 4);
            chipButton.setLayoutParams(params);
            chipSelector.addView(chipButton);
        }
    }

    /**
     * Helper to setup button with animation and action callback
     * Eliminates duplication across 4 button listeners
     */
    private void setupAnimatedButton(Button button, Runnable action) {
        button.setOnClickListener(v -> {
            ChipAnimator.animateButtonPress(button, action);
        });
    }
    
    private void setupClickListeners() {
        setupAnimatedButton(btnHit, () -> gameEngine.playerHit());
        setupAnimatedButton(btnStand, () -> gameEngine.playerStand());
        setupAnimatedButton(btnDouble, () -> gameEngine.playerDouble());
        
        setupAnimatedButton(btnDeal, () -> {
            if (selectedBet > 0) {
                // Validate player has enough funds
                if (Common.SCORE >= selectedBet) {
                    gameEngine.setBet(selectedBet);
                    gameEngine.dealNewRound();
                } else {
                    Toast.makeText(requireContext(), 
                        "Insufficient funds! You have $" + Common.SCORE, 
                        Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(requireContext(), "Please select a bet", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initializeGame() {
        gameEngine = new GameEngine(this);
        animationController = new AnimationController(gameEngine.getMainHandler());
        
        // Update initial score display
        tvCurrentScore.setText("Score: $" + Common.SCORE);
    }

    // GameEngine.GameEngineListener implementation
    @Override
    public void onStateChanged(GameState newState) {
        // State changed - UI updates handled by other callbacks
    }

    @Override
    public void onCardDealt(Card card, boolean isPlayer, boolean faceUp, int delay) {
        animationController.enqueueAnimation(() -> {
            CardView cardView = createCardView(card, faceUp);
            
            if (isPlayer) {
                playerCardViews.add(cardView);
                playerCardsContainer.addView(cardView);
                layoutPlayerCards();
            } else {
                dealerCardViews.add(cardView);
                if (!faceUp) {
                    dealerHoleCard = cardView; // Track hole card for flip
                }
                dealerCardsContainer.addView(cardView);
                layoutDealerCards();
            }
            
            animateCardAppearance(cardView);
            updateScores();
        });
    }

    @Override
    public void onHandsCleared() {
        playerCardsContainer.removeAllViews();
        dealerCardsContainer.removeAllViews();
        playerCardViews.clear();
        dealerCardViews.clear();
        dealerHoleCard = null;
        tvDealerScore.setText("Dealer: 0");
    }

    @Override
    public void onMessageUpdated(String message) {
        tvMessage.setText(message);
    }

    @Override
    public void onActionsEnabled(boolean enabled) {
        btnHit.setEnabled(enabled);
        btnStand.setEnabled(enabled);
        btnDouble.setEnabled(enabled && gameEngine.canDouble());
    }

    @Override
    public void onBettingEnabled(boolean enabled) {
        btnDeal.setEnabled(enabled);
        chipSelector.setVisibility(enabled ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onScoreUpdated(int newScore) {
        tvCurrentScore.setText("Score: $" + newScore);
    }

    @Override
    public void onDealerHoleCardFlipped() {
        if (dealerHoleCard != null) {
            animationController.enqueueAnimation(() -> {
                flipCard(dealerHoleCard, true);
                updateScores();
            });
        }
    }

    // Helper methods
    private CardView createCardView(Card card, boolean faceUp) {
        CardView cardView = new CardView(requireContext());
        cardView.setCard(card);
        cardView.setFaceUp(faceUp);
        
        // Use cached dimensions
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(cardWidth, cardHeight);
        cardView.setLayoutParams(params);
        
        return cardView;
    }

    /**
     * Generic method to layout cards in a container
     * Eliminates duplication between player and dealer card layout
     */
    private void layoutCards(FrameLayout container, List<CardView> cardViews) {
        int startX = (container.getWidth() - 
                     (cardViews.size() * cardSpacing + cardWidth)) / 2;
        
        for (int i = 0; i < cardViews.size(); i++) {
            CardView cardView = cardViews.get(i);
            cardView.setX(startX + (i * cardSpacing));
            cardView.setY(0);
        }
    }
    
    private void layoutPlayerCards() {
        layoutCards(playerCardsContainer, playerCardViews);
    }

    private void layoutDealerCards() {
        layoutCards(dealerCardsContainer, dealerCardViews);
    }

    private void animateCardAppearance(CardView cardView) {
        // Get deck position (upper left corner of screen)
        float deckX = 20f;
        float deckY = 20f;
        
        // Get target position (current cardView position)
        int[] location = new int[2];
        cardView.post(() -> {
            cardView.getLocationOnScreen(location);
            float targetX = cardView.getX();
            float targetY = cardView.getY();
            
            // Use enhanced card dealing animation
            CardAnimator.animateDeal(cardView, deckX, deckY, targetX, targetY, 
                () -> animationController.onAnimationComplete());
        });
    }

    private void flipCard(CardView cardView, boolean faceUp) {
        // Use enhanced 3D flip animation
        CardAnimator.animateFlip(cardView, faceUp, 
            () -> animationController.onAnimationComplete());
    }

    private void updateScores() {
        int playerValue = gameEngine.getPlayerHand().calculateValue();
        
        // Use GameEngine's method to get dealer visible value (respects hole card state)
        boolean holeCardHidden = (dealerHoleCard != null && !dealerHoleCard.isFaceUp());
        int dealerValue = gameEngine.getDealerVisibleValue(holeCardHidden);
        
        tvDealerScore.setText("Dealer: " + dealerValue);
    }

    @Override
    public void onPause() {
        super.onPause();
        if (animationController != null) {
            animationController.cancelAll();
        }
    }
    
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        
        // Save critical game state for restoration
        if (gameEngine != null) {
            // Save player and dealer hands
            outState.putIntArray(KEY_PLAYER_CARDS, gameEngine.getPlayerHand().getCardIds());
            outState.putIntArray(KEY_DEALER_CARDS, gameEngine.getDealerHand().getCardIds());
            
            // Save bet (Common.SCORE is static global, no need to save)
            outState.putInt(KEY_CURRENT_BET, gameEngine.getCurrentBet());
            outState.putInt(KEY_SELECTED_BET, selectedBet);
            
            // Save game state name
            if (gameEngine.getCurrentState() != null) {
                outState.putString(KEY_GAME_STATE, gameEngine.getCurrentState().getStateName());
            }
        }
    }
    
    private void restoreGameState(Bundle savedState) {
        // Display current global score
        tvCurrentScore.setText("Score: $" + Common.SCORE);
        
        // Restore selected bet
        selectedBet = savedState.getInt(KEY_SELECTED_BET, 0);
        if (selectedBet > 0) {
            tvCurrentBet.setText("Bet: $" + selectedBet);
        }
        
        // Restore hands and game state
        int[] playerCardIds = savedState.getIntArray(KEY_PLAYER_CARDS);
        int[] dealerCardIds = savedState.getIntArray(KEY_DEALER_CARDS);
        String gameStateName = savedState.getString(KEY_GAME_STATE);
        
        // Only restore if we have card data (game was in progress)
        if (playerCardIds != null && playerCardIds.length > 0) {
            int savedBet = savedState.getInt(KEY_CURRENT_BET, 0);
            gameEngine.setBet(savedBet);
            
            // Note: Full state restoration would require recreating cards from IDs
            // For now, we've saved the critical data. A complete implementation
            // would reconstruct the Hand objects and set the appropriate GameState
            // This is a foundation for full state persistence
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (animationController != null) {
            animationController.cancelAll(); // Clear animation queue
        }
        if (gameEngine != null) {
            gameEngine.cleanup(); // Cleans up shared Handler
        }
    }
}