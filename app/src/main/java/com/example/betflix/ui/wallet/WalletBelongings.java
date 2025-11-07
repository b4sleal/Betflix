package com.example.betflix.ui.wallet;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import com.example.betflix.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;


public class WalletBelongings extends MaterialCardView {

    private TextView titleView, amountView;
    private ImageView iconView;
    private MaterialButton sellButton;
    private WalletManager manager;

    private final WalletAnimator animator = new WalletAnimator();

    public WalletBelongings(Context context) { super(context); init(context); }
    public WalletBelongings(Context context, AttributeSet attrs) { super(context, attrs); init(context); }
    public WalletBelongings(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); init(context); }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.fragment_wallet_belongings, this, true);
        manager = WalletManager.getInstance();
        titleView = findViewById(R.id.title);
        amountView = findViewById(R.id.amt);
        iconView = findViewById(R.id.icon);
        sellButton = findViewById(R.id.spend_button);
        setCardBackgroundColor(ContextCompat.getColor(context, R.color.card_background));
        setStrokeColor(ContextCompat.getColor(context, R.color.card_background));
        setRadius(0f);

        setOutlineSpotShadowColor(Color.TRANSPARENT);

    }

    public WalletBelongings setup(String title, int amount, int iconRes) {
        titleView.setText(title);
        iconView.setImageResource(iconRes);

        if (manager.hasData(title + "Sold")) {
            setVisuals(R.color.red2, "SOLD");
            amountView.setText(WalletManager.formatAmount(amount));
            animator.animateOnce(
                    "cardalpha_" + title,
                    () -> animate().alpha(0.5f).setDuration(500).start(),
                    () -> setAlpha(0.5f));
        } else {
            setVisuals(R.color.green2, "Sell");
            amountView.setText("+ " + WalletManager.formatAmount(amount));
        }

        return this;
    }

    public MaterialButton getSellButton() { return sellButton; }

    private void setVisuals(int colorRes, String buttonText) {
        int color = ContextCompat.getColor(getContext(), colorRes);
        sellButton.setText(buttonText);
        sellButton.setBackgroundTintList(ColorStateList.valueOf(color));
        iconView.setColorFilter(color);
    }
}