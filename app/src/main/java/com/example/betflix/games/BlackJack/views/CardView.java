package com.example.betflix.games.BlackJack.views;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;
import com.example.betflix.games.BlackJack.model.Card;
import com.example.betflix.R;

/**
 * Custom view for rendering playing cards using PNG images
 * Supports face up/down display and flip animations
 */
public class CardView extends View {
    private Card card;
    private boolean faceUp;
    
    private Paint paint;
    private Bitmap cardFaceBitmap;
    private Bitmap cardBackBitmap;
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
        
        // Load default card back
        cardBackBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.blue);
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
        
        if (faceUp && cardFaceBitmap != null) {
            canvas.drawBitmap(cardFaceBitmap, null, destRect, paint);
        } else if (cardBackBitmap != null) {
            canvas.drawBitmap(cardBackBitmap, null, destRect, paint);
        }
    }
    
    /**
     * Load card face bitmap based on card suit and rank
     */
    private void loadCardFace() {
        if (card == null || getContext() == null) {
            cardFaceBitmap = null;
            return;
        }
        
        // Convert card to resource name format (e.g., "hearts_ace", "clubs_10")
        String suit = card.getSuit().name().toLowerCase();
        String rank = card.getRank().getDisplayName().toLowerCase();
        
        // Build resource name
        String resourceName = suit + "_" + rank;
        
        // Get resource ID
        int resId = getContext().getResources().getIdentifier(
            resourceName, "drawable", getContext().getPackageName()
        );
        
        if (resId != 0) {
            cardFaceBitmap = BitmapFactory.decodeResource(getContext().getResources(), resId);
        } else {
            cardFaceBitmap = null;
        }
    }
    
    // Public methods
    public void setCard(Card card) {
        this.card = card;
        loadCardFace();
        invalidate();
    }
    
    public void setFaceUp(boolean faceUp) {
        this.faceUp = faceUp;
        invalidate();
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
        this.cardFaceBitmap = null;
        invalidate();
    }
}
