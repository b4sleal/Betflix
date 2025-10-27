package com.example.betflix.games.Slots.SlotsViewScroller;

import android.animation.Animator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.ImageView;
import com.example.betflix.R;

public class SlotsScroller extends FrameLayout {
    private static final int ANIMATION_DURATION = 150;
    private ImageView currentImage, nextImage;
    private int last_result = 0, old_value = 0;
    private IEventEnd eventEnd;

    public SlotsScroller(Context context) {
        super(context);
        init(context);
    }

    public SlotsScroller(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    // OPTIONAL: keep if you plan to theme via style attrs
    public SlotsScroller(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context){
        // Inflate child layout into this view
        LayoutInflater.from(context).inflate(R.layout.image_view_scrolling, this, true);
        currentImage = findViewById(R.id.current_image);
        nextImage    = findViewById(R.id.next_image);

        // --- DEFAULT SYMBOLS (so something shows before any spin / in preview) ---
        setImage(currentImage, Util.SEVEN);
        setImage(nextImage,   Util.ORANGE);

        // In layout preview, show only the "current" image to avoid overlay confusion
        if (isInEditMode() && nextImage != null) {
            nextImage.setAlpha(0f);
            return; // skip translation setup during preview
        }

        // Defer size-based translation until after measure (getHeight() is 0 in init)
        post(() -> {
            if (nextImage != null) nextImage.setTranslationY(getHeight());
        });
    }

    public void setEventEnd(IEventEnd eventEnd) {
        this.eventEnd = eventEnd;
    }

    public void setValueRandom(int image, int rotate_count) {
        if (currentImage == null || nextImage == null) return;

        // Robust height (handles rare cases where parent height not ready)
        final int h1 = getHeight();
        final int h2 = nextImage.getHeight();
        final int h  = (h1 > 0 ? h1 : (h2 > 0 ? h2 : 1));

        currentImage.animate()
                .translationY(-h)
                .setDuration(ANIMATION_DURATION)
                .start();

        nextImage.setTranslationY(h);
        nextImage.animate()
                .translationY(0)
                .setDuration(ANIMATION_DURATION)
                .setListener(new Animator.AnimatorListener() {
                    @Override public void onAnimationStart(Animator animator) {}
                    @Override public void onAnimationCancel(Animator animator) {}
                    @Override public void onAnimationRepeat(Animator animator) {}

                    @Override
                    public void onAnimationEnd(Animator animator) {
                        setImage(currentImage, old_value % 6);
                        currentImage.setTranslationY(0);

                        if (old_value != rotate_count) {
                            old_value++; // increment before re-call
                            setValueRandom(image, rotate_count);
                        } else {
                            last_result = 0;
                            old_value = 0;
                            setImage(nextImage, image);
                            if (eventEnd != null) {
                                eventEnd.eventEnd(image % 6, rotate_count);
                            }
                        }
                    }
                });
    }

    private void setImage(ImageView target, int value){
        if (target == null) return;

        if (value == Util.SEVEN)            target.setImageResource(R.drawable.seven);
        if (value == Util.ORANGE)           target.setImageResource(R.drawable.orange);
        if (value == Util.LEMON)            target.setImageResource(R.drawable.lemon);
        if (value == Util.TRIPLE)           target.setImageResource(R.drawable.triple);
        if (value == Util.WATERMELON)       target.setImageResource(R.drawable.watermelon);
        // if (value == Util.BAR)           target.setImageResource(R.drawable.bar); // add if you have it

        target.setTag(value);
        last_result = value;
    }

    public int getValue(){
        Object tag = (nextImage != null) ? nextImage.getTag() : null;
        return (tag == null) ? 0 : Integer.parseInt(tag.toString());
    }
}
