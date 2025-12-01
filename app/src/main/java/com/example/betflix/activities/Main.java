package com.example.betflix.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.ui.CardData;
import com.example.betflix.ui.notifications.Notification;
import com.example.betflix.ui.notifications.NotificationsAdapter;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.ui.NavigationUI;
//import com.example.betflix.databinding.MainActivityBinding;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

public class Main extends AppCompatActivity {

    private NotificationsAdapter adapter;
    private RecyclerView notif_overlay;
    ImageView profileIconView, notificationIconView;
    MaterialToolbar toolbar;
    BottomNavigationView navView;
    NavHostFragment navHostFragment;
    NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().setNavigationBarColor(getColor(R.color.navbar_background));
        getWindow().setStatusBarColor(getColor(R.color.navbar_background));

        Betflix.loader().onReady(() -> {
            initViews();
            showNotifs();
        });
    }

    public void initViews() {
        // Get NavController
        navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment_activity_bot);
        navController = navHostFragment.getNavController();

        // Setup NavController
        navView = findViewById(R.id.nav_view);
        NavigationUI.setupWithNavController(navView, navController);
        toolbar = findViewById(R.id.main_toolbar);

        profileIconView = toolbar.findViewById(R.id.tb_profile_icon);
        notificationIconView = toolbar.findViewById(R.id.tb_notfication_icon);

        notificationIconView.setOnClickListener(v -> {
            navView.setSelectedItemId(R.id.navigation_notifications);
        });

        profileIconView.setOnClickListener(v -> {
            navView.setSelectedItemId(R.id.navigation_profile);
        });

        Betflix.notifications().createTempContainer(this, R.id.notification_overlay_container);

//        notif_overlay = findViewById(R.id.notification_overlay_container);
//
//        notif_overlay.setLayoutManager(new LinearLayoutManager(this));
//        notif_overlay.setItemAnimator(null);
//
//        adapter = new NotificationsAdapter(this, new ArrayList<>());
//        notif_overlay.setAdapter(adapter);
//        Betflix.notifications().attachTempAdapter(adapter);
//        Betflix.notifications().listen(notif ->
//                notif_overlay.post(() -> notif_overlay.scrollToPosition(0))
//        );

    }

    public void showNotifs() {
        Betflix.badges().badgeComplete(1);
    }
}