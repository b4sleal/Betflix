package com.example.betflix;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.betflix.ui.dashboard.Transaction;

import java.util.HashMap;

public class SettingsManager {

    private static final String PREF_NAME = "settings";
    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SettingsManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void saveString(String key, String value) {
        editor.putString(key, value).apply();
    }

    public void saveInt(String key, int value) {
        editor.putInt(key, value).apply();
    }

    public void saveLong(String key, long value) {
        editor.putLong(key, value).apply();
    }

    public void saveBoolean(String key, boolean value) {
        editor.putBoolean(key, value).apply();
    }

    public String getString(String key) {
        return prefs.getString(key, "");
    }

    public int getInt(String key) {
        return prefs.getInt(key, 0);
    }
    public int getInt(String key, int def) {
        return prefs.getInt(key, def);
    }
    public void increaseInt(String key) { saveInt(key, getInt(key) + 1); }
    public long getLong(String key) {
        return prefs.getLong(key, 0L);
    }

    public boolean getBoolean(String key, boolean val) {
        return prefs.getBoolean(key, val);
    }
}