package com.example.betflix.activities;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toolbar;
import androidx.annotation.Nullable;
import com.example.betflix.R;
import com.google.android.material.appbar.MaterialToolbar;

public class BetflixToolbar {
    public BetflixToolbar(MaterialToolbar toolbar) {
        setup(toolbar);
    }

    private void setup(MaterialToolbar toolbar) {
        // Inflate your custom toolbar layout INTO this view
        LinearLayout backButton = toolbar.findViewById(R.id.back_button);
        ImageView logo = toolbar.findViewById(R.id.toolbar_logo);

        // Default behaviour (can be overridden)
        backButton.setOnClickListener(v -> {
            toolbarListener.onBackClick();
        });

        logo.setOnClickListener(v -> {
            toolbarListener.onLogoClick();
        });

        ImageView profileIconView = toolbar.findViewById(R.id.tb_profile_icon);
        ImageView notificationIconView = toolbar.findViewById(R.id.tb_notfication_icon);

        notificationIconView.setOnClickListener(v -> {
            toolbarListener.onNotifClick();
        });

        profileIconView.setOnClickListener(v -> {
            toolbarListener.onProfileClick();
        });
    }

    private ToolbarListener toolbarListener;
    public void listen(ToolbarListener listener) {
        this.toolbarListener = listener;
    }

    public interface ToolbarListener {
        void onLogoClick();
        void onBackClick();
        void onNotifClick();
        void onProfileClick();
    }
}