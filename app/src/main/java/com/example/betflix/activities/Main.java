package com.example.betflix.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.ui.CardData;
import com.example.betflix.ui.home.HomeFragment;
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

public class Main extends AppCompatActivity implements HomeFragment.OnGameInfoListener{

    private NotificationsAdapter adapter;
    private RecyclerView notif_overlay;
    ImageView profileIconView, notificationIconView;
    MaterialToolbar toolbar;
    BottomNavigationView navView;
    NavHostFragment navHostFragment;
    NavController navController;
    LinearLayout backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().setNavigationBarColor(getColor(R.color.navbar_background));
        getWindow().setStatusBarColor(getColor(R.color.navbar_background));
        setupToolbar();

        Betflix.loader().onReady(() -> {
            initViews();
            gettingStarted();
        });
    }

    public void initViews() {
        // Get NavController
        navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment_activity_bot);
        navController = navHostFragment.getNavController();

        // Setup NavController
        navView = findViewById(R.id.nav_view);
        NavigationUI.setupWithNavController(navView, navController);
        navView.setOnItemReselectedListener(item -> {});

        Betflix.notifications().createTempContainer(this, R.id.notification_overlay_container);
    }

    public void setupToolbar() {
        toolbar = findViewById(R.id.main_toolbar);
        new BetflixToolbar(toolbar).listen(new BetflixToolbar.ToolbarListener() {
            @Override public void onBackClick() { onBackPressed();}
            @Override public void onLogoClick() { navigate(R.id.navigation_home); }
            @Override public void onNotifClick() { navigate(R.id.navigation_notifications); }
            @Override public void onProfileClick() { navigate(R.id.navigation_profile); }
        });
    }

    public void navigate(int resId) {
        int current = navController.getCurrentDestination().getId();
        if (current != resId) {
            navView.setSelectedItemId(resId);
        }
    }

    @Override
    public void onGameSelected(String gameId) {
        Bundle args = new Bundle();
        args.putString("gameId", gameId);

        Betflix.games().setSelectedGame(gameId);
        navView.setSelectedItemId(R.id.navigation_games);
    }

    public void gettingStarted() {
        Betflix.badges().badgeComplete(1);
    }
}