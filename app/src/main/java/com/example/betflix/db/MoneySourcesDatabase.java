package com.example.betflix.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import android.os.AsyncTask;
import com.example.betflix.core.models.MoneySource;

import java.util.ArrayList;
import java.util.List;

public class MoneySourcesDatabase {

    private final BetflixDatabase helper;

    public MoneySourcesDatabase(Context context, BetflixDatabase helper) {
        this.helper = helper;
    }

    public interface Callback {
        void onDone(List<MoneySource> sources);
    }

    public void loadAllAsync(Callback callback) {
        new LoadTask(callback).execute();
    }

    private class LoadTask extends AsyncTask<Void, Void, List<MoneySource>> {
        private final Callback callback;

        LoadTask(Callback callback) {
            this.callback = callback;
        }

        @Override
        protected List<MoneySource> doInBackground(Void... voids) {
            List<MoneySource> list = new ArrayList<>();
            try (SQLiteDatabase db = helper.getReadableDatabase();
                 Cursor c = db.rawQuery("SELECT * FROM money_sources ORDER BY id ASC", null)) {

                if (c.moveToFirst()) {
                    do {
                        MoneySource ms = new MoneySource(
                                c.getString(c.getColumnIndexOrThrow("title")),
                                "", // icon mapping can be done in UI layer
                                c.getInt(c.getColumnIndexOrThrow("amount")),
                                c.getInt(c.getColumnIndexOrThrow("max"))
                        );
                        list.add(ms);
                    } while (c.moveToNext());
                }
            }
            return list;
        }

        @Override
        protected void onPostExecute(List<MoneySource> result) {
            if (callback != null) {
                callback.onDone(result);
            }
        }
    }

    public void replace(MoneySource ms) {
        new ReplaceTask(ms).execute();
    }

    private class ReplaceTask extends AsyncTask<Void, Void, Void> {
        private final MoneySource ms;

        ReplaceTask(MoneySource ms) {
            this.ms = ms;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try (SQLiteDatabase db = helper.getWritableDatabase()) {
                ContentValues values = new ContentValues();
                values.put("title", ms.title);
                values.put("amount", ms.amount);
                values.put("max", ms.max);
                db.replace("money_sources", null, values);
            }
            return null;
        }
    }
}