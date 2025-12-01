package com.example.betflix.ui.games;

import android.content.Context;
import com.example.betflix.Betflix;
import com.example.betflix.SettingsManager;
import com.example.betflix.ui.dashboard.Transaction;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class GamesManager {
    private final Context context;
    private final LinkedHashMap<String, Game> games = new LinkedHashMap<>();
    public GamesManager(Context context) {
        this.context = context;

        for (int i = 1; i <= 3; i ++) {
            String key =  "game" + i;
            String type = getString(key + "_type");

            games.put(type, new Game(Game.Type.valueOf(type))
                    .setTitle(getString(key + "_title"))
                    .setIcon(getDrawable(getString(key + "_icon")))
                    .setLink(getString(key + "_link"))
                    .setGameDescription(getString(key + "_description"))
                    .setGameSummary(getString(key + "_summary"))
                    .setHowToPlay(getString(key + "_how_to_play"))
                    .setWatchFor(getString(key + "_watch_for"))
            );
        }
    }

    public void updateGameStats(Transaction tr) {
        SettingsManager settings = Betflix.settings();
        if (tr.type == Transaction.Type.LOSS || tr.type == Transaction.Type.WIN) {
            switch (Game.Type.valueOf(tr.category)) {
                case Slots:
                    settings.increaseInt(Game.Type.Slots.name() + "_gamesPlayed");
                    break;
                case Blackjack:
                    settings.increaseInt(Game.Type.Blackjack.name() + "_gamesPlayed");
                    break;
                case Roulette:
                    settings.increaseInt(Game.Type.Roulette.name() + "_gamesPlayed");
                    break;
            }

            boolean slots = settings.getInt(Game.Type.Slots.name() + "_gamesPlayed") > 0;
            boolean bj = settings.getInt(Game.Type.Blackjack.name() + "_gamesPlayed")> 0;
            boolean rl = settings.getInt(Game.Type.Roulette.name() + "_gamesPlayed")> 0;

            if (slots && bj && rl) Betflix.badges().badgeComplete("The Tester");
        }
    }

    public LinkedHashMap<String, Game> getGames() {
        return games;
    }

    private int getDrawable(String name) {
        return context
                .getResources()
                .getIdentifier(name, "drawable", context.getPackageName());
    }

    private String getString(String name) {
        return context.getString(context
                .getResources()
                .getIdentifier(name, "string", context.getPackageName()));
    }
}
