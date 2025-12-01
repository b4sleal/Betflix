package com.example.betflix.ui.games;

import android.content.Context;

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
