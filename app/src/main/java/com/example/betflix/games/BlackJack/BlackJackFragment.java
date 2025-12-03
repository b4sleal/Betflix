package com.example.betflix.games.BlackJack;

import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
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

import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.games.BlackJack.animation.AnimationController;
import com.example.betflix.games.BlackJack.animation.CardAnimator;
import com.example.betflix.games.BlackJack.animation.ChipAnimator;
import com.example.betflix.games.BlackJack.model.Card;
import com.example.betflix.games.BlackJack.model.GameEngine;
import com.example.betflix.games.BlackJack.state.GameState;
import com.example.betflix.games.BlackJack.views.CardView;

import java.util.ArrayList;
import java.util.List;

/**
 * BlackJack game fragment implementing MVC pattern
 * Manages UI, user input, and coordinates with GameEngine
 */
public class BlackJackFragment extends Fragment implements GameEngine.GameEngineListener {

    // UI Components
    private TextView tvMessage;
    private TextView tvCurrentScore;
    private TextView tvCurrentBet;
    private FrameLayout playerCardsContainer;
    private FrameLayout dealerCardsContainer;
    private FrameLayout splitCardsContainer;  // Container for split hand
    private Button btnHit;
    private Button btnStand;
    private Button btnDouble;
    private Button btnSurrender;
    private Button btnSplit;
    private Button btnDeal;
    private LinearLayout chipSelector;
    private LinearLayout insuranceButtons;
    private LinearLayout secondaryActions;  // Container for Surrender/Split buttons
    private LinearLayout actionButtons;     // Container for Hit/Stand/Double
    private Button btnInsuranceYes;
    private Button btnInsuranceNo;

    // Game Components
    private GameEngine gameEngine;
    private AnimationController animationController;
    
    // Card tracking
    private List<CardView> playerCardViews;
    private List<CardView> splitCardViews;  // Split hand card views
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
    private static final String KEY_CURRENT_BET = "current_bet";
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
        View root = inflater.inflate(R.layout.fragment_blackjack, container, false);
        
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
        tvCurrentScore = root.findViewById(R.id.tv_current_score);
        tvCurrentBet = root.findViewById(R.id.tv_current_bet);
        
        // Containers
        playerCardsContainer = root.findViewById(R.id.player_cards_container);
        dealerCardsContainer = root.findViewById(R.id.dealer_cards_container);
        splitCardsContainer = root.findViewById(R.id.split_cards_container);
        
        // Buttons
        btnHit = root.findViewById(R.id.btn_hit);
        btnStand = root.findViewById(R.id.btn_stand);
        btnDouble = root.findViewById(R.id.btn_double);
        btnSurrender = root.findViewById(R.id.btn_surrender);
        btnSplit = root.findViewById(R.id.btn_split);
        btnDeal = root.findViewById(R.id.btn_deal);
        chipSelector = root.findViewById(R.id.chip_selector);
        
        // Action button containers
        secondaryActions = root.findViewById(R.id.secondary_actions);
        actionButtons = root.findViewById(R.id.action_buttons);
        
        // Insurance UI
        insuranceButtons = root.findViewById(R.id.insurance_buttons);
        btnInsuranceYes = root.findViewById(R.id.btn_insurance_yes);
        btnInsuranceNo = root.findViewById(R.id.btn_insurance_no);
        
        // Initialize card lists
        playerCardViews = new ArrayList<>();
        splitCardViews = new ArrayList<>();
        dealerCardViews = new ArrayList<>();
        
