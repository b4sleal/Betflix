package com.example.betflix.games.BlackJack.views;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import androidx.annotation.Nullable;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.example.betflix.games.BlackJack.model.Card;
import com.example.betflix.games.BlackJack.utils.DeckOfCardsAPI;

/**
 * Custom view for rendering playing cards using images from Deck of Cards API
 * Supports face up/down display and flip animations
 */
public class CardView extends View {
    private Card card;
    private boolean faceUp;
    
    private Paint paint;
    private Bitmap currentBitmap;
    private RectF destRect;
    
    // Dimensions
    private static final float CORNER_RADIUS = 16f;
    
    public CardView(Context context) {
        super(context);
        init(context);
    }
    
    public CardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        if (isInEditMode()) return; // Prevent preview errors
        init(context);
    }
    
    private void init(Context context) {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setFilterBitmap(true);
        destRect = new RectF();
        
        // Load default card back from API
        loadCardBack();
    }
    
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        destRect.set(0, 0, w, h);
    }
    
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        if (isInEditMode()) {
            // Show placeholder in preview
            return;
        }
        
        if (currentBitmap != null) {
            canvas.drawBitmap(currentBitmap, null, destRect, paint);
        }
    }
    
    /**
     * Load card back image from API using Glide
     */
    private void loadCardBack() {
        if (getContext() == null) return;
        
        Glide.with(getContext())
            .asBitmap()
            .load(DeckOfCardsAPI.getCardBackUrl())
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(new CustomTarget<Bitmap>() {
                @Override
                public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                    currentBitmap = resource;
                    invalidate();
                }
                
                @Override
                public void onLoadCleared(@Nullable Drawable placeholder) {
                    currentBitmap = null;
                    invalidate();
                }
            });
    }
    
    /**
     * Load card face image from API using Glide
     */
    private void loadCardFace() {
        if (card == null || getContext() == null) {
            loadCardBack();
            return;
        }
        
        String imageUrl = DeckOfCardsAPI.getCardImageUrl(card);
        
        Glide.with(getContext())
            .asBitmap()
            .load(imageUrl)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(new CustomTarget<Bitmap>() {
                @Override
                public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                    currentBitmap = resource;
                    invalidate();
                }
                
                @Override
                public void onLoadCleared(@Nullable Drawable placeholder) {
                    currentBitmap = null;
                    invalidate();
                }
            });
    }
    
    // Public methods
    public void setCard(Card card) {
        this.card = card;
        if (faceUp) {
            loadCardFace();
        } else {
            // Card is set but should remain face down
            loadCardBack();
        }
    }
    
    public void setFaceUp(boolean faceUp) {
        boolean wasChanged = this.faceUp != faceUp;
        this.faceUp = faceUp;
        
        if (wasChanged) {
            if (faceUp) {
                loadCardFace();
            } else {
                loadCardBack();
            }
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
        this.currentBitmap = null;
        loadCardBack();
    }
}
