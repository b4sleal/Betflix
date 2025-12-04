package com.example.betflix.core.models;

import java.util.ArrayList;
import java.util.List;

public class Game {
    public enum Type { Slots, Roulette, Blackjack };
    public Type type;
    public String title;
    public int icon;
    public int iconBg;
    public int playCount = 0;
    public String game_description;
    public String game_summary;
    public String link;
    public List<String> howToPlay;
    public List<String> watchFor;

    public Game(Type type) {
        this.type = type;
    }

    public Game setTitle(String title) {
        this.title = title;
        return this;
    }

    public Game setIcon(int icon) {
        this.icon = icon;
        return this;
    }
    public Game setGameDescription(String game_description) {
        this.game_description = game_description;
        return this;
    }

    public Game setPlayCount(int playCount) {
        this.playCount = playCount;
        return this;
    }

    public Game setIconBg(int iconBg) {
        this.iconBg = iconBg;
        return this;
    }

    public Game setGameSummary(String game_summary) {
        this.game_summary = game_summary;
        return this;
    }

    public Game setLink(String link) {
        this.link = link;
        return this;
    }

    public Game setHowToPlay(String howToPlay) {
        this.howToPlay = parseString(howToPlay);
        return this;
    }

    public Game setWatchFor(String watchFor) {
        this.watchFor = parseString(watchFor);
        return this;
    }

    public List<String> parseString(String s) {
        List<String> list = new ArrayList<>();

        for (String str : s.split(";")) {
            list.add(str.trim());
        }

        return list;
    }
}
