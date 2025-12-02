package com.example.betflix.ui.home;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.example.betflix.Betflix;
import com.example.betflix.ui.CardData;
import com.example.betflix.ui.notifications.Notification;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import java.text.SimpleDateFormat;

public class BadgeManager {
    public final List<Badge> list = new ArrayList<>();
    private final Context context;

    public BadgeManager(Context context) {
        this.context = context;
    }

    public void loadAsync(Runnable callback) {
        for (int i = 1; i <= 35; i++) {
            String key = "badge" + i;
            SharedPreferences prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
            long millis = prefs.getLong(key + "_complete", 0l);
            String date =  new SimpleDateFormat("MMM d, yyyy").format(new Date(millis));

            Badge badge = new Badge(
                    getString(key + "_title"),
                    getString(key + "_description"),
                    getString(key + "_edu_text"),
                    getString(key + "_link"),
                    getDrawable(getString(key + "_icon")));

            if (millis != 0) {
                badge.completed = true;
                badge.date = date;
                badge.timestamp = millis;
            }

            list.add(badge);
        }

        callback.run();
    }

    public List<Badge> getBadges() { return list; }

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

    public void badgeComplete(int num) {
        Badge badge = list.get(num - 1);

        if (!badge.completed) {
            Notification data1 = new Notification(CardData.Type.BADGE_UNLOCKED)
                            .setTitle("New Badge Unlocked!")
                            .setDescription(badge.title + "!")
                            .setIconRes(badge.icon);

            Notification data2 = new Notification(data1)
                            .setTitle("New Badge Unlocked: " + badge.title + "!")
                            .setDescription(badge.description);

            badge.completed = true;
            badge.timestamp = System.currentTimeMillis();
            badge.date = new SimpleDateFormat("MMM d, yyyy").format(new Date(badge.timestamp));;
            Betflix.notifications().show(data1, data2);

            SharedPreferences prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            editor.putLong("badge" + num + "_complete", badge.timestamp);
            editor.apply();
        }
    }

    public void badgeComplete(String title) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).title.toLowerCase().trim()
                    .equals(title.toLowerCase().trim())) {

                badgeComplete(i + 1);
            }
        }
    }
}
