//package SlotsViewScroller;
//
//import android.animation.Animator;
//import android.content.Context;
//import android.util.AttributeSet;
//import android.view.LayoutInflater;
//import android.view.animation.Animation;
//import android.widget.FrameLayout;
//import android.widget.ImageView;
//import com.example.betflix.R;
//import org.jetbrains.annotations.NotNull;
//import org.jetbrains.annotations.Nullable;
//
//
//public class SlotsScroller extends FrameLayout{
//    private static int ANIMATION_DURATION = 150;
//    ImageView currentImage, nextImage;
//    int last_result = 0, old_value = 0;
//    IEventEnd eventEnd;
//
//    public SlotsScroller(@NotNull Context context) {
//        super(context);
//        init(context);
//    }
//
//    public SlotsScroller(@NotNull Context context, @Nullable AttributeSet attrs) {
//        super(context);
//    }
//
//    private void init(Context context){
//        LayoutInflater.from(context).inflate(R.layout.image_view_scrolling, this);
//        currentImage = (ImageView)getRootView().findViewById(R.id.currentImage);
//        nextImage = (ImageView)getRootView().findViewById(R.id.nextImage);
//
//        nextImage.setTranslationY(getHeight());
//    }
//
//    public void setValueRandom(int image, int rotate_count) {
//        nextImage.animate().translationY(0)
//                .setDuration(ANIMATION_DURATION)
//                .setListener(new Animator.AnimatorListener() {
//                    @Override
//                    public void onAnimationStart(Animator animator) {
//
//                    }
//                    @Override
//                    public void onAnimationCancel(Animator animator) {
//
//                    }
//
//                    @Override
//                    public void onAnimationEnd(Animator animator) {
//                        setImage(currentImage, old_value % 6);
//                        currentImage.setTranslationY(0);
//
//                        if(old_value != rotate_count){
//                            setValueRandom(image, rotate_count);
//                            old_value++;
//                        } else {
//                            last_result = 0;
//                            old_value = 0;
//                            setImage(nextImage, image);
//                            eventEnd.eventEnd(image % 6, rotate_count);
//                        }
//                    }
//
//                    @Override
//                    public void onAnimationRepeat(Animator animator) {
//
//                    }
//                });
//    }
//
//    private void setImage(ImageView currentImage, int value){
//        switch(value){
//            case Util.BAR:
//                currentImage.setImageResource(R.drawable.bar);
//            case Util.SEVEN:
//                currentImage.setImageResource(R.drawable.seven);
//            case Util.ORANGE:
//                currentImage.setImageResource(R.drawable.orange);
//            case Util.LEMON:
//                currentImage.setImageResource(R.drawable.lemon);
//            case Util.TRIPLE:
//                currentImage.setImageResource(R.drawable.triple);
//            case Util.WATERMELON:
//                currentImage.setImageResource(R.drawable.watermelon);
//        }
//
//        currentImage.setTag(value);
//        last_result = value;
//    }
//
//    private int getValue(){
//        return Integer.parseInt(nextImage.getTag().toString());
//    }
//}