        // Setup chip buttons
        setupChipSelector();
    }

    private void setupChipSelector() {
        int[] chipDrawables = {
            R.drawable.chip_selector_10,
            R.drawable.chip_selector_25,
            R.drawable.chip_selector_50,
            R.drawable.chip_selector_100,
            R.drawable.chip_selector_500
        };
        
        // Calculate dynamic chip size based on screen width
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int screenWidth = metrics.widthPixels;
        int totalHorizontalMargin = (int) (16 * metrics.density); // Total margins for container
        int chipMargin = (int) (6 * metrics.density); // Margin per chip
        int availableWidth = screenWidth - totalHorizontalMargin;
        int chipSize = Math.min(
            (availableWidth - (chipMargin * chipValues.length * 2)) / chipValues.length,
            (int) (80 * metrics.density) // Max size 80dp
        );
        
        for (int i = 0; i < chipValues.length; i++) {
            int chipValue = chipValues[i];
            
            // Create a FrameLayout container for the chip
            FrameLayout chipContainer = new FrameLayout(requireContext());
            chipContainer.setBackground(requireContext().getDrawable(chipDrawables[i]));
            chipContainer.setClickable(true);
            chipContainer.setFocusable(true);
            
            // Create LinearLayout to hold icon and text vertically
            LinearLayout contentLayout = new LinearLayout(requireContext());
            contentLayout.setOrientation(LinearLayout.VERTICAL);
            contentLayout.setGravity(android.view.Gravity.CENTER);
            
            // Create dollar icon ImageView
            android.widget.ImageView dollarIcon = new android.widget.ImageView(requireContext());
            dollarIcon.setImageResource(R.drawable.ic_dollar_coin);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                (int) (20 * metrics.density), 
                (int) (20 * metrics.density)
            );
            iconParams.bottomMargin = (int) (2 * metrics.density);
            dollarIcon.setLayoutParams(iconParams);
            
            // Create value TextView
            TextView valueText = new TextView(requireContext());
            valueText.setText(String.valueOf(chipValue));
            valueText.setTextColor(getResources().getColor(R.color.white));
            // Scale text size based on chip value length
            float textSize = chipValue >= 100 ? 10f : 12f;
            valueText.setTextSize(textSize);
            valueText.setTypeface(valueText.getTypeface(), android.graphics.Typeface.BOLD);
            valueText.setGravity(android.view.Gravity.CENTER);
            valueText.setSingleLine(true);
            valueText.setMaxLines(1);
            
            // Add icon and text to content layout
            contentLayout.addView(dollarIcon);
            contentLayout.addView(valueText);
            
            // Add content to container
            FrameLayout.LayoutParams contentParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.CENTER
            );
            chipContainer.addView(contentLayout, contentParams);
            
            chipContainer.setOnClickListener(v -> {
                // Add chip selection animation
                ChipAnimator.animateChipSelection(chipContainer);
                
                if (Betflix.wallet().getBalance() >= chipValue) {
                    selectedBet = chipValue;
                    tvCurrentBet.setText(getString(R.string.bet) + selectedBet);
                    
                    // Update selection state for all chips
                    for (int j = 0; j < chipSelector.getChildCount(); j++) {
                        chipSelector.getChildAt(j).setSelected(false);
                    }
                    chipContainer.setSelected(true);
                } else {
                    Toast.makeText(requireContext(), R.string.insufficient_funds, Toast.LENGTH_SHORT).show();
                }
            });
            
            // Make chips perfectly square for circular appearance
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                chipSize, chipSize
            );
            params.setMargins(chipMargin, chipMargin, chipMargin, chipMargin);
            chipContainer.setLayoutParams(params);
            chipSelector.addView(chipContainer);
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
        setupAnimatedButton(btnSurrender, () -> gameEngine.playerSurrender());
        setupAnimatedButton(btnSplit, () -> gameEngine.playerSplit());
        
        // Insurance buttons
        setupAnimatedButton(btnInsuranceYes, () -> {
            insuranceButtons.setVisibility(View.GONE);
            gameEngine.insuranceAccepted();
        });
        setupAnimatedButton(btnInsuranceNo, () -> {
            insuranceButtons.setVisibility(View.GONE);
            gameEngine.insuranceDeclined();
        });
        
        setupAnimatedButton(btnDeal, () -> {
            if (selectedBet > 0) {
                // Validate player has enough funds
                if (Betflix.wallet().getBalance() >= selectedBet) {
                    gameEngine.setBet(selectedBet);
                    gameEngine.dealNewRound();
                } else {
                    Toast.makeText(requireContext(), 
                        getString(R.string.insufficient_funds_you_have) + Betflix.wallet().getBalance(),
                        Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(requireContext(), R.string.please_select_a_bet, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initializeGame() {
        gameEngine = new GameEngine(this);
        animationController = new AnimationController(gameEngine.getMainHandler());
        
        // Update initial score display
        tvCurrentScore.setText(getString(R.string.score) + Betflix.wallet().getBalance());
        
        // Ensure card containers have full opacity on init
        playerCardsContainer.setAlpha(1.0f);
        if (splitCardsContainer != null) {
            splitCardsContainer.setAlpha(1.0f);
        }
        
        // Initialize button visibility for betting state
        actionButtons.setVisibility(View.GONE);
        secondaryActions.setVisibility(View.GONE);
        btnDeal.setVisibility(View.VISIBLE);
    }

    // GameEngine.GameEngineListener implementation
    @Override
    public void onStateChanged(GameState newState) {
        // State changed - UI updates handled by other callbacks
    }

    @Override
    public void onCardDealt(Card card, boolean isPlayer, boolean faceUp, int handIndex) {
        animationController.enqueueAnimation(() -> {
            CardView cardView = createCardView(card, faceUp);
            
            if (isPlayer) {
                // handIndex 0 = main hand, 1 = split hand
                if (handIndex == 1 && splitCardsContainer != null) {
                    // Card for split hand
                    splitCardViews.add(cardView);
                    splitCardsContainer.addView(cardView);
                    layoutCards(splitCardsContainer, splitCardViews);
                } else {
                    // Card for main hand
                    playerCardViews.add(cardView);
                    playerCardsContainer.addView(cardView);
                    layoutCards(playerCardsContainer, playerCardViews);
                }
            } else {
                dealerCardViews.add(cardView);
                if (!faceUp) {
                    dealerHoleCard = cardView; // Track hole card for flip
                }
                dealerCardsContainer.addView(cardView);
                layoutCards(dealerCardsContainer, dealerCardViews);
            }
            
            animateCardAppearance(cardView);
        });
    }

    @Override
    public void onHandsCleared() {
        // Collect all card views for animated clearing
        List<View> allCards = new ArrayList<>();
        allCards.addAll(playerCardViews);
        allCards.addAll(splitCardViews);
        allCards.addAll(dealerCardViews);
        
        if (allCards.isEmpty()) {
            // No cards to clear, just reset
            clearCardsImmediately();
            return;
        }
        
        // Animate cards being cleared
        View[] cardArray = allCards.toArray(new View[0]);
        CardAnimator.animateClearMultiple(cardArray, () -> {
            // After animation completes, remove views from containers
            clearCardsImmediately();
        });
    }
    
    /**
     * Immediately clear cards without animation
     */
    private void clearCardsImmediately() {
        playerCardsContainer.removeAllViews();
        dealerCardsContainer.removeAllViews();
        if (splitCardsContainer != null) {
            splitCardsContainer.removeAllViews();
            splitCardsContainer.setVisibility(View.GONE);
        }
        playerCardViews.clear();
        splitCardViews.clear();
        dealerCardViews.clear();
        dealerHoleCard = null;
        
        // Reset alpha for both containers (in case previous game was split)
        playerCardsContainer.setAlpha(1.0f);
        if (splitCardsContainer != null) {
            splitCardsContainer.setAlpha(1.0f);
        }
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
        
        // Show/hide action buttons row vs deal button
        actionButtons.setVisibility(enabled ? View.VISIBLE : View.GONE);
        btnDeal.setVisibility(enabled ? View.GONE : View.VISIBLE);
        
        // Hide secondary actions when game actions are disabled
        if (!enabled) {
            secondaryActions.setVisibility(View.GONE);
        }
    }

    @Override
    public void onBettingEnabled(boolean enabled) {
        btnDeal.setEnabled(enabled);
        btnDeal.setVisibility(enabled ? View.VISIBLE : View.GONE);
        chipSelector.setVisibility(enabled ? View.VISIBLE : View.GONE);
        
        // Hide action buttons during betting
        if (enabled) {
            actionButtons.setVisibility(View.GONE);
            secondaryActions.setVisibility(View.GONE);
        }
    }

    @Override
    public void onScoreUpdated(long newScore) {
        tvCurrentScore.setText(getString(R.string.score) + newScore);
    }

    @Override
    public void onDealerHoleCardFlipped() {
        if (dealerHoleCard != null) {
            animationController.enqueueAnimation(() -> {
                flipCard(dealerHoleCard, true);
            });
        }
    }

    @Override
    public void onHandValueUpdated(int playerValue, int dealerValue, boolean dealerHoleCardHidden) {
        // Log hand values for debugging (not displayed on UI per real blackjack rules)
        String dealerDisplay = dealerHoleCardHidden ? dealerValue + "+?" : String.valueOf(dealerValue);
        Log.d("BlackjackGame", "Hand Values - Player: " + playerValue + " | Dealer: " + dealerDisplay);
    }
    
    @Override
    public void onInsuranceOffered(int insuranceAmount) {
        // Show insurance prompt buttons
        insuranceButtons.setVisibility(View.VISIBLE);
        tvMessage.setText("Insurance? (Cost: $" + insuranceAmount + ")");
    }
    
    @Override
    public void onSurrenderEnabled(boolean enabled) {
        btnSurrender.setEnabled(enabled);
        updateSecondaryActionsVisibility();
    }
    
    @Override
    public void onSplitEnabled(boolean enabled) {
        btnSplit.setEnabled(enabled);
        updateSecondaryActionsVisibility();
    }
    
    /**
     * Update the secondary actions row visibility based on whether surrender or split are available
     */
    private void updateSecondaryActionsVisibility() {
        boolean showSurrender = btnSurrender.isEnabled();
        boolean showSplit = btnSplit.isEnabled();
        
        // Show secondary row if either button is enabled
        if (showSurrender || showSplit) {
            secondaryActions.setVisibility(View.VISIBLE);
            btnSurrender.setVisibility(showSurrender ? View.VISIBLE : View.INVISIBLE);
            btnSplit.setVisibility(showSplit ? View.VISIBLE : View.INVISIBLE);
        } else {
            secondaryActions.setVisibility(View.GONE);
        }
    }
    
    @Override
    public void onSplitHandActive(boolean isSecondHand) {
        // Highlight active hand visually
        if (isSecondHand) {
            // Playing split hand - dim first hand, highlight second
            playerCardsContainer.setAlpha(0.5f);
            if (splitCardsContainer != null) {
                splitCardsContainer.setAlpha(1.0f);
            }
        } else {
            // Playing first hand
            playerCardsContainer.setAlpha(1.0f);
            if (splitCardsContainer != null) {
                splitCardsContainer.setAlpha(0.5f);
            }
        }
    }
    
    @Override
    public void onPlayerSplit() {
        // Called when split is performed - move second card to split container
        if (playerCardViews.size() >= 2) {
            // Show split container
            if (splitCardsContainer != null) {
                splitCardsContainer.setVisibility(View.VISIBLE);
                
                // Move second card view to split container
                CardView secondCard = playerCardViews.remove(1);
                playerCardsContainer.removeView(secondCard);
                
                splitCardViews.add(secondCard);
                splitCardsContainer.addView(secondCard);
                
                // Re-layout both containers
                layoutCards(playerCardsContainer, playerCardViews);
                layoutCards(splitCardsContainer, splitCardViews);
            }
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

    private void animateCardAppearance(CardView cardView) {
        // Use right side of screen as starting point for card animation (deck position)
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        float deckX = metrics.widthPixels; // Start from right edge
        float deckY = (metrics.heightPixels / 2f) - (cardView.getHeight() / 2f);
        
        // Get target position (current cardView position)
        int[] location = new int[2];
        cardView.post(() -> {
            cardView.getLocationOnScreen(location);
            float targetX = cardView.getX();
            float targetY = cardView.getY();
            
            // Use enhanced card dealing animation from right side
            CardAnimator.animateDeal(cardView, deckX, deckY, targetX, targetY, 
                () -> animationController.onAnimationComplete());
        });
    }

    private void flipCard(CardView cardView, boolean faceUp) {
        // Use enhanced 3D flip animation
        CardAnimator.animateFlip(cardView, faceUp, 
            () -> animationController.onAnimationComplete());
    }

    @Override
    public void onPause() {
        super.onPause();
        if (animationController != null) {
            animationController.cancelAll();
        }
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Refresh score display when returning to fragment
        if (tvCurrentScore != null) {
            tvCurrentScore.setText(getString(R.string.score) + Betflix.wallet().getBalance());
        }
    }
    
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        
        // Save critical game state for restoration
        if (gameEngine != null) {
            // Save current bet and selected bet for UI
            outState.putInt(KEY_CURRENT_BET, gameEngine.getCurrentBet());
            outState.putInt(KEY_SELECTED_BET, selectedBet);
            
            // TODO: Full state restoration requires reconstructing Card objects from IDs
            // Currently, hands are cleared on fragment recreation. To implement:
            // 1. Save card IDs: gameEngine.getPlayerHand().getCardIds()
            // 2. Save dealer card IDs and face-up states
            // 3. Save current GameState name
            // 4. In restoreGameState(): reconstruct Hand objects from saved IDs
            // 5. Restore appropriate GameState based on saved state name
        }
    }
    
    private void restoreGameState(Bundle savedState) {
        // Display current global score
        tvCurrentScore.setText(getString(R.string.score) + Betflix.wallet().getBalance());
        
        // Restore selected bet and current bet
        selectedBet = savedState.getInt(KEY_SELECTED_BET, 0);
        if (selectedBet > 0) {
            tvCurrentBet.setText(getString(R.string.bet) + selectedBet);
        }
        
        int currentBet = savedState.getInt(KEY_CURRENT_BET, 0);
        if (currentBet > 0) {
            gameEngine.setBet(currentBet);
        }
        
        // TODO: Restore game state when full persistence is implemented
        // For now, user returns to betting state on fragment recreation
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