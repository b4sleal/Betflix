package com.example.betflix.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.util.Log;

import com.example.betflix.games.Roulette.RouletteFragment.RouletteRoll;

import java.util.ArrayList;
import java.util.List;

public class RouletteDatabase {

    private final BetflixDatabase helper;

    public RouletteDatabase(Context context, BetflixDatabase helper) {
        this.helper = helper;
    }

    // -------------------------------------------------------------------------
    // CALLBACK FOR ASYNC LOAD
    // -------------------------------------------------------------------------
    public interface Callback {
        void onDone(ArrayList<RouletteRoll> rolls);
    }

    // -------------------------------------------------------------------------
    // LOAD ALL ROLLS ASYNC
    // -------------------------------------------------------------------------
    public void loadAllAsync(Callback callback) {
        new LoadTask(callback).execute();
    }

    private class LoadTask extends AsyncTask<Void, Void, ArrayList<RouletteRoll>> {
        private final Callback callback;

        LoadTask(Callback callback) {
            this.callback = callback;
        }

        @Override
        protected ArrayList<RouletteRoll> doInBackground(Void... voids) {
            ArrayList<RouletteRoll> list = new ArrayList<>();

            try (SQLiteDatabase db = helper.getReadableDatabase();
                 Cursor c = db.rawQuery("SELECT * FROM roul_rolls ORDER BY id DESC", null)) {

                if (c.moveToFirst()) {
                    do {
                        RouletteRoll roll = new RouletteRoll(
                                c.getInt(c.getColumnIndexOrThrow("number")),
                                c.getInt(c.getColumnIndexOrThrow("color"))
                        );
                        list.add(roll);
                    } while (c.moveToNext());
                }
            }

            return list;
        }

        @Override
        protected void onPostExecute(ArrayList<RouletteRoll> result) {
            if (callback != null) {
                callback.onDone(result);
            }
        }
    }

    // -------------------------------------------------------------------------
    // INSERT A NEW ROLL (ASYNC)
    // -------------------------------------------------------------------------
    public void insert(int color, int number) {
        new InsertTask(color, number).execute();
    }

    private class InsertTask extends AsyncTask<Void, Void, Void> {
        private final int color;
        private final int number;

        InsertTask(int color, int number) {
            this.color = color;
            this.number = number;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try (SQLiteDatabase db = helper.getWritableDatabase()) {
                ContentValues values = new ContentValues(2);
                values.put("color", color);
                values.put("number", number);
                //Log.i("roul_db", "Attempted to insert Color: " + values.getAsInteger("color") + " Value: " + values.getAsInteger("number"));
                db.insert("roul_rolls", null, values);
            }
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // DELETE ALL ROLLS (ASYNC)
    // -------------------------------------------------------------------------
    public void deleteAll() {
        new DeleteTask().execute();
    }

    private class DeleteTask extends AsyncTask<Void, Void, Void> {
        @Override
        protected Void doInBackground(Void... voids) {
            try (SQLiteDatabase db = helper.getWritableDatabase()) {
                db.delete("roul_rolls", null, null);
            }
            return null;
        }
    }
}