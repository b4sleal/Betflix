package com.example.betflix.activities;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.ui.profile.ProfileManager;

import java.io.File;

public class BetflixToolbar {
    ImageView profileIconView;
    public BetflixToolbar(Toolbar toolbar) {
        setup(toolbar);
    }

    private void setup(Toolbar toolbar) {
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

        profileIconView = toolbar.findViewById(R.id.tb_profile_icon);
        ImageView notificationIconView = toolbar.findViewById(R.id.tb_notfication_icon);

        notificationIconView.setOnClickListener(v -> {
            toolbarListener.onNotifClick();
        });

        profileIconView.setOnClickListener(v -> {
            toolbarListener.onProfileClick();
        });
    }

    public void updateProfileIcon(Context context) {
        ProfileManager pm = Betflix.profile();
        Object imageSource;

// Determine what to load (File or URL)
        if (pm.hasUserCustomPhoto()) {
            File file = new File(context.getFilesDir(), "profile_photo.jpg");
            if (file.exists() && file.length() > 0) { // Ensure file exists and not empty
                imageSource = file;
            } else {
                imageSource = pm.getAvatarUrl(); // Fallback to DiceBear
            }
        } else {
            imageSource = pm.getAvatarUrl();
        }

// Update Toolbar Icon (ImageView)
        Glide.with(context)
                .load(imageSource)
                .circleCrop()
                .skipMemoryCache(true)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .placeholder(R.mipmap.betflix_logo_round) // fallback while loading
                .error(R.mipmap.betflix_logo_round)       // fallback if loading fails
                .into(profileIconView);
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