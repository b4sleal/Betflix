package com.example.betflix.ui.notifications;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

/**
 * A reusable info dialog that dims the background and shows a custom view.
 */
public class InfoDialog extends Dialog {

    private final View contentView;

    public InfoDialog(@NonNull Context context, @NonNull View contentView) {
        super(context);
        this.contentView = contentView;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            // Dim the screen
            WindowManager.LayoutParams params = getWindow().getAttributes();
            params.dimAmount = 0.5f; // dim to 50%
            params.gravity = Gravity.CENTER;
            getWindow().setAttributes(params);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }

        // Wrap the provided contentView in a FrameLayout so it fills dialog properly
        FrameLayout container = new FrameLayout(getContext());
        container.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
        ));

        container.addView(contentView);
        setContentView(container);
        setCancelable(true); // allow dismiss with back press
    }
}