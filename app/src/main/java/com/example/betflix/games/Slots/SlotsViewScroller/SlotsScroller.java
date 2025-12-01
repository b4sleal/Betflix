package com.example.betflix.games.Slots.SlotsViewScroller;

import android.animation.Animator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.ImageView;

import com.example.betflix.R;

import java.util.Random;

public class SlotsScroller extends FrameLayout {
    // base spin duration
    private static final int BASE_ANIMATION_DURATION = 300;
    // extra long spin duration for suspense
    private static final int LONG_SPIN_BONUS_DURATION = 200;
    // 25% chance to do long spin animation
    private static final float LONG_SPIN_CHANCE = 0.25f;
    private static final int SYMBOL_COUNT = 8;

    private ImageView currentImage, nextImage;
    private int last_result = 0, old_value = 0;
    private IEventEnd eventEnd;

    private final Random random = new Random();
    private boolean longSpinActive = false;

    public SlotsScroller(Context context) {
        super(context);
        init(context);
    }

    public SlotsScroller(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SlotsScroller(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context){
        LayoutInflater.from(context).inflate(R.layout.image_view_scrolling, this, true);
        currentImage = findViewById(R.id.current_image);
        nextImage    = findViewById(R.id.next_image);

        setImage(currentImage, Util.SEVEN);
        setImage(nextImage,   Util.ORANGE);

        if (isInEditMode() && nextImage != null) {
            nextImage.setAlpha(0f);
            return;
        }

        // Ensure nextImage starts off screen (below)
        post(() -> {
            if (nextImage != null) {
                nextImage.setTranslationY(getHeight());
            }
        });
    }

    public void setEventEnd(IEventEnd eventEnd) {
        this.eventEnd = eventEnd;
    }

    /**
     * Starts / continues the spin animation.
     * @param image        final symbol value (0..7) we want to end on
     * @param rotate_count how many "steps" this reel should spin
     */
    public void setValueRandom(int image, int rotate_count) {
        if (currentImage == null || nextImage == null) return;

        // For the first step of this spin, decide if this is a "long" spin
        if (old_value == 0) {
            longSpinActive = random.nextFloat() < LONG_SPIN_CHANCE;
        }

        final int h1 = getHeight();
        final int h2 = (nextImage != null) ? nextImage.getHeight() : 0;
        final int h  = (h1 > 0 ? h1 : (h2 > 0 ? h2 : 1));

        // Total duration per step (base + optional extra duration)
        final int duration = BASE_ANIMATION_DURATION
                + (longSpinActive ? LONG_SPIN_BONUS_DURATION : 0);

        int remainingSteps = rotate_count - old_value;
        boolean isFinalStep = (remainingSteps <= 1);

        // If final symbol, show. Otherwise, randomize symbol
        int symbolForThisStep = isFinalStep
                ? image
                : random.nextInt(SYMBOL_COUNT);


        setImage(nextImage, symbolForThisStep);

        // currentImage slides out of view (upwards)
        currentImage.animate()
                .translationY(-h)
                .setDuration(duration)
                .start();

        // nextImage starts below and slides into place
        nextImage.setTranslationY(h);
        nextImage.animate()
                .translationY(0)
                .setDuration(duration)
                .setListener(new Animator.AnimatorListener() {
                    @Override public void onAnimationStart(Animator animator) {}
                    @Override public void onAnimationCancel(Animator animator) {}
                    @Override public void onAnimationRepeat(Animator animator) {}

                    @Override
                    public void onAnimationEnd(Animator animator) {
                        Object tag = nextImage.getTag();
                        int symbol = (tag == null) ? Util.SEVEN : Integer.parseInt(tag.toString());

                        setImage(currentImage, symbol);
                        currentImage.setTranslationY(0);

                        // MOVE nextImage BACK BELOW READY FOR THE NEXT STEP
                        nextImage.setTranslationY(h);

                        old_value++;

                        if (old_value < rotate_count) {
                            // MORE STEPS LEFT - CONTINUE SPINNING
                            setValueRandom(image, rotate_count);
                        } else {
                            // SPIN FINISHED
                            last_result = symbol;
                            old_value   = 0;
                            longSpinActive = false;

                            if (eventEnd != null) {
                                eventEnd.eventEnd(symbol, rotate_count);
                            }
                        }
                    }
                });
    }

    private void setImage(ImageView target, int value){
        if (target == null) return;

        if (value == Util.SEVEN)      target.setImageResource(R.drawable.seven);
        if (value == Util.ORANGE)     target.setImageResource(R.drawable.orange);
        if (value == Util.LEMON)      target.setImageResource(R.drawable.lemon);
        if (value == Util.TRIPLE)     target.setImageResource(R.drawable.triple);
        if (value == Util.WATERMELON) target.setImageResource(R.drawable.watermelon);
        if (value == Util.DOLLAR) target.setImageResource(R.drawable.dollar);
        if (value == Util.DIAMOND) target.setImageResource(R.drawable.diamond);
        if (value == Util.BAR) target.setImageResource(R.drawable.bar);

        target.setTag(value);
        last_result = value;
    }

    public int getValue(){
        Object tag = (currentImage != null) ? currentImage.getTag() : null;
        return (tag == null) ? 0 : Integer.parseInt(tag.toString());
    }
}
