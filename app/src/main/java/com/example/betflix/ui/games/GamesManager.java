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
    private String selectedGameId = "";
    public GamesManager(Context context) {
        this.context = context;

        for (int i = 1; i <= 3; i ++) {
            String key =  "game" + i;
            String type = getString(key + "_type");
            int playCount = Betflix.settings().getInt(type + "_gamesPlayed");

            games.put(type, new Game(Game.Type.valueOf(type))
                    .setTitle(getString(key + "_title"))
                    .setIcon(getDrawable(getString(key + "_icon")))
                    .setLink(getString(key + "_link"))
                    .setGameDescription(getString(key + "_description"))
                    .setGameSummary(getString(key + "_summary"))
                    .setHowToPlay(getString(key + "_how_to_play"))
                    .setWatchFor(getString(key + "_watch_for"))
                    .setPlayCount(playCount)
                    .setIconBg(getDrawable(getString(key + "_icon_bg")))
            );
        }
    }

    public void updateGameStats(Transaction tr) {
        if (tr.type == Transaction.Type.LOSS || tr.type == Transaction.Type.WIN) {
            Game slots = games.get(Game.Type.Slots.name());
            Game bj = games.get(Game.Type.Blackjack.name());
            Game rl = games.get(Game.Type.Roulette.name());

            switch (Game.Type.valueOf(tr.category)) {
                case Slots:
                    addPlayCount(slots);
                    break;
                case Blackjack:
                    addPlayCount(bj);
                    break;
                case Roulette:
                    addPlayCount(rl);
                    break;
            }

            if ((slots.playCount > 0) && (bj.playCount > 0) && rl.playCount > 0)
                Betflix.badges().badgeComplete("The Tester");
        }
    }

    public void setSelectedGame(String id) {
        selectedGameId = id;
    }

    public String getSelectedGameId() {
        return selectedGameId;
    }

    public void addPlayCount(Game game) {
        game.playCount += 1;
        Betflix.settings().saveInt(game.type.name() + "_gamesPlayed", game.playCount);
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
