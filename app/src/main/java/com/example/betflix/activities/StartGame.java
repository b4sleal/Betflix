package com.example.betflix.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.games.BlackJack.BlackJackFragment;
import com.example.betflix.games.Roulette.RouletteFragment;
import com.example.betflix.games.Slots.SlotsViewScroller.SlotsFragment;
import com.example.betflix.ui.games.Game;
import com.google.android.material.appbar.MaterialToolbar;

public class StartGame extends AppCompatActivity {

    public static final String EXTRA_GAME_ID = "game_id";
    private long startTime;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        getWindow().setNavigationBarColor(getColor(R.color.app_background));
        getWindow().setStatusBarColor(getColor(R.color.navbar_background));
        setupToolbar();
        setSupportActionBar(findViewById(R.id.main_toolbar));

        if (savedInstanceState != null) return;

        Intent intent = getIntent();
        Game.Type gameId = Game.Type.valueOf(intent.getStringExtra(EXTRA_GAME_ID));

        Fragment gameFragment;

        switch (gameId) {
            case Roulette:
                gameFragment = new RouletteFragment();
                break;
            case Blackjack:
                gameFragment = new BlackJackFragment();
                break;
            case Slots:
                gameFragment = new SlotsFragment();
                break;
            default:
                gameFragment = new SlotsFragment();
        }

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.game_container, gameFragment)
                .commit();

        Betflix.notifications().createTempContainer(this, R.id.notification_overlay_container);
    }

    public void setupToolbar() {
        BetflixToolbar tb = new BetflixToolbar(findViewById(R.id.main_toolbar));
        tb.updateProfileIcon(this);
        tb.listen(new BetflixToolbar.ToolbarListener() {
            @Override public void onBackClick() {onBackPressed();}
            @Override public void onLogoClick() {}
            @Override public void onNotifClick() {}
            @Override public void onProfileClick() {}
        });
    }


    public void onResume() {
        super.onResume();
        startTime = System.currentTimeMillis();
    }

    public void onPause() {
        super.onPause();
        Betflix.transaction().updateGamblingTime(System.currentTimeMillis() - startTime);
    }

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
                                "- For game instructions, tap the back button!"
                )
                .setPositiveButton("OK", null)
                .show();
    }
}