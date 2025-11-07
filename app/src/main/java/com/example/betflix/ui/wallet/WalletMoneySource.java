package com.example.betflix.ui.wallet;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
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


public class WalletMoneySource extends MaterialCardView {

    private TextView titleView, amountView;
    private ImageView iconView;
    public CircularProgressIndicator progressBar;
    private MaterialButton spendButton;
    private WalletManager manager;
    private final WalletAnimator animator = new WalletAnimator();

    public WalletMoneySource(Context context) { super(context); init(context); }
    public WalletMoneySource(Context context, AttributeSet attrs) { super(context, attrs); init(context); }
    public WalletMoneySource(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); init(context); }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.fragment_wallet_money_source, this, true);
        manager = WalletManager.getInstance();
        titleView = findViewById(R.id.cardTitle);
        amountView = findViewById(R.id.cardAmount);
        iconView = findViewById(R.id.cardIcon);
        progressBar = findViewById(R.id.progress_circular);
        spendButton = findViewById(R.id.spendButton);
    }

    public WalletMoneySource setup(String title, int amount, int iconRes, int progress) {
        titleView.setText(title);
        animator.numberViewAnimate(amountView, amount, "money_source_amount_" + title);
        iconView.setImageResource(iconRes);

        if (amount <= 0) {
            setVisuals(R.color.red, "Depleted");

            // change icons if user depleted that source here
        } else if (title.equals(manager.getActiveSource())) {
            setVisuals(R.color.blue, "Active");
        } else {
            setVisuals(R.color.green, "Spend");
        }

        int oldProgress = (int) manager.getData("oldprogress_" + title, 100);
        Log.d("Progress", progress + " "+ oldProgress + " " + title);

        animator.animateOnce(
                "progress_" + title,
                () -> progressBar.post(() -> ObjectAnimator
                        .ofInt(progressBar, "progress", oldProgress, progress)
                        .setDuration(1000)
                        .start()),
                () -> progressBar.post(() -> progressBar.setProgress(progress))
        );


        manager.saveData("oldprogress_" + title, progress);
        return this;
    }

    public MaterialButton getSpendButton() { return spendButton; }

    private void setVisuals(int colorRes, String buttonText) {
        int color = ContextCompat.getColor(getContext(), colorRes);
        spendButton.setText(buttonText);
        spendButton.setBackgroundTintList(ColorStateList.valueOf(color));
        progressBar.setIndicatorColor(color);
        iconView.setColorFilter(color);
        setStrokeColor(color);
    }
}