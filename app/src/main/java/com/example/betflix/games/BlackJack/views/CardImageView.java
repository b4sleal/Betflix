package com.example.betflix.games.BlackJack.views;

import android.content.Context;
import android.util.AttributeSet;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.betflix.games.BlackJack.model.Card;
import com.example.betflix.games.BlackJack.utils.DeckOfCardsAPI;

/**
 * ImageView-based implementation for displaying playing cards from Deck of Cards API
 * Simpler alternative to CardView, uses standard ImageView with Glide
 */
public class CardImageView extends AppCompatImageView {
    private Card card;
    private boolean faceUp;
    
    public CardImageView(Context context) {
        super(context);
        init();
    }
    
    public CardImageView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    
    public CardImageView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }
    
    private void init() {
        setScaleType(ScaleType.FIT_XY);
        loadCardBack();
    }
    
    /**
     * Load card back image from API
     */
    private void loadCardBack() {
        if (getContext() == null) return;
        
        Glide.with(getContext())
            .load(DeckOfCardsAPI.getCardBackUrl())
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(this);
    }
    
    /**
     * Load card face image from API
     */
    private void loadCardFace() {
        if (card == null || getContext() == null) {
            loadCardBack();
            return;
        }
        
        String imageUrl = DeckOfCardsAPI.getCardImageUrl(card);
        
        Glide.with(getContext())
            .load(imageUrl)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(this);
    }
    
    // Public methods
    public void setCard(Card card) {
        this.card = card;
        if (faceUp) {
            loadCardFace();
        }
    }
    
    public void setFaceUp(boolean faceUp) {
        this.faceUp = faceUp;
        if (faceUp) {
            loadCardFace();
        } else {
            loadCardBack();
        }
    }
    
    public Card getCard() {
        return card;
    }
    
    public boolean isFaceUp() {
        return faceUp;
    }
    
    public void reset() {
        this.card = null;
        this.faceUp = false;
        loadCardBack();
    }
}
