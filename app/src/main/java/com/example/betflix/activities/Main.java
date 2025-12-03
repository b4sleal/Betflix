package com.example.betflix.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.ui.CardData;
import com.example.betflix.ui.home.HomeFragment;
import com.example.betflix.ui.notifications.Notification;
import com.example.betflix.ui.notifications.NotificationsAdapter;
import com.example.betflix.ui.profile.ProfileFragment;
import com.example.betflix.ui.profile.ProfileManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.ui.NavigationUI;
//import com.example.betflix.databinding.MainActivityBinding;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main extends AppCompatActivity implements HomeFragment.OnGameInfoListener
, ProfileFragment.OnProfilePictureChangedListener {

    private NotificationsAdapter adapter;
    private RecyclerView notif_overlay;
    ImageView profileIconView, notificationIconView;
    BetflixToolbar toolbar;
    BottomNavigationView navView;
    NavHostFragment navHostFragment;
    NavController navController;
    Handler handler = new Handler();
    Runnable runnable;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().setNavigationBarColor(getColor(R.color.navbar_background));
        getWindow().setStatusBarColor(getColor(R.color.navbar_background));
        findViewById(R.id.tb_buttons).setVisibility(MaterialCardView.INVISIBLE);

        Betflix.loader().onReady(() -> {
            initViews();
            setupToolbar();
            onProfilePictureChanged(null);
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
        setSupportActionBar(findViewById(R.id.main_toolbar));
        toolbar = new BetflixToolbar(findViewById(R.id.main_toolbar));
        findViewById(R.id.tb_buttons).setVisibility(MaterialCardView.VISIBLE);

        toolbar.listen(new BetflixToolbar.ToolbarListener() {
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

    @Override
    protected void onResume() {
        super.onResume();
        int delay = 120 * 1000;

        handler.postDelayed(runnable = new Runnable() {
            public void run() {
                String fact = getFact();

                Notification data1 = new Notification(CardData.Type.INFO)
                        .setTitle("Fun Fact!")
                        .setDescription(fact.substring(0, 20) + "...");

                Notification data2 = new Notification(data1)
                        .setTitle("Did you know?")
                        .setDescription(fact);

                if (new Random().nextInt(20) == 1) {
                    Betflix.notifications().show(data1, data2);
                }

                handler.postDelayed(this, delay);
            }
        }, delay);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(runnable); // Stop the handler when the activity is not visible
        super.onPause();
    }

    public void gettingStarted() {
        Betflix.badges().badgeComplete(1);
    }

//    @Override
//    public boolean onCreateOptionsMenu(Menu menu) {
//        getMenuInflater().inflate(R.menu.menu_help, menu);
//        return true;
//    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.help) {
            showHelpDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    @Override
    public boolean onCreateOptionsMenu (Menu m) {
        getMenuInflater().inflate(R.menu.help_menu, m);
        return true;
    }

    private void showHelpDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Help")
                .setMessage(
                        "Author: Team Betflix\n" +
                                "Version: 1.0.0\n\n" +
                                "Instructions:\n" +
                                "- Navigate using the bottom menu.\n" +
                                "- Tap the icons at the top to open notifications or profile.\n" +
                                "- Tap the back button to navigate back, or exit app.\n" +
                                "- Have fun!"
                )
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public void onProfilePictureChanged(Bitmap newPhoto) {
        toolbar.updateProfileIcon(this);
    }

    private String getFact() {
        String facts = getString(R.string.gambling_facts_list);
        List<String> factList = new ArrayList<>();

        for (String fact : facts.split(";")) {
            factList.add(fact.trim());
        }

        return factList.get(new Random().nextInt(factList.size()));
    }
}