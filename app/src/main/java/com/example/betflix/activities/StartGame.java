package com.example.betflix.activities;

import android.content.Intent;
import android.os.Bundle;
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
    MaterialToolbar toolbar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        getWindow().setNavigationBarColor(getColor(R.color.app_background));
        getWindow().setStatusBarColor(getColor(R.color.navbar_background));
        setupToolbar();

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
}